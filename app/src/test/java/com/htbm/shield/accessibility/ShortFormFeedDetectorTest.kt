package com.htbm.shield.accessibility

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShortFormFeedDetectorTest {

    private val defaultConfig = ShortFormFilterConfig()

    @Test
    fun `detects Instagram Reels viewer and selected Reels tab without blocking Home or DM`() {
        // Home feed / DM has unselected clips_tab in bottom bar -> must NOT block
        val homeNodes = listOf(
            UiNodeSnapshot("com.instagram.android:id/feed_tab", null, "Ana Sayfa", selected = true),
            UiNodeSnapshot("com.instagram.android:id/clips_tab", null, "Reels", selected = false),
            UiNodeSnapshot("com.instagram.android:id/direct_inbox_container", null, null, selected = false)
        )
        assertNull(ShortFormFeedDetector.detect(ShortFormFeedDetector.INSTAGRAM_PACKAGE, homeNodes, defaultConfig))

        // Active Reels viewer -> MUST block
        val reelsNodes = listOf(
            UiNodeSnapshot("com.instagram.android:id/clips_viewer_view_pager", null, null, selected = false),
            UiNodeSnapshot("com.instagram.android:id/clips_tab", null, "Reels", selected = true)
        )
        assertEquals(
            ShortFormTarget.INSTAGRAM_REELS,
            ShortFormFeedDetector.detect(ShortFormFeedDetector.INSTAGRAM_PACKAGE, reelsNodes, defaultConfig)
        )
    }

    @Test
    fun `respects Instagram Explore toggle`() {
        val exploreNodes = listOf(
            UiNodeSnapshot("com.instagram.android:id/search_tab", null, "Ara ve Keşfet", selected = true),
            UiNodeSnapshot("com.instagram.android:id/explore_grid", null, null, selected = false)
        )
        assertEquals(
            ShortFormTarget.INSTAGRAM_EXPLORE,
            ShortFormFeedDetector.detect(ShortFormFeedDetector.INSTAGRAM_PACKAGE, exploreNodes, defaultConfig)
        )

        val allowExploreConfig = defaultConfig.copy(blockInstagramExplore = false)
        assertNull(
            ShortFormFeedDetector.detect(ShortFormFeedDetector.INSTAGRAM_PACKAGE, exploreNodes, allowExploreConfig)
        )
    }

    @Test
    fun `detects YouTube Shorts player while allowing long-form videos`() {
        val normalVideoNodes = listOf(
            UiNodeSnapshot("com.google.android.youtube:id/watch_player", null, "Oynatıcı", selected = false),
            UiNodeSnapshot("com.google.android.youtube:id/title", "Sistem Tasarımı Dersi", null, selected = false)
        )
        assertNull(
            ShortFormFeedDetector.detect(ShortFormFeedDetector.YOUTUBE_PACKAGE, normalVideoNodes, defaultConfig)
        )

        val shortsNodes = listOf(
            UiNodeSnapshot("com.google.android.youtube:id/reel_watch_player", null, null, selected = false)
        )
        assertEquals(
            ShortFormTarget.YOUTUBE_SHORTS,
            ShortFormFeedDetector.detect(ShortFormFeedDetector.YOUTUBE_PACKAGE, shortsNodes, defaultConfig)
        )

        val localizedTabNodes = listOf(
            UiNodeSnapshot(null, "Shorts", "Shorts, seçili", selected = false)
        )
        assertEquals(
            ShortFormTarget.YOUTUBE_SHORTS,
            ShortFormFeedDetector.detect(ShortFormFeedDetector.YOUTUBE_PACKAGE, localizedTabNodes, defaultConfig)
        )

        val dynShortsNodes = listOf(
            UiNodeSnapshot("com.google.android.youtube:id/reel_dyn_remix", null, "Remiksle", selected = false)
        )
        assertEquals(
            ShortFormTarget.YOUTUBE_SHORTS,
            ShortFormFeedDetector.detect(ShortFormFeedDetector.YOUTUBE_PACKAGE, dynShortsNodes, defaultConfig)
        )
    }

    @Test
    fun `detects TikTok and browser short-video URLs`() {
        assertEquals(
            ShortFormTarget.TIKTOK,
            ShortFormFeedDetector.detect("com.zhiliaoapp.musically", emptyList(), defaultConfig)
        )

        val chromeShortsNodes = listOf(
            UiNodeSnapshot("com.android.chrome:id/url_bar", "m.youtube.com/shorts/xyz123", null, selected = false)
        )
        assertEquals(
            ShortFormTarget.BROWSER_SHORT_VIDEO,
            ShortFormFeedDetector.detect("com.android.chrome", chromeShortsNodes, defaultConfig)
        )

        val chromeNormalNodes = listOf(
            UiNodeSnapshot("com.android.chrome:id/url_bar", "m.youtube.com/watch?v=dQw4w9WgXcQ", null, selected = false)
        )
        assertNull(
            ShortFormFeedDetector.detect("com.android.chrome", chromeNormalNodes, defaultConfig)
        )

        val chromeKickNodes = listOf(
            UiNodeSnapshot("com.android.chrome:id/url_bar", "kick.com/browse", null, selected = false)
        )
        assertEquals(
            ShortFormTarget.STREAMING_SITE,
            ShortFormFeedDetector.detect("com.android.chrome", chromeKickNodes, defaultConfig)
        )
    }
}
