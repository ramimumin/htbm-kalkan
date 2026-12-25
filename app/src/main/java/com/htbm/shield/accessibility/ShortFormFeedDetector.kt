package com.htbm.shield.accessibility

import java.util.Locale

/**
 * Lightweight UI node snapshot extracted from AccessibilityNodeInfo for deterministic testing.
 */
data class UiNodeSnapshot(
    val viewId: String?,
    val text: String?,
    val contentDescription: String?,
    val selected: Boolean = false
)

/**
 * Identifies which short-form video surface was detected on screen.
 */
enum class ShortFormTarget(val labelTr: String) {
    INSTAGRAM_REELS("Instagram Reels"),
    INSTAGRAM_EXPLORE("Instagram Keşfet"),
    YOUTUBE_SHORTS("YouTube Shorts"),
    TIKTOK("TikTok"),
    BROWSER_SHORT_VIDEO("Tarayıcı Kısa Video"),
    STREAMING_SITE("Canlı Yayın / Boş Vakit Sitesi")
}

/**
 * User toggles controlling which short-form and streaming surfaces are intercepted.
 */
data class ShortFormFilterConfig(
    val blockInstagramReels: Boolean = true,
    val blockInstagramExplore: Boolean = true,
    val blockYoutubeShorts: Boolean = true,
    val blockTiktok: Boolean = true,
    val blockBrowserShorts: Boolean = true,
    val blockStreamingSites: Boolean = true
)

/**
 * Pure Kotlin surgical detector for Reels, Shorts, TikTok, and browser short-video URLs.
 * Leaves DMs, normal feeds, and long-form videos untouched.
 */
object ShortFormFeedDetector {

    const val INSTAGRAM_PACKAGE = "com.instagram.android"
    const val YOUTUBE_PACKAGE = "com.google.android.youtube"

    val TIKTOK_PACKAGES: Set<String> = setOf(
        "com.zhiliaoapp.musically",
        "com.ss.android.ugc.trill",
        "com.zhiliaoapp.musically.go"
    )

    val STREAMING_APP_PACKAGES: Set<String> = setOf(
        "com.kick.mobile",
        "com.kick.app",
        "tv.twitch.android.app",
        "sg.bigo.live",
        "com.trovo.android",
        "com.huya.nimo",
        "com.nimo.tv",
        "com.dlive.android",
        "com.nonolive.android",
        "com.sgiggle.production"
    )

    val BROWSER_PACKAGES: Set<String> = setOf(
        "com.android.chrome",
        "com.sec.android.app.sbrowser",
        "org.mozilla.firefox",
        "com.brave.browser",
        "com.microsoft.emmx",
        "com.opera.browser",
        "com.opera.mini.native",
        "com.opera.gx",
        "com.opera.touch",
        "com.mi.globalbrowser",
        "com.mi.globalbrowser.mini",
        "com.android.browser",
        "com.duckduckgo.mobile.android",
        "com.yandex.browser",
        "com.yandex.browser.lite",
        "com.yandex.browser.alpha",
        "com.UCMobile.intl",
        "com.uc.browser.en",
        "com.aloha.browser",
        "com.alohamobile.browser",
        "com.cloudmosa.puffinFree",
        "org.torproject.torbrowser",
        "com.kiwibrowser.browser",
        "mark.via.gp",
        "com.vivaldi.browser",
        "com.ecosia.android",
        "com.phx.browser",
        "com.transsion.phoenix",
        "com.huawei.browser"
    )

    /**
     * Alternate, cloud-proxy, or built-in-VPN browsers (Yandex, Opera Mini/GX, UC, Aloha, Tor, Puffin, etc.)
     * that can bypass local DNS/SafeSearch filtering when left unrestricted.
     */
    val ALTERNATE_BYPASS_BROWSERS: Set<String> = setOf(
        "com.yandex.browser",
        "com.yandex.browser.lite",
        "com.yandex.browser.alpha",
        "com.opera.browser",
        "com.opera.mini.native",
        "com.opera.gx",
        "com.opera.touch",
        "com.UCMobile.intl",
        "com.uc.browser.en",
        "com.aloha.browser",
        "com.alohamobile.browser",
        "com.cloudmosa.puffinFree",
        "org.torproject.torbrowser",
        "com.kiwibrowser.browser",
        "mark.via.gp",
        "com.vivaldi.browser",
        "com.ecosia.android",
        "com.phx.browser",
        "com.transsion.phoenix",
        "com.duckduckgo.mobile.android",
        "com.mi.globalbrowser.mini",
        "com.huawei.browser"
    )

    val MONITORED_PACKAGES: Set<String> =
        setOf(INSTAGRAM_PACKAGE, YOUTUBE_PACKAGE) + TIKTOK_PACKAGES + BROWSER_PACKAGES

    private val INSTAGRAM_REELS_VIEW_MARKERS = listOf(
        "clips_viewer",
        "clips_video_container",
        "clips_swipe_refresh",
        "clips_media_component",
        "clips_author_username",
        "clips_ufi"
    )

    private val INSTAGRAM_EXPLORE_VIEW_MARKERS = listOf(
        "explore_grid",
        "discovery_surface",
        "explore_recycler_view"
    )

    private val YOUTUBE_SHORTS_VIEW_MARKERS = listOf(
        "reel_watch_player",
        "reel_player_page_container",
        "reel_watch_fragment",
        "reel_recycler",
        "reel_progress_bar",
        "reel_dyn_",
        "shorts_player",
        "shorts_container",
        "shorts_pivot_button"
    )

