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

        val ytMatch = listOf(
            UiNodeSnapshot("com.google.android.youtube:id/channel_name", "MrBeast", null)
        )
        assertEquals("@mrbeast", BlockedChannelDetector.detectBlockedChannel("com.google.android.youtube", ytMatch, banned))

        val igMatch = listOf(
            UiNodeSnapshot("com.instagram.android:id/profile_header_full_name", "@elraenn", null)
        )
        assertEquals("elraenn", BlockedChannelDetector.detectBlockedChannel("com.instagram.android", igMatch, banned))

        val browserUrlMatch = listOf(
            UiNodeSnapshot("com.android.chrome:id/url_bar", "kick.com/teststreamer", null)
        )
        assertEquals("https://kick.com/teststreamer", BlockedChannelDetector.detectBlockedChannel("com.android.chrome", browserUrlMatch, banned))

        // HTBM itself must never be blocked when managing the list
        assertNull(BlockedChannelDetector.detectBlockedChannel("com.htbm.shield", ytMatch, banned))

        // Unrelated educational channel should pass
        val normalYt = listOf(
            UiNodeSnapshot("com.google.android.youtube:id/channel_name", "Kotlin Developers", null)
        )
        assertNull(BlockedChannelDetector.detectBlockedChannel("com.google.android.youtube", normalYt, banned))
    }
}
