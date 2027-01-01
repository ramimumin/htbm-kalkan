package com.htbm.shield.accessibility

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsGuardMatcherTest {

    @Test
    fun `detects Turkish uninstall and force-stop screens across Android and Xiaomi MIUI`() {
        assertTrue(
            SettingsGuardMatcher.isTamperAttempt(
                packageName = "com.android.settings",
                screenTexts = listOf("Uygulama bilgileri", "HTBM Kalkan", "Kaldır", "Durmaya zorla")
            )
        )
        assertTrue(
            SettingsGuardMatcher.isTamperAttempt(
                packageName = "com.miui.global.packageinstaller",
                screenTexts = listOf("HTBM Kalkan", "Bu uygulamayı kaldırmak istiyor musunuz?", "Kaldır")
            )
        )
        assertTrue(
            SettingsGuardMatcher.isTamperAttempt(
                packageName = "com.miui.securitycenter",
                screenTexts = listOf("Uygulama bilgisi", "HTBM Kalkan", "Durmaya zorla", "Verileri temizle")
            )
        )
    }

    @Test
    fun `never intercepts home screen launchers so swiping left or right works normally`() {
        assertFalse(
            SettingsGuardMatcher.isTamperAttempt(
                packageName = "com.miui.home",
                screenTexts = listOf("HTBM Kalkan", "Kaldır", "Remove", "Uygulama bilgisi"),
                recentAppContextActive = true
            )
        )
        assertFalse(
            SettingsGuardMatcher.isTamperAttempt(
                packageName = "com.sec.android.app.launcher",
                screenTexts = listOf("HTBM Kalkan", "Uninstall"),
                recentAppContextActive = true
            )
        )
    }

    @Test
    fun `detects Device Admin, Accessibility stop dialogs, and follow-up confirmations`() {
        assertTrue(
            SettingsGuardMatcher.isTamperAttempt(
                packageName = "com.android.settings",
                screenTexts = listOf("Cihaz yöneticisi uygulaması", "HTBM Kalkan", "Devre dışı bırak")
            )
        )
        assertTrue(
            SettingsGuardMatcher.isTamperAttempt(
                packageName = "com.android.settings",
                screenTexts = listOf("HTBM Reels/Shorts ve Ayarlar Kalkanı durdurulsun mu?", "Durdur")
            )
        )
        // Follow-up OS modal right after viewing HTBM in Settings even if app name isn't repeated
        assertTrue(
            SettingsGuardMatcher.isTamperAttempt(
                packageName = "com.miui.global.packageinstaller",
                screenTexts = listOf("Bu cihaz yöneticisi uygulamasını devre dışı bırakıp kaldırmak istiyor musunuz?", "Kaldır"),
                recentAppContextActive = true
            )
        )
    }

    @Test
    fun `allows opening general Settings screens including Developer Options on Samsung`() {
        assertFalse(
            SettingsGuardMatcher.isTamperAttempt(
                packageName = "com.android.settings",
                screenTexts = listOf("Ayarlar", "Bağlantılar", "Geliştirici seçenekleri", "Cihaz bakımı")
            )
        )
        assertFalse(
            SettingsGuardMatcher.isTamperAttempt(
                packageName = "com.android.settings",
                screenTexts = listOf("Erişilebilirlik", "Yüklü uygulamalar", "TalkBack")
            )
        )
    }

    @Test
    fun `blocks Samsung Accessibility stop dialogs and Arabic tamper prompts`() {
        assertTrue(
            SettingsGuardMatcher.isTamperAttempt(
                packageName = "com.samsung.accessibility",
                screenTexts = listOf("HTBM", "Kapat", "Kısayol", "Kapalı")
            )
        )
        assertTrue(
            SettingsGuardMatcher.isTamperAttempt(
                packageName = "android",
                screenTexts = listOf("HTBM", "Durdurulsun mu?", "Durdur")
            )
        )
        assertTrue(
            SettingsGuardMatcher.isTamperAttempt(
                packageName = "com.google.android.packageinstaller",
                screenTexts = listOf("HTBM", "هل تريد إزالة تثبيت هذا التطبيق؟", "إلغاء التثبيت")
            )
        )
        // MIUI detail page keeps "İndirilen uygulamalar" header in tree alongside shortcut/stop controls
        assertTrue(
            SettingsGuardMatcher.isTamperAttempt(
                packageName = "com.android.settings",
                screenTexts = listOf("İndirilen uygulamalar", "HTBM Reels/Shorts ve Ayarlar Kalkanı", "Kısayol", "Kapat")
            )
        )
    }

    @Test
    fun `does not block unrelated Settings screens or other apps`() {
        assertFalse(
            SettingsGuardMatcher.isTamperAttempt(
                packageName = "com.android.settings",
                screenTexts = listOf("Wi-Fi", "Ağ ve internet", "Kayıtlı ağlar")
            )
        )
        assertFalse(
            SettingsGuardMatcher.isTamperAttempt(
                packageName = "com.miui.securitycenter",
                screenTexts = listOf("Uygulama bilgisi", "Instagram", "Kaldır", "Durmaya zorla"),
                recentAppContextActive = false
            )
        )
    }
}
