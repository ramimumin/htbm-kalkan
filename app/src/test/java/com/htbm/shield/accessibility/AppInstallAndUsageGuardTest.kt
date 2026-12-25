package com.htbm.shield.accessibility

import com.htbm.shield.vpn.AdultDomainFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppInstallAndUsageGuardTest {

    @Test
    fun `blocks Play Store install and downloading states while allowing browsing`() {
        val playStoreInstallBtn = listOf(
            UiNodeSnapshot("com.android.vending:id/0_resource_name_obfuscated", "PUBG Mobile", null),
            UiNodeSnapshot("com.android.vending:id/install_button", "Yükle", null)
        )
        assertTrue(AppInstallAndUsageGuard.isInstallAttempt("com.android.vending", playStoreInstallBtn, strictLockActive = false))

        val playStoreDownloading = listOf(
            UiNodeSnapshot(null, "İndiriliyor...", null)
        )
        assertTrue(AppInstallAndUsageGuard.isInstallAttempt("com.android.vending", playStoreDownloading, strictLockActive = true))

        val playStoreHome = listOf(
            UiNodeSnapshot(null, "Uygulamalar", null),
            UiNodeSnapshot(null, "Sizin için önerilenler", null)
        )
        assertFalse(AppInstallAndUsageGuard.isInstallAttempt("com.android.vending", playStoreHome, strictLockActive = true))
    }

    @Test
    fun `matches deleted banned games in Play Store and launched banned packages`() {
        val pubg = BlockedAppRule(id = "pubg", label = "PUBG Mobile", packageName = null)
        val brawl = BlockedAppRule(id = "com.supercell.brawlstars", label = "Brawl Stars", packageName = "com.supercell.brawlstars")
        val rules = listOf(pubg, brawl)

        assertNotNull(AppInstallAndUsageGuard.matchLaunchedPackage("com.supercell.brawlstars", rules))
        assertNull(AppInstallAndUsageGuard.matchLaunchedPackage("com.whatsapp", rules))

        val playStoreSearchForDeletedGame = listOf(
            UiNodeSnapshot("com.android.vending:id/search_box_text_input", "PUBG Mobile", null)
        )
        assertEquals(
            pubg,
            AppInstallAndUsageGuard.matchBannedAppInStoreOrInstaller("com.android.vending", playStoreSearchForDeletedGame, rules)
        )

        val apkSideload = listOf(
            UiNodeSnapshot(null, "Bu uygulamayı yüklemek istiyor musunuz?", null),
            UiNodeSnapshot(null, "Clash Royale", null)
        )
        assertTrue(AppInstallAndUsageGuard.isInstallAttempt("com.miui.global.packageinstaller", apkSideload, strictLockActive = true))
    }

    @Test
    fun `allows manual HTBM self-update only when strict lock is inactive`() {
        val htbmApkPrompt = listOf(
            UiNodeSnapshot(null, "HTBM Kalkan", null),
            UiNodeSnapshot(null, "Bu uygulamayı yüklemek istiyor musunuz?", null),
            UiNodeSnapshot(null, "Yükle", null)
        )
        assertFalse(AppInstallAndUsageGuard.isInstallAttempt("com.miui.global.packageinstaller", htbmApkPrompt, strictLockActive = false))
        assertTrue(AppInstallAndUsageGuard.isInstallAttempt("com.miui.global.packageinstaller", htbmApkPrompt, strictLockActive = true))
    }

    @Test
    fun `custom domain helper normalizes URLs and matches subdomains`() {
        assertEquals("ornek.com", AdultDomainFilter.normalizeCustomDomainInput("https://www.ornek.com/sayfa?a=1"))
        assertTrue(AdultDomainFilter.matchesAnyCustomDomain("m.ornek.com", listOf("ornek.com")))
        assertFalse(AdultDomainFilter.matchesAnyCustomDomain("google.com", listOf("ornek.com")))
    }
}
