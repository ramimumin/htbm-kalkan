package com.htbm.shield.accessibility

import java.util.Locale

/**
 * Pure Kotlin classifier that detects tamper attempts in Android Settings, OEM security centers,
 * accessibility settings, and package installers.
 *
 * Allows opening Settings, Developer Options, Wi-Fi, and app lists normally; intervenes only on
 * HTBM's own App Info, Device Admin, Accessibility detail/stop screens, and follow-up dialogs.
 */
object SettingsGuardMatcher {

    const val ANDROID_SYSTEM_PACKAGE = "android"

    val GUARDED_PACKAGES: Set<String> = setOf(
        "com.android.settings",
        "com.samsung.accessibility",
        "com.google.android.apps.accessibility",
        "com.google.android.packageinstaller",
        "com.android.packageinstaller",
        "com.miui.global.packageinstaller",
        "com.miui.packageinstaller",
        "com.samsung.android.packageinstaller",
        "com.miui.securitycenter",
        "com.samsung.android.lool",
        "com.oplus.safecenter",
        "com.coloros.safecenter",
        ANDROID_SYSTEM_PACKAGE
    )

    private val APP_MARKERS = listOf(
        "htbm",
        "com.htbm.shield"
    )

    // Headers present on the Accessibility service list screens (where tapping HTBM opens its detail page).
    private val ACCESSIBILITY_LIST_HEADERS = listOf(
        "yüklü uygulamalar",
        "indirilen uygulamalar",
        "installed apps",
        "installed services",
        "downloaded apps",
        "downloaded services",
        "التطبيقات المثبتة",
        "الخدمات التي تم تنزيلها"
    )

    private val TAMPER_KEYWORDS = listOf(
        // Turkish Settings / Installer / Accessibility phrases
        "kaldır",
        "kaldırılsın",
        "devre dışı bırak",
        "devre dışı",
        "durmaya zorla",
        "durdurulsun",
        "durdur",
        "kullanımı durdur",
        "kapatılsın",
        "kapat",
        "verileri temizle",
        "verileri sil",
        "veriyi sil",
        "tüm verileri sil",
        "cihaz yöneticisi",
        "cihaz yönetici",
        "vpn bağlantısını kes",
        "kısayol",
        "bağımlılık oluşturan",
        "kurcalanmasını engeller",
        // English Settings / Installer / Accessibility phrases
        "uninstall",
        "deactivate",
        "remove active admin",
        "force stop",
        "clear data",
        "clear storage",
        "device admin",
        "disconnect vpn",
        "forget vpn",
        "turn off",
        "stop",
        "shortcut",
        "keeps settings safe",
        "blocks reels",
        // Arabic Settings / Installer / Accessibility phrases
        "إلغاء التثبيت",
        "فرض الإيقاف",
        "إيقاف إجباري",
        "إيقاف التشغيل",
        "تعطيل",
        "إلغاء التفعيل",
        "مسح البيانات",
        "محو البيانات",
        "مشرف الجهاز",
        "الاختصار",
        "إيقاف"
    )

    private val CONFIRMATION_DIALOG_KEYWORDS = listOf(
        "kaldır",
        "kaldırılsın",
        "devre dışı bırak",
        "durmaya zorla",
        "durdurulsun",
        "durdur",
        "kapatılsın",
        "kapat",
        "verileri temizle",
        "veriyi sil",
        "tüm verileri sil",
        "cihaz yöneticisi",
        "uninstall",
        "deactivate",
        "remove active admin",
        "force stop",
        "turn off",
        "stop",
        "clear data",
        "إلغاء التثبيت",
        "فرض الإيقاف",
        "إيقاف إجباري",
        "إيقاف التشغيل",
        "إيقاف",
        "تعطيل",
        "إلغاء التفعيل",
        "مسح البيانات"
    )

    private fun normalizeLower(raw: String): String {
        return raw.trim().lowercase(Locale.ROOT).replace("\u0307", "")
    }

    /**
     * Returns true if any visible text on screen references HTBM.
     */
    fun mentionsApp(screenTexts: List<String>): Boolean {
        if (screenTexts.isEmpty()) return false
        return screenTexts.any { raw ->
            val lower = normalizeLower(raw)
            APP_MARKERS.any { marker -> lower.contains(marker) }
        }
    }

    /**
     * Returns true when the visible Settings/Accessibility/Installer text indicates an attempt
     * to disable, stop, force-stop, clear data, or uninstall HTBM while strict lock is active.
     */
    fun isTamperAttempt(
        packageName: String,
        screenTexts: List<String>,
        recentAppContextActive: Boolean = false
    ): Boolean {
        if (packageName !in GUARDED_PACKAGES) return false
        if (screenTexts.isEmpty()) return false

        val normalized = screenTexts
            .asSequence()
            .map { normalizeLower(it) }
            .filter { it.isNotEmpty() }
            .toList()

        val mentionsApp = normalized.any { text ->
            APP_MARKERS.any { marker -> text.contains(marker) }
        }

        // System package "android" is only checked for immediate follow-up confirmation modals.
        if (packageName == ANDROID_SYSTEM_PACKAGE) {
            if (!mentionsApp && !recentAppContextActive) return false
            return normalized.any { text ->
                CONFIRMATION_DIALOG_KEYWORDS.any { keyword -> text.contains(keyword) }
            }
        }

        if (mentionsApp) {
            // Do not block the outer Accessibility "Installed/Downloaded apps" list before the user taps HTBM.
            val hasDetailOrStopControl = normalized.any { text ->
                text.contains("kısayol") || text.contains("shortcut") || text.contains("الاختصار") ||
                    text.contains("kapatılsın") || text.contains("durdurulsun") ||
                    text.contains("durdur") || text.contains("turn off") ||
                    text.contains("force stop") || text.contains("durmaya zorla") ||
                    text.contains("kaldır") || text.contains("uninstall") ||
                    text.contains("devre dışı") || text.contains("deactivate") ||
                    text.contains("إيقاف") || text.contains("تعطيل") || text.contains("إلغاء التثبيت")
            }
            val isAccessibilityList = normalized.any { text ->
                ACCESSIBILITY_LIST_HEADERS.any { header -> text == header || text.contains(header) }
            } && !hasDetailOrStopControl
            if (isAccessibilityList) return false

            return normalized.any { text ->
                TAMPER_KEYWORDS.any { keyword -> text.contains(keyword) }
            }
        }

        if (recentAppContextActive) {
            return normalized.any { text ->
                CONFIRMATION_DIALOG_KEYWORDS.any { keyword -> text.contains(keyword) }
            }
        }

        return false
    }
}
