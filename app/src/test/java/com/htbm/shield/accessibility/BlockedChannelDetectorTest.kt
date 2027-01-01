package com.htbm.shield.accessibility

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BlockedChannelDetectorTest {

    @Test
    fun `normalizes handles, channel names, and pasted channel URLs`() {
        assertEquals("elraenn", BlockedChannelDetector.normalizeChannelInput("@Elraenn"))
        assertEquals("mrbeast", BlockedChannelDetector.normalizeChannelInput("https://www.youtube.com/@MrBeast?si=abc"))
        assertEquals("yayinci_tr", BlockedChannelDetector.normalizeChannelInput("https://kick.com/yayinci_tr"))
        assertEquals("kanal adi", BlockedChannelDetector.normalizeChannelInput("  Kanal   Adı "))
    }

    @Test
    fun `detects banned channels across YouTube, Instagram, and browsers without false positives`() {
        val banned = setOf("@mrbeast", "elraenn", "https://kick.com/teststreamer")

        // Feed/search thumbnail mentioning a banned channel must NOT block YouTube browsing
        val ytFeedOnly = listOf(
            UiNodeSnapshot("com.google.android.youtube:id/channel_name", "MrBeast", null),
            UiNodeSnapshot("com.google.android.youtube:id/title", "Elraenn en komik anlar", null)
        )
        assertNull(BlockedChannelDetector.detectBlockedChannel("com.google.android.youtube", ytFeedOnly, banned))

        // Actually watching a banned channel's video -> blocked
        val ytWatchMatch = listOf(
            UiNodeSnapshot("com.google.android.youtube:id/watch_player", null, null),
            UiNodeSnapshot("com.google.android.youtube:id/channel_name", "MrBeast", null)
        )
        assertEquals("@mrbeast", BlockedChannelDetector.detectBlockedChannel("com.google.android.youtube", ytWatchMatch, banned))

        // Opening a banned channel's profile page (without playing a video) -> allowed
        val ytChannelPageOnly = listOf(
            UiNodeSnapshot("com.google.android.youtube:id/channel_header", "MrBeast", null),
            UiNodeSnapshot("com.google.android.youtube:id/channel_handle", "@mrbeast", null)
        )
        assertNull(BlockedChannelDetector.detectBlockedChannel("com.google.android.youtube", ytChannelPageOnly, banned))

        // Watching a different channel whose title mentions a banned channel -> allowed
        val ytOtherVideoMention = listOf(
            UiNodeSnapshot("com.google.android.youtube:id/watch_player", null, null),
            UiNodeSnapshot("com.google.android.youtube:id/channel_name", "Kotlin Developers", null),
            UiNodeSnapshot("com.google.android.youtube:id/title", "MrBeast challenge review", null)
        )
        assertNull(BlockedChannelDetector.detectBlockedChannel("com.google.android.youtube", ytOtherVideoMention, banned))

        val igMatch = listOf(
            UiNodeSnapshot("com.instagram.android:id/profile_header_full_name", "@elraenn", null)
        )
        assertEquals("elraenn", BlockedChannelDetector.detectBlockedChannel("com.instagram.android", igMatch, banned))

        val browserUrlMatch = listOf(
            UiNodeSnapshot("com.android.chrome:id/url_bar", "kick.com/teststreamer", null)
        )
        assertEquals("https://kick.com/teststreamer", BlockedChannelDetector.detectBlockedChannel("com.android.chrome", browserUrlMatch, banned))

        // HTBM itself must never be blocked when managing the list
        assertNull(BlockedChannelDetector.detectBlockedChannel("com.htbm.shield", ytWatchMatch, banned))

        // Unrelated educational channel should pass
        val normalYt = listOf(
            UiNodeSnapshot("com.google.android.youtube:id/watch_player", null, null),
            UiNodeSnapshot("com.google.android.youtube:id/channel_name", "Kotlin Developers", null)
        )
        assertNull(BlockedChannelDetector.detectBlockedChannel("com.google.android.youtube", normalYt, banned))
    }
}