    private val YOUTUBE_WATCH_PAGE_MARKERS = listOf(
        "next_gen_watch_layout",
        "watch_while_time_bar",
        "watch_player"
    )

    private val URL_BAR_VIEW_MARKERS = listOf(
        "url_bar",
        "location_bar",
        "mozac_browser_toolbar_url_view",
        "omnibox"
    )

    private val SHORT_VIDEO_URL_PATTERNS = listOf(
        "youtube.com/shorts",
        "youtu.be/shorts",
        "instagram.com/reels",
        "instagram.com/reel/",
        "tiktok.com"
    )

    private val STREAMING_URL_PATTERNS = listOf(
        "kick.com",
        "twitch.tv",
        "trovo.live",
        "bigo.tv",
        "nimo.tv",
        "dlive.tv",
        "chzzk.naver.com",
        "sooplive.co",
        "nonolive.com"
    )

    /**
     * Returns the detected [ShortFormTarget], or null if the current screen is allowed.
     */
    fun detect(
        packageName: String,
        nodes: List<UiNodeSnapshot>,
        config: ShortFormFilterConfig
    ): ShortFormTarget? {
        return when (packageName) {
            in TIKTOK_PACKAGES -> if (config.blockTiktok) ShortFormTarget.TIKTOK else null
            INSTAGRAM_PACKAGE -> detectInstagram(nodes, config)
            YOUTUBE_PACKAGE -> detectYoutube(nodes, config)
            in BROWSER_PACKAGES -> detectBrowser(nodes, config)
            else -> null
        }
    }

    private fun detectInstagram(
        nodes: List<UiNodeSnapshot>,
        config: ShortFormFilterConfig
    ): ShortFormTarget? {
        for (node in nodes) {
            val id = node.viewId?.lowercase(Locale.ROOT).orEmpty()

            if (config.blockInstagramReels) {
                if (INSTAGRAM_REELS_VIEW_MARKERS.any { id.contains(it) }) {
                    return ShortFormTarget.INSTAGRAM_REELS
                }
                if (id.contains("clips_tab") && node.selected) {
                    return ShortFormTarget.INSTAGRAM_REELS
                }
            }

            if (config.blockInstagramExplore) {
                if (INSTAGRAM_EXPLORE_VIEW_MARKERS.any { id.contains(it) }) {
                    return ShortFormTarget.INSTAGRAM_EXPLORE
                }
                if (id.contains("search_tab") && node.selected) {
                    return ShortFormTarget.INSTAGRAM_EXPLORE
                }
            }
        }
        return null
    }

    private fun detectYoutube(
        nodes: List<UiNodeSnapshot>,
        config: ShortFormFilterConfig
    ): ShortFormTarget? {
        if (!config.blockYoutubeShorts) return null

        var hasNormalWatchPlayer = false
        for (node in nodes) {
            val id = node.viewId?.lowercase(Locale.ROOT).orEmpty()
            val text = node.text?.lowercase(Locale.ROOT).orEmpty()
            val desc = node.contentDescription?.lowercase(Locale.ROOT).orEmpty()

            if (YOUTUBE_WATCH_PAGE_MARKERS.any { id.contains(it) }) {
                hasNormalWatchPlayer = true
            }
            if (YOUTUBE_SHORTS_VIEW_MARKERS.any { id.contains(it) }) {
                return ShortFormTarget.YOUTUBE_SHORTS
            }
            val isShortsLabel = text == "shorts" || desc == "shorts" ||
                desc.startsWith("shorts,") || desc.startsWith("shorts ")
            val isSelectedTab = node.selected ||
                desc.contains("selected") || desc.contains("seçili")
            if (isSelectedTab && (id.contains("pivot_bar_shorts") || isShortsLabel)) {
                return ShortFormTarget.YOUTUBE_SHORTS
            }
        }

        // Litho-rendered Shorts players sometimes omit view IDs; detect by exclusive Shorts controls
        // only when no standard long-form watch player is active.
        if (!hasNormalWatchPlayer) {
            val hasShortsPlayerDescription = nodes.any { node ->
                val desc = node.contentDescription?.lowercase(Locale.ROOT).orEmpty()
                desc.contains("shorts player") || desc.contains("shorts oynatıcı")
            }
            if (hasShortsPlayerDescription) {
                return ShortFormTarget.YOUTUBE_SHORTS
            }
        }
        return null
    }

    private fun detectBrowser(
        nodes: List<UiNodeSnapshot>,
        config: ShortFormFilterConfig
    ): ShortFormTarget? {
        if (!config.blockBrowserShorts && !config.blockStreamingSites) return null

        for (node in nodes) {
            val id = node.viewId?.lowercase(Locale.ROOT).orEmpty()
            val isAddressBar = URL_BAR_VIEW_MARKERS.any { id.contains(it) }
            if (!isAddressBar) continue

            val candidate = "${node.text.orEmpty()} ${node.contentDescription.orEmpty()}"
                .lowercase(Locale.ROOT)
            if (config.blockBrowserShorts && SHORT_VIDEO_URL_PATTERNS.any { candidate.contains(it) }) {
                return ShortFormTarget.BROWSER_SHORT_VIDEO
            }
            if (config.blockStreamingSites && STREAMING_URL_PATTERNS.any { candidate.contains(it) }) {
                return ShortFormTarget.STREAMING_SITE
            }
        }
        return null
    }
}
