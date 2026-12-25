package com.htbm.shield.vpn

import java.io.InputStream
import java.util.Locale

enum class BlockCategory {
    ADULT,
    DISTRACTION_STREAMING
}

/**
 * Verdict returned by [AdultDomainFilter] for a queried hostname.
 */
sealed class DnsFilterDecision {
    data object Allow : DnsFilterDecision()
    data class Block(
        val reason: String,
        val category: BlockCategory = BlockCategory.ADULT
    ) : DnsFilterDecision()
    data class SafeSearchOverride(val ipv4Address: ByteArray) : DnsFilterDecision()
}

/**
 * Evaluates DNS hostnames against an offline +18 blocklist, adult TLDs,
 * DoH bypass endpoints, and SafeSearch forced-IP rules.
 */
class AdultDomainFilter(
    blockedDomains: Set<String> = DEFAULT_BLOCKED_DOMAINS,
    private val enforceSafeSearch: Boolean = true
) {

    private val domainSet: HashSet<String> = HashSet<String>(blockedDomains.size).apply {
        blockedDomains.forEach { raw ->
            val normalized = normalizeHost(raw)
            if (normalized.isNotEmpty()) add(normalized)
        }
    }

    fun evaluate(rawHost: String): DnsFilterDecision {
        val host = normalizeHost(rawHost)
        if (host.isEmpty()) return DnsFilterDecision.Allow

        if (host in BLOCKED_DOH_HOSTS) {
            return DnsFilterDecision.Block("DoH bypass endpoint")
        }

        if (ADULT_TLDS.any { host.endsWith(it) }) {
            return DnsFilterDecision.Block("Adult TLD")
        }

        if (EXPLICIT_DOMAIN_SUBSTRINGS.any { host.contains(it) }) {
            return DnsFilterDecision.Block("Adult domain keyword")
        }

        if (matchesDomainSet(host, STREAMING_DOMAINS)) {
            return DnsFilterDecision.Block("Idle streaming site", BlockCategory.DISTRACTION_STREAMING)
        }

        if (matchesDomainOrParent(host)) {
            return DnsFilterDecision.Block("Adult blocklist", BlockCategory.ADULT)
        }

        if (enforceSafeSearch) {
            SAFESEARCH_IPV4_OVERRIDES[host]?.let { safeIp ->
                return DnsFilterDecision.SafeSearchOverride(safeIp)
            }
        }

        return DnsFilterDecision.Allow
    }

    private fun matchesDomainOrParent(host: String): Boolean {
        return matchesDomainSet(host, domainSet)
    }

    private fun matchesDomainSet(host: String, targets: Set<String>): Boolean {
        var current = host
        while (true) {
            if (current in targets) return true
            val dotIndex = current.indexOf('.')
            if (dotIndex < 0 || dotIndex + 1 >= current.length) break
            current = current.substring(dotIndex + 1)
        }
        return false
    }

    companion object {
        private val ADULT_TLDS = listOf(".xxx", ".porn", ".sex", ".adult", ".cam", ".sexy")

        // Unambiguous adult brand/mirror substrings in hostnames (stops Arabic & global clones).
        private val EXPLICIT_DOMAIN_SUBSTRINGS = listOf(
            "porn",
            "xnxx",
            "xxnx",
            "xnnx",
            "xlxx",
            "xvideos",
            "xhamster",
            "redtube",
            "youporn",
            "spankbang",
            "chaturbate",
            "stripchat",
            "bongacams",
            "livejasmin",
            "hentai",
            "rule34",
            "nhentai",
            "brazzers",
            "bangbros",
            "realitykings",
            "naughtyamerica",
            "arabsex",
            "sexarab",
            "sex4arab",
            "aflamsex",
            "aflamneek",
            "sexawy",
            "arabysex",
            "seksizle",
            "pornoizle"
        )

        // Prevents browsers from bypassing local DNS filtering via DNS-over-HTTPS.
        val BLOCKED_DOH_HOSTS: Set<String> = setOf(
            "dns.google",
            "dns.google.com",
            "cloudflare-dns.com",
            "1dot1dot1dot1.cloudflare-dns.com",
            "mozilla.cloudflare-dns.com",
            "dns.quad9.net",
            "doh.opendns.com",
            "dns.adguard-dns.com",
            "dns.nextdns.io"
        )

        private val GOOGLE_SAFESEARCH_IP = byteArrayOf(216.toByte(), 239.toByte(), 38, 120)
        private val BING_STRICT_IP = byteArrayOf(204.toByte(), 79, 197.toByte(), 220.toByte())

        private val GOOGLE_SAFESEARCH_HOSTS = listOf(
            "google.com",
            "google.com.tr",
            "google.ae",
            "google.com.sa",
            "google.com.eg",
            "google.jo",
            "google.iq",
            "google.com.lb",
            "google.co.ma",
            "google.dz",
            "google.com.kw",
            "google.com.qa",
            "google.com.om",
            "google.com.bh",
            "google.ps",
            "google.tn",
            "google.de",
            "google.fr",
            "google.co.uk"
        )

        private val SAFESEARCH_IPV4_OVERRIDES: Map<String, ByteArray> = buildMap {
            GOOGLE_SAFESEARCH_HOSTS.forEach { domain ->
                put(domain, GOOGLE_SAFESEARCH_IP)
                put("www.$domain", GOOGLE_SAFESEARCH_IP)
            }
            put("bing.com", BING_STRICT_IP)
            put("www.bing.com", BING_STRICT_IP)
        }

        val DEFAULT_BLOCKED_DOMAINS: Set<String> = setOf(
            "pornhub.com",
            "xvideos.com",
            "xnxx.com",
            "xhamster.com",
            "redtube.com",
            "youporn.com",
            "spankbang.com",
            "chaturbate.com",
            "onlyfans.com",
            "rule34.xxx",
            "nhentai.net",
            "brazzers.com"
        )

        val STREAMING_DOMAINS: Set<String> = setOf(
            "kick.com",
            "twitch.tv",
            "trovo.live",
            "bigo.tv",
            "nimo.tv",
            "dlive.tv",
            "chzzk.naver.com",
            "sooplive.co.kr",
            "sooplive.com",
            "nonolive.com",
            "younow.com",
            "tango.me",
            "tangome.com"
        )

        fun normalizeHost(raw: String): String {
            return raw.trim().trimEnd('.').lowercase(Locale.ROOT)
        }

        fun normalizeCustomDomainInput(raw: String): String {
            var host = raw.trim().lowercase(Locale.ROOT)
            host = host.removePrefix("https://").removePrefix("http://")
            host = host.substringBefore('/').substringBefore('?').substringBefore(':')
            host = host.removePrefix("www.").removePrefix("m.")
            return host.trimEnd('.')
        }

        fun matchesAnyCustomDomain(rawHost: String, customDomains: Collection<String>): Boolean {
            if (customDomains.isEmpty()) return false
            var current = normalizeHost(rawHost)
            if (current.isEmpty()) return false
            while (true) {
                if (current in customDomains) return true
                val dotIndex = current.indexOf('.')
                if (dotIndex < 0 || dotIndex + 1 >= current.length) break
                current = current.substring(dotIndex + 1)
            }
            return false
        }

        /**
         * Loads newline-delimited domains from a raw resource stream, ignoring comments and blanks.
         */
        fun fromStream(inputStream: InputStream, enforceSafeSearch: Boolean = true): AdultDomainFilter {
            val loaded = HashSet<String>(DEFAULT_BLOCKED_DOMAINS)
            inputStream.bufferedReader(Charsets.UTF_8).useLines { lines ->
                lines.forEach { line ->
                    val cleaned = line.substringBefore('#').trim()
                    if (cleaned.isNotEmpty()) {
                        loaded.add(normalizeHost(cleaned))
                    }
                }
            }
            return AdultDomainFilter(loaded, enforceSafeSearch)
        }
    }
}
