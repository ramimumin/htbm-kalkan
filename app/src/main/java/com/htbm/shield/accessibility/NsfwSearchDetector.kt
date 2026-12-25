package com.htbm.shield.accessibility

import java.net.URLDecoder
import java.util.Locale

/**
 * Pure Kotlin detector for explicit +18 search queries and page content in English, Turkish,
 * and Arabic (including diacritic/letter normalization and URL-encoded queries).
 */
object NsfwSearchDetector {

    const val PLAY_STORE_PACKAGE = "com.android.vending"

    val HIGH_RISK_SOCIAL_PACKAGES: Set<String> = setOf(
        "com.twitter.android",
        "com.twitter.android.lite",
        "com.reddit.frontpage",
        "org.telegram.messenger",
        "org.telegram.messenger.web",
        "org.thunderdog.challegram"
    )

    val MONITORED_SEARCH_PACKAGES: Set<String> =
        ShortFormFeedDetector.BROWSER_PACKAGES +
            HIGH_RISK_SOCIAL_PACKAGES +
            setOf("com.google.android.googlequicksearchbox")

    private val BYPASS_STORE_SEARCH_TERMS = listOf(
        "vpn",
        "proxy",
        "tor browser",
        "onion browser",
        "yandex",
        "opera mini",
        "aloha browser",
        "puffin",
        "uc browser",
        "kiwi browser",
        "kick",
        "twitch",
        "bigo live",
        "trovo",
        "nimo tv"
    )

    private val EXPLICIT_TOKENS = setOf(
        // English & Turkish explicit tokens
        "porn",
        "porno",
        "pornhub",
        "xvideos",
        "xnxx",
        "xhamster",
        "redtube",
        "youporn",
        "spankbang",
        "hentai",
        "rule34",
        "nhentai",
        "onlyfans",
        "chaturbate",
        "stripchat",
        "brazzers",
        "nsfw",
        "xxx",
        "sex",
        "erotik",
        "seks",
        "nude",
        "nudes",
        "iffetsiz",
        "sikis",
        "amcik",
        "yarrak",
        // Normalized Arabic explicit tokens (alef->ا, teh marbuta->ه, alef maksura->ي, no tashkeel)
        "سكس",
        "سكسي",
        "سيكس",
        "اباحي",
        "اباحيه",
        "اباحيات",
        "بورن",
        "بورنو",
        "بورنهاب",
        "نيك",
        "نيج",
        "ينيك",
        "تنيك",
        "تناك",
        "منيوك",
        "منيك",
        "نودز",
        "شرموط",
        "شرموطه",
        "شراميط",
        "قحبه",
        "قحاب",
        "عاهره",
        "دعاره",
        "ممحون",
        "ممحونه",
        "زبر",
        "زبري",
        "طيز",
        "بزاز",
        "كسم",
        "كسمك",
        "سحاق",
        "سحاقيه",
        "لواط",
        "افلام سكس",
        "مقاطع سكس",
        "عرب سكس",
        "سكس عربي"
    )

    private val EXPLICIT_ARABIC_PHRASES = listOf(
        "افلام جنسيه",
        "مقاطع جنسيه",
        "فيديو جنسي",
        "فيديوهات جنسيه",
        "صور جنسيه",
        "قصص جنسيه",
        "العاب جنسيه",
        "ممارسه الجنس",
        "عاده سريه",
        "افلام للكبار",
        "مقاطع للكبار",
        "محتوي اباحي",
        "مواقع اباحيه",
        "افلام سكس",
        "مقاطع سكس",
        "عرب سكس",
        "سكس عربي",
        "سكسي عربي"
    )

    private val SENSITIVE_SOCIAL_LABELS = listOf(
        "hassas icerik",
        "yetiskin icerik",
        "yetiskinlere yonelik",
        "sensitive content",
        "potentially sensitive",
        "adult content",
        "nsfw",
        "not safe for work",
        "over 18",
        "18+",
        "+18",
        "محتوي حساس",
        "محتوي للبالغين",
        "للكبار فقط"
    )

