package com.htbm.shield.ui

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.htbm.shield.MainActivity
import com.htbm.shield.R
import com.htbm.shield.admin.LauncherVisibilityManager
import com.htbm.shield.data.ReminderCategory
import com.htbm.shield.data.ShieldPreferences

/**
 * Maintains a persistent, silent, non-dismissible status notification so the user can always tap
 * it to open HTBM even when the launcher icon is hidden or VPN is paused, and posts calm
 * non-intrusive block alerts instead of hijacking the screen with a full-screen Activity.
 */
object ShieldNotificationHelper {

    const val NOTIFICATION_ID = 1001
    private const val ALERT_NOTIFICATION_ID = 1002
    private const val CHANNEL_ID = "htbm_shield_persistent_v4"
    private const val ALERT_CHANNEL_ID = "htbm_shield_alerts_v2"
    private const val LEGACY_CHANNEL_1 = "htbm_vpn_shield"
    private const val LEGACY_CHANNEL_2 = "htbm_vpn_shield_v2"
    private const val LEGACY_CHANNEL_3 = "htbm_shield_persistent_v3"
    private const val ACTION_REPOST = "com.htbm.shield.ACTION_REPOST_PERSISTENT_NOTIFICATION"

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun buildNotification(context: Context): Notification {
        val prefs = ShieldPreferences(context)
        val strings = prefs.resolvedStrings()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        runCatching { manager.deleteNotificationChannel(LEGACY_CHANNEL_1) }
        runCatching { manager.deleteNotificationChannel(LEGACY_CHANNEL_2) }
        runCatching { manager.deleteNotificationChannel(LEGACY_CHANNEL_3) }

        val channel = NotificationChannel(
            CHANNEL_ID,
            strings.vpnChannelName,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)

        val openAppIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val repostIntent = PendingIntent.getBroadcast(
            context,
            1,
            Intent(context, PersistentNotificationReceiver::class.java).apply {
                action = ACTION_REPOST
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(strings.vpnNotifTitle)
            .setContentText(strings.vpnNotifBody)
            .setSmallIcon(R.drawable.ic_htbm_shield_stat)
            .setContentIntent(openAppIntent)
            .setDeleteIntent(repostIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setOngoing(true)
            .setAutoCancel(false)
            .build()

        notif.flags = notif.flags or Notification.FLAG_NO_CLEAR or Notification.FLAG_ONGOING_EVENT
        return notif
    }

    fun ensurePersistentNotification(context: Context, forceUpdate: Boolean = false) {
        if (!hasNotificationPermission(context)) return
        val prefs = ShieldPreferences(context)
        val shouldKeep = forceUpdate ||
            LauncherVisibilityManager.isLauncherIconHidden(context) ||
            prefs.strictLockActive ||
            prefs.blockAdultContent ||
            prefs.blockReelsAndShorts
        if (!shouldKeep) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val alreadyVisible = runCatching {
            manager.activeNotifications.any { it.id == NOTIFICATION_ID }
        }.getOrDefault(false)
        if (!forceUpdate && alreadyVisible) return

        runCatching {
            manager.notify(NOTIFICATION_ID, buildNotification(context))
        }
    }

    /**
     * Posts a calm, non-intrusive alert notification when blocked content is stopped,
     * keeping the user in place instead of forcibly opening the full-screen app.
     */
    fun showBlockAlertNotification(
        context: Context,
        title: String,
        body: String,
        category: ReminderCategory,
        reasonLabel: String
    ) {
        if (!hasNotificationPermission(context)) return
        val strings = ShieldPreferences(context).resolvedStrings()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channel = NotificationChannel(
            ALERT_CHANNEL_ID,
            strings.appSubtitle,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)

        val tapIntent = PendingIntent.getActivity(
            context,
            2,
            InterventionActivity.createIntent(
                context = context,
                category = category,
                reasonLabel = reasonLabel
            ),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alert = NotificationCompat.Builder(context, ALERT_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setSmallIcon(R.drawable.ic_htbm_shield_stat)
            .setContentIntent(tapIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setSilent(true)
            .setAutoCancel(true)
            .setTimeoutAfter(8_000L)
            .build()

        runCatching {
            manager.notify(ALERT_NOTIFICATION_ID, alert)
        }
    }
}

/**
 * Immediately reposts the persistent launcher notification if swiped away on Android 14+.
 */
class PersistentNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        ShieldNotificationHelper.ensurePersistentNotification(context, forceUpdate = true)
    }
}
