package com.htbm.shield.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import com.htbm.shield.MainActivity
import com.htbm.shield.R
import com.htbm.shield.accessibility.ShortFormTarget
import com.htbm.shield.data.ReminderCategory
import com.htbm.shield.data.ShieldPreferences
import com.htbm.shield.ui.InterventionActivity
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Local on-device VPN service that intercepts IPv4/IPv6 DNS traffic, blocks +18 and
 * public DoT/DoH resolver bypasses, enforces SafeSearch, and forwards allowed queries
 * to family-safe upstream DNS.
 */
class HtbmLocalVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private var readerThread: Thread? = null
    private var forwardExecutor: ExecutorService? = null
    private val active = AtomicBoolean(false)
    private val writeLock = Any()

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopVpn()
            stopSelf()
            return START_NOT_STICKY
        }

        startForegroundNotification()
        startLocalTunnel()
        return START_STICKY
    }

    override fun onRevoke() {
        stopVpn()
        super.onRevoke()
    }

    override fun onDestroy() {
        stopVpn()
        super.onDestroy()
    }

    private fun startLocalTunnel() {
        if (vpnInterface != null) return

        val prefs = ShieldPreferences(this)
        val filter = loadDomainFilter(prefs.enforceSafeSearch)

        val builder = Builder()
            .setSession("HTBM +18 Kalkan")
            .setMtu(1500)
            .addAddress(VIRTUAL_CLIENT_IPV4, 32)
            .addDnsServer(VIRTUAL_DNS_IPV4)
            .addRoute(VIRTUAL_DNS_IPV4, 32)
            // Capture IPv6 DNS too so dual-stack Wi-Fi/LTE networks don't leak DNS over IPv6.
            .addAddress(VIRTUAL_CLIENT_IPV6, 128)
            .addDnsServer(VIRTUAL_DNS_IPV6)
            .addRoute(VIRTUAL_DNS_IPV6, 128)

        // Route standard unfiltered public DoT/DoH resolver IPs into TUN so browsers/apps
        // cannot bypass filtering via 1.1.1.1 / 8.8.8.8 / 9.9.9.9.
        BYPASS_RESOLVER_IPV4_ROUTES.forEach { ip ->
            runCatching { builder.addRoute(ip, 32) }
        }
        BYPASS_RESOLVER_IPV6_ROUTES.forEach { ip ->
            runCatching { builder.addRoute(ip, 128) }
        }

        runCatching {
            builder.addDisallowedApplication(packageName)
        }

        val tun = builder.establish() ?: return
        vpnInterface = tun
        active.set(true)
        isRunning = true

        val pool = Executors.newFixedThreadPool(4)
        forwardExecutor = pool

        readerThread = Thread(
            { runTunnelLoop(tun, filter, prefs, pool) },
            "htbm-dns-tunnel"
        ).apply {
            isDaemon = true
            start()
        }
    }

    private fun loadDomainFilter(enforceSafeSearch: Boolean): AdultDomainFilter {
        return runCatching {
            resources.openRawResource(R.raw.adult_blocklist).use { stream ->
                AdultDomainFilter.fromStream(stream, enforceSafeSearch)
            }
        }.getOrElse {
            AdultDomainFilter(enforceSafeSearch = enforceSafeSearch)
        }
    }

    private fun runTunnelLoop(
        tun: ParcelFileDescriptor,
        filter: AdultDomainFilter,
        prefs: ShieldPreferences,
        pool: ExecutorService
    ) {
        val input = FileInputStream(tun.fileDescriptor)
        val output = FileOutputStream(tun.fileDescriptor)
        val buffer = ByteArray(MAX_PACKET_SIZE)

        while (active.get()) {
            val bytesRead = runCatching { input.read(buffer) }.getOrDefault(-1)
            if (bytesRead <= 0) {
                if (active.get()) {
                    runCatching { Thread.sleep(10) }
                    continue
                }
                break
            }

            val query = DnsPacketCodec.parseDnsQuery(buffer, bytesRead)
            if (query == null) {
                // Immediately reset TCP SYNs aimed at routed unfiltered DoT/DoH resolver IPs.
                DnsPacketCodec.buildTcpRstForSyn(buffer, bytesRead)?.let { rstPacket ->
                    writeTunPacket(output, rstPacket)
                }
                continue
            }

            val rawDecision = filter.evaluate(query.queryName)
            val customBlocked = rawDecision !is DnsFilterDecision.Block &&
                AdultDomainFilter.matchesAnyCustomDomain(query.queryName, prefs.getBlockedDomains())
            val decision = when {
                customBlocked -> DnsFilterDecision.Block("User custom site", BlockCategory.DISTRACTION_STREAMING)
                rawDecision is DnsFilterDecision.Block -> {
                    val activeForCategory = when (rawDecision.category) {
                        BlockCategory.ADULT -> prefs.blockAdultContent
                        BlockCategory.DISTRACTION_STREAMING -> prefs.blockStreamingSites
                    }
                    if (activeForCategory) rawDecision else DnsFilterDecision.Allow
                }
                rawDecision is DnsFilterDecision.SafeSearchOverride -> {
                    if (prefs.blockAdultContent && prefs.enforceSafeSearch) rawDecision else DnsFilterDecision.Allow
                }
                else -> DnsFilterDecision.Allow
            }

            when (decision) {
                is DnsFilterDecision.Block -> {
                    val dnsResp = DnsPacketCodec.buildNxDomainDnsPayload(query)
                    writeTunPacket(output, DnsPacketCodec.wrapDnsResponse(query, dnsResp))

                    when (decision.category) {
                        BlockCategory.ADULT -> {
                            prefs.incrementAdultBlockedCount()
                            if (decision.reason != "DoH bypass endpoint") {
                                val transition = prefs.recordAdultAttempt()
                                if (transition.attemptCounted) {
                                    runCatching {
                                        startActivity(
                                            InterventionActivity.createIntent(
                                                context = this,
                                                category = ReminderCategory.ADULT_AND_GAZE,
                                                reasonLabel = query.queryName
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        BlockCategory.DISTRACTION_STREAMING -> {
                            prefs.incrementReelsBlockedCount()
                            val strings = prefs.resolvedStrings()
                            runCatching {
                                startActivity(
                                    InterventionActivity.createIntent(
                                        context = this,
                                        category = ReminderCategory.SHORT_FORM_TIME,
                                        reasonLabel = "${strings.shortFormLabel(ShortFormTarget.STREAMING_SITE)}: ${query.queryName}"
                                    )
                                )
                            }
                        }
                    }
                }

                is DnsFilterDecision.SafeSearchOverride -> {
                    val dnsResp = if (query.queryType == DnsPacketCodec.QTYPE_A) {
                        DnsPacketCodec.buildARecordOverrideDnsPayload(query, decision.ipv4Address)
                    } else {
                        // Return NXDOMAIN for AAAA so IPv6 doesn't bypass SafeSearch IPv4 override.
                        DnsPacketCodec.buildNxDomainDnsPayload(query)
                    }
                    writeTunPacket(output, DnsPacketCodec.wrapDnsResponse(query, dnsResp))
                }

                DnsFilterDecision.Allow -> {
                    pool.execute {
                        val upstreamResp = forwardUpstreamDns(query.dnsPayload)
                        if (upstreamResp != null && active.get()) {
                            writeTunPacket(
                                output,
                                DnsPacketCodec.wrapDnsResponse(query, upstreamResp)
                            )
                        }
                    }
                }
            }
        }
    }

    private fun writeTunPacket(output: FileOutputStream, packet: ByteArray) {
        synchronized(writeLock) {
            if (!active.get()) return
            runCatching {
                output.write(packet)
                output.flush()
            }
        }
    }

    private fun forwardUpstreamDns(dnsPayload: ByteArray): ByteArray? {
        for (upstreamIp in UPSTREAM_FAMILY_DNS_SERVERS) {
            val response = querySingleUpstream(upstreamIp, dnsPayload)
            if (response != null) return response
        }
        return null
    }

    private fun querySingleUpstream(upstreamIp: String, dnsPayload: ByteArray): ByteArray? {
        return runCatching {
            DatagramSocket().use { socket ->
                if (!protect(socket)) return null
                socket.soTimeout = UPSTREAM_TIMEOUT_MS
                val address = InetAddress.getByName(upstreamIp)
                val request = DatagramPacket(dnsPayload, dnsPayload.size, address, 53)
                socket.send(request)

                val respBuf = ByteArray(MAX_PACKET_SIZE)
                val respPacket = DatagramPacket(respBuf, respBuf.size)
                socket.receive(respPacket)
                respBuf.copyOf(respPacket.length)
            }
        }.getOrNull()
    }

    private fun stopVpn() {
        active.set(false)
        isRunning = false
        runCatching { vpnInterface?.close() }
        vpnInterface = null
        runCatching { readerThread?.interrupt() }
        readerThread = null
        runCatching { forwardExecutor?.shutdownNow() }
        forwardExecutor = null
    }

    private fun startForegroundNotification() {
        val strings = ShieldPreferences(this).resolvedStrings()
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        runCatching { manager.deleteNotificationChannel(LEGACY_CHANNEL_ID) }
        val channel = NotificationChannel(
            CHANNEL_ID,
            strings.vpnChannelName,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)

        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(strings.vpnNotifTitle)
            .setContentText(strings.vpnNotifBody)
            .setSmallIcon(R.drawable.ic_htbm_shield_stat)
            .setContentIntent(openAppIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setSilent(true)
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    companion object {
        const val ACTION_START = "com.htbm.shield.vpn.START"
        const val ACTION_STOP = "com.htbm.shield.vpn.STOP"
        private const val LEGACY_CHANNEL_ID = "htbm_vpn_shield"
        private const val CHANNEL_ID = "htbm_vpn_shield_v2"
        private const val NOTIFICATION_ID = 1001
        private const val VIRTUAL_CLIENT_IPV4 = "10.88.0.2"
        private const val VIRTUAL_DNS_IPV4 = "10.88.0.1"
        private const val VIRTUAL_CLIENT_IPV6 = "fd88::2"
        private const val VIRTUAL_DNS_IPV6 = "fd88::1"
        private const val MAX_PACKET_SIZE = 4096
        private const val UPSTREAM_TIMEOUT_MS = 2_500

        // Unfiltered public DNS / DoT / DoH resolver IPs routed into TUN to prevent bypasses.
        private val BYPASS_RESOLVER_IPV4_ROUTES = listOf(
            "1.1.1.1", "1.0.0.1",
            "8.8.8.8", "8.8.4.4",
            "9.9.9.9", "149.112.112.112",
            "208.67.222.222", "208.67.220.220"
        )

        private val BYPASS_RESOLVER_IPV6_ROUTES = listOf(
            "2606:4700:4700::1111", "2606:4700:4700::1001",
            "2001:4860:4860::8888", "2001:4860:4860::8844",
            "2620:fe::fe", "2620:fe::9"
        )

        // Cloudflare Family (malware + adult blocking) with CleanBrowsing Family fallback.
        private val UPSTREAM_FAMILY_DNS_SERVERS = listOf("1.1.1.3", "185.228.168.168")

        @Volatile
        var isRunning: Boolean = false
            private set

        fun start(context: Context) {
            val intent = Intent(context, HtbmLocalVpnService::class.java).apply {
                action = ACTION_START
            }
            context.startForegroundService(intent)
        }
    }
}
