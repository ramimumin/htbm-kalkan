package com.htbm.shield.accessibility

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NsfwSearchDetectorTest {

    @Test
    fun `detects explicit English, Turkish, and Arabic searches including diacritics and prefixes`() {
        val chromeSearch = listOf(
            UiNodeSnapshot("com.android.chrome:id/url_bar", "pornhub indir", null)
        )
        assertTrue(NsfwSearchDetector.isExplicitSearch("com.android.chrome", chromeSearch))

        val telegramSearch = listOf(
            UiNodeSnapshot("org.telegram.messenger:id/search_src_text", "nsfw channel", null)
        )
        assertTrue(NsfwSearchDetector.isExplicitSearch("org.telegram.messenger", telegramSearch))

        // Arabic with hamza, teh marbuta, diacritics, and 'ال' prefix
        val arabicGoogleSearch = listOf(
            UiNodeSnapshot("com.google.android.googlequicksearchbox:id/search_box", "أفلام إباحيّة", null)
        )
        assertTrue(NsfwSearchDetector.isExplicitSearch("com.google.android.googlequicksearchbox", arabicGoogleSearch))

        val arabicPrefixSearch = listOf(
            UiNodeSnapshot("com.mi.globalbrowser:id/url", "مقاطع السكس", null)
        )
        assertTrue(NsfwSearchDetector.isExplicitSearch("com.mi.globalbrowser", arabicPrefixSearch))

        // URL-encoded Arabic query in Chrome omnibox
        val encodedArabicUrl = listOf(
            UiNodeSnapshot("com.android.chrome:id/url_bar", "google.com/search?q=%D8%B3%D9%83%D8%B3", null)
        )
        assertTrue(NsfwSearchDetector.isExplicitSearch("com.android.chrome", encodedArabicUrl))
    }

    @Test
    fun `does not false-positive on normal Arabic, Turkish, or English educational searches`() {
        val normalSearch = listOf(
            UiNodeSnapshot("com.android.chrome:id/url_bar", "kotlin android tutorial", null)
        )
        assertFalse(NsfwSearchDetector.isExplicitSearch("com.android.chrome", normalSearch))

        val normalArabic = listOf(
            UiNodeSnapshot("com.android.chrome:id/url_bar", "أخبار الجنسية والإقامة اليوم", null),
            UiNodeSnapshot("com.android.chrome:id/title", "تعلم البرمجة بالعربية", null)
        )
        assertFalse(NsfwSearchDetector.isExplicitSearch("com.android.chrome", normalArabic))

        // Webpage photo captions / image alt text / makeup color "nude" in Chrome must never false-positive
        val normalChromePhotoPage = listOf(
            UiNodeSnapshot("com.android.chrome:id/url_bar", "https://images.example.com/gallery/sunset-nude-beige.jpg", null),
            UiNodeSnapshot(null, "Related photo: xxx large wallpaper sex education chart", null),
            UiNodeSnapshot(null, "Nude lipstick palette photo", null),
            UiNodeSnapshot("com.android.chrome:id/search_result_title", "Some search snippet with xxx", null),
            UiNodeSnapshot("com.google.android.googlequicksearchbox:id/search_suggestion_text", "naked cake recipe", null)
        )
        assertFalse(NsfwSearchDetector.isExplicitSearch("com.android.chrome", normalChromePhotoPage))
        assertFalse(NsfwSearchDetector.isExplicitSearch("com.google.android.googlequicksearchbox", normalChromePhotoPage))
    }

    @Test
    fun `blocks alternate bypass browsers and Play Store VPN or browser searches`() {
        assertTrue("com.yandex.browser" in ShortFormFeedDetector.ALTERNATE_BYPASS_BROWSERS)
        assertTrue("com.opera.mini.native" in ShortFormFeedDetector.ALTERNATE_BYPASS_BROWSERS)
        assertTrue("org.torproject.torbrowser" in ShortFormFeedDetector.ALTERNATE_BYPASS_BROWSERS)
        assertTrue("com.aloha.browser" in ShortFormFeedDetector.ALTERNATE_BYPASS_BROWSERS)
        assertFalse("com.android.chrome" in ShortFormFeedDetector.ALTERNATE_BYPASS_BROWSERS)

        val playStoreVpnSearch = listOf(
            UiNodeSnapshot("com.android.vending:id/search_box_text_input", "yandex browser", null)
        )
        assertTrue(NsfwSearchDetector.isBypassStoreSearch(NsfwSearchDetector.PLAY_STORE_PACKAGE, playStoreVpnSearch))

        val playStoreNormal = listOf(
            UiNodeSnapshot("com.android.vending:id/search_box_text_input", "duolingo", null)
        )
        assertFalse(NsfwSearchDetector.isBypassStoreSearch(NsfwSearchDetector.PLAY_STORE_PACKAGE, playStoreNormal))
    }

    @Test
    fun `detects X, Reddit, and Telegram sensitive or NSFW screens and grayscale targets`() {
        val xSensitive = listOf(
            UiNodeSnapshot(null, "Hassas içerik uyarısı: Bu gönderi yetişkinlere yönelik olabilir", null)
        )
        assertTrue(NsfwSearchDetector.isSensitiveSocialScreen("com.twitter.android", xSensitive))

        val redditNsfw = listOf(
            UiNodeSnapshot("com.reddit.frontpage:id/nsfw_badge", "NSFW", null)
        )
        assertTrue(NsfwSearchDetector.isSensitiveSocialScreen("com.reddit.frontpage", redditNsfw))

        val telegramArabicSensitive = listOf(
            UiNodeSnapshot(null, "محتوى حساس للبالغين", null)
        )
        assertTrue(NsfwSearchDetector.isSensitiveSocialScreen("org.telegram.messenger", telegramArabicSensitive))

        val normalTelegram = listOf(
            UiNodeSnapshot(null, "Ders notları grubu", null),
            UiNodeSnapshot(
                null,
                "Bugün haberlerde sosyal medya platformlarının hassas içerik politikaları ve yeni düzenlemeler hakkında uzun bir makale okudum, gerçekten çok faydalıydı.",
                null
            )
        )
        assertFalse(NsfwSearchDetector.isSensitiveSocialScreen("org.telegram.messenger", normalTelegram))

        assertTrue(GrayscaleFocusController.isGrayscaleTarget("com.instagram.android"))
        assertTrue(GrayscaleFocusController.isGrayscaleTarget("com.google.android.youtube"))
        assertFalse(GrayscaleFocusController.isGrayscaleTarget("com.whatsapp"))
    }
}
