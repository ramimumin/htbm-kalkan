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

    private val SENSITIVE_SOCIAL_LABELS = setOf(
        "hassas icerik",
        "yetiskin icerik",
        "yetiskinlere yonelik",
        "sensitive content",
        "potentially sensitive",
        "adult content",
        "not safe for work",
        "محتوي حساس",
        "محتوي للبالغين",
        "للكبار فقط"
    )

    private val EXACT_NSFW_BADGES = setOf(
        "nsfw",
        "18+",
        "+18",
        "over 18"
    )

    private val SEARCH_OR_URL_VIEW_ID_HINTS = listOf(
        "url_bar",
        "url_field",
        "omnibox",
        "location_bar",
        "address_bar",
        "search_box",
        "search_src_text",
        "search_plate",
        "search_edit",
        "query_text"
    )

    private val EXCLUDED_SEARCH_RESULT_HINTS = listOf(
        "result",
        "suggestion",
        "snippet",
        "title",
        "description",
        "subtitle",
        "feed",
        "card",
        "preview"
    )

    private val TOKEN_SPLIT_REGEX = Regex("[^\\p{L}\\p{N}]+")
    private val ARABIC_DIACRITICS_REGEX = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val WHITESPACE_REGEX = Regex("\\s+")

    private fun isSearchOrUrlNode(node: UiNodeSnapshot): Boolean {
        val viewId = node.viewId?.lowercase(Locale.ROOT) ?: return false
        val idPart = viewId.substringAfter(":id/", missingDelimiterValue = "")
        if (idPart.isEmpty()) return false
        if (EXCLUDED_SEARCH_RESULT_HINTS.any { excluded -> idPart.contains(excluded) }) return false
        return idPart == "url" || SEARCH_OR_URL_VIEW_ID_HINTS.any { hint -> idPart.contains(hint) }
    }

    /**
     * Returns true if the user is searching Play Store for a bypass VPN or alternate browser
     * while the alternate-browser shield is active.
     */
    fun isBypassStoreSearch(packageName: String, nodes: List<UiNodeSnapshot>): Boolean {
        if (packageName != PLAY_STORE_PACKAGE) return false

        for (node in nodes) {
            if (!isSearchOrUrlNode(node)) continue
            val raw = "${node.text.orEmpty()} ${node.contentDescription.orEmpty()}"
            if (raw.isBlank()) continue
            val combined = normalizeText(raw)
            if (combined.isEmpty()) continue
            if (BYPASS_STORE_SEARCH_TERMS.any { term -> combined.contains(term) }) {
                return true
            }
        }
        return false
    }

    /**
     * Returns true if X (Twitter), Reddit, or Telegram displays a sensitive/NSFW/+18 content
     * warning screen or dedicated NSFW badge (without false-positiving on normal chat text).
     */
    fun isSensitiveSocialScreen(packageName: String, nodes: List<UiNodeSnapshot>): Boolean {
        if (packageName !in HIGH_RISK_SOCIAL_PACKAGES) return false

        for (node in nodes) {
            val raw = "${node.text.orEmpty()} ${node.contentDescription.orEmpty()}"
            if (raw.isBlank()) continue

            val normalized = normalizeText(raw)
            if (normalized.isEmpty()) continue

            if (normalized in EXACT_NSFW_BADGES) return true
            if (normalized.length <= 100 && SENSITIVE_SOCIAL_LABELS.any { label -> normalized.contains(label) }) {
                return true
            }

            val viewId = node.viewId?.lowercase(Locale.ROOT).orEmpty()
            if ((viewId.contains("nsfw") || viewId.contains("sensitive") || viewId.contains("adult")) &&
                containsExplicitContent(raw)
            ) {
                return true
            }
        }
        return false
    }

    /**
     * Returns true if any monitored browser/search app address bar or search box contains an
     * explicit +18 query or URL in English, Turkish, or Arabic.
     */
    fun isExplicitSearch(packageName: String, nodes: List<UiNodeSnapshot>): Boolean {
        if (packageName !in MONITORED_SEARCH_PACKAGES) return false

        for (node in nodes) {
            if (!isSearchOrUrlNode(node)) continue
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