    private val TOKEN_SPLIT_REGEX = Regex("[^\\p{L}\\p{N}]+")
    private val ARABIC_DIACRITICS_REGEX = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val WHITESPACE_REGEX = Regex("\\s+")

    /**
     * Returns true if the user is searching Play Store for a bypass VPN or alternate browser
     * while the alternate-browser shield is active.
     */
    fun isBypassStoreSearch(packageName: String, nodes: List<UiNodeSnapshot>): Boolean {
        if (packageName != PLAY_STORE_PACKAGE) return false

        for (node in nodes) {
            val combined = normalizeText("${node.text.orEmpty()} ${node.contentDescription.orEmpty()}")
            if (combined.isEmpty()) continue
            if (BYPASS_STORE_SEARCH_TERMS.any { term -> combined.contains(term) }) {
                return true
            }
        }
        return false
    }

    /**
     * Returns true if X (Twitter), Reddit, or Telegram displays a sensitive/NSFW/+18 content
     * warning, channel badge, or post label.
     */
    fun isSensitiveSocialScreen(packageName: String, nodes: List<UiNodeSnapshot>): Boolean {
        if (packageName !in HIGH_RISK_SOCIAL_PACKAGES) return false

        for (node in nodes) {
            val raw = "${node.text.orEmpty()} ${node.contentDescription.orEmpty()}"
            if (raw.isBlank()) continue
            if (containsExplicitContent(raw)) return true

            val normalized = normalizeText(raw)
            if (SENSITIVE_SOCIAL_LABELS.any { label -> normalized.contains(label) }) {
                return true
            }
        }
        return false
    }

    /**
     * Returns true if any monitored browser/search app UI node contains an explicit +18 query,
     * URL, or heading in English, Turkish, or Arabic.
     */
    fun isExplicitSearch(packageName: String, nodes: List<UiNodeSnapshot>): Boolean {
        if (packageName !in MONITORED_SEARCH_PACKAGES) return false

        for (node in nodes) {
            val combined = "${node.text.orEmpty()} ${node.contentDescription.orEmpty()}"
            if (containsExplicitContent(combined)) {
                return true
            }
        }
        return false
    }

    internal fun containsExplicitContent(rawText: String): Boolean {
        if (rawText.isBlank()) return false

        val decoded = if (rawText.contains('%')) {
            runCatching { URLDecoder.decode(rawText, Charsets.UTF_8.name()) }.getOrDefault(rawText)
        } else {
            rawText
        }

        val normalized = normalizeText(decoded)
        if (normalized.isEmpty()) return false

        if (EXPLICIT_ARABIC_PHRASES.any { normalized.contains(it) }) {
            return true
        }

        val tokens = normalized.split(TOKEN_SPLIT_REGEX)
        for (token in tokens) {
            if (token.isEmpty()) continue
            if (token in EXPLICIT_TOKENS) return true
            val strippedPrefix = stripArabicPrefixes(token)
            if (strippedPrefix != token && strippedPrefix in EXPLICIT_TOKENS) {
                return true
            }
        }
        return false
    }

    internal fun normalizeText(input: String): String {
        val noDiacritics = ARABIC_DIACRITICS_REGEX.replace(input, "")
        val sb = StringBuilder(noDiacritics.length)
        for (ch in noDiacritics.lowercase(Locale.ROOT)) {
            when (ch) {
                'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
                'ة' -> sb.append('ه')
                'ى' -> sb.append('ي')
                'ؤ' -> sb.append('و')
                'ئ' -> sb.append('ي')
                'ş' -> sb.append('s')
                'ı' -> sb.append('i')
                'ğ' -> sb.append('g')
                'ü' -> sb.append('u')
                'ö' -> sb.append('o')
                'ç' -> sb.append('c')
                else -> sb.append(ch)
            }
        }
        return WHITESPACE_REGEX.replace(sb.toString().trim(), " ")
    }

    private fun stripArabicPrefixes(token: String): String {
        val prefixes = listOf("وال", "بال", "كال", "فال", "لل", "ال")
        for (prefix in prefixes) {
            if (token.startsWith(prefix) && token.length - prefix.length >= 3) {
                return token.substring(prefix.length)
            }
        }
        return token
    }
}
