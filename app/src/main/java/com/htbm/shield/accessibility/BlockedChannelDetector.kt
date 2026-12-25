package com.htbm.shield.accessibility

import java.net.URLDecoder
import java.util.Locale

/**
 * Pure Kotlin detector for user-banned channels, streamers, and accounts across YouTube,
 * Instagram, browsers (URLs/titles), X, Reddit, Telegram, and streaming apps.
 */
object BlockedChannelDetector {

    const val MIN_CHANNEL_LENGTH = 3

    val MONITORED_CHANNEL_PACKAGES: Set<String> =
        setOf(
            ShortFormFeedDetector.YOUTUBE_PACKAGE,
            ShortFormFeedDetector.INSTAGRAM_PACKAGE,
            "com.google.android.googlequicksearchbox",
            "com.twitter.android",
            "com.twitter.android.lite",
            "com.reddit.frontpage",
            "org.telegram.messenger",
            "org.telegram.messenger.web",
            "org.thunderdog.challegram"
        ) +
            ShortFormFeedDetector.BROWSER_PACKAGES +
            ShortFormFeedDetector.STREAMING_APP_PACKAGES

    private val URL_PREFIX_REGEX = Regex("^(https?://)?(www\\.|m\\.)?")
    private val NON_ALNUM_REGEX = Regex("[^\\p{L}\\p{N}_]+")

    /**
     * Normalizes a user-entered channel name, @handle, or profile URL into a clean match token.
     */
    fun normalizeChannelInput(raw: String): String {
        var cleaned = raw.trim()
        if (cleaned.isEmpty()) return ""

        // Extract handle/path if the user pasted a full URL (e.g. https://kick.com/streamer or youtube.com/@name)
        cleaned = URL_PREFIX_REGEX.replace(cleaned.lowercase(Locale.ROOT), "")
        for (domainPrefix in listOf("youtube.com/", "youtu.be/", "kick.com/", "twitch.tv/", "instagram.com/", "tiktok.com/")) {
            if (cleaned.startsWith(domainPrefix)) {
                cleaned = cleaned.removePrefix(domainPrefix)
                cleaned = cleaned.removePrefix("c/").removePrefix("user/").removePrefix("channel/")
                cleaned = cleaned.substringBefore('/').substringBefore('?')
                break
            }
        }

        cleaned = cleaned.trim().trimStart('@')
        return NsfwSearchDetector.normalizeText(cleaned)
    }

    /**
     * Returns the first matching banned channel from [bannedChannels], or null if allowed.
     */
    fun detectBlockedChannel(
        packageName: String,
        nodes: List<UiNodeSnapshot>,
        bannedChannels: Set<String>
    ): String? {
        if (packageName !in MONITORED_CHANNEL_PACKAGES || bannedChannels.isEmpty()) return null

        val normalizedTargets = bannedChannels
            .asSequence()
            .map { it to normalizeChannelInput(it) }
            .filter { (_, norm) -> norm.length >= MIN_CHANNEL_LENGTH }
            .toList()
        if (normalizedTargets.isEmpty()) return null

        for (node in nodes) {
            val raw = "${node.text.orEmpty()} ${node.contentDescription.orEmpty()}"
            if (raw.isBlank()) continue

            val decoded = if (raw.contains('%')) {
                runCatching { URLDecoder.decode(raw, Charsets.UTF_8.name()) }.getOrDefault(raw)
            } else {
                raw
            }
            val normalizedText = NsfwSearchDetector.normalizeText(decoded)
            if (normalizedText.isEmpty()) continue

            val compactText = NON_ALNUM_REGEX.replace(normalizedText, " ").trim()
            val paddedText = " $compactText "

            for ((originalLabel, targetNorm) in normalizedTargets) {
                val targetCompact = NON_ALNUM_REGEX.replace(targetNorm, " ").trim()
                if (targetCompact.length < MIN_CHANNEL_LENGTH) continue

                if (paddedText.contains(" $targetCompact ") ||
                    normalizedText.contains("@$targetNorm") ||
                    normalizedText.contains("/$targetNorm")
                ) {
                    return originalLabel
                }
            }
        }
        return null
    }
}
