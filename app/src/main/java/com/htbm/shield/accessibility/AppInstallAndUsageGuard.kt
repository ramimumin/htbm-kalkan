package com.htbm.shield.accessibility

import java.util.Locale

/**
 * Represents a user-banned app or game (e.g. an addictive game they deleted and don't want to re-download).
 * [packageName] may be null when the user typed a game/app name manually after uninstalling it.
 */
data class BlockedAppRule(
    val id: String,
    val label: String,
    val packageName: String? = null
) {
    fun toStorageString(): String {
        val safeLabel = label.replace("|", " ").trim()
        val safePkg = packageName?.replace("|", "")?.trim().orEmpty()
        return "$safeLabel|$safePkg"
    }

    companion object {
        fun fromStorageString(raw: String): BlockedAppRule? {
            val parts = raw.split('|', limit = 2)
            val label = parts.getOrNull(0)?.trim().orEmpty()
            val pkg = parts.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }
            if (label.isEmpty() && pkg == null) return null
            val effectiveLabel = label.ifEmpty { pkg.orEmpty() }
            val key = (pkg ?: effectiveLabel).lowercase(Locale.ROOT)
            return BlockedAppRule(id = key, label = effectiveLabel, packageName = pkg)
        }
    }
}

/**
 * Pure Kotlin detector that blocks Play Store downloads, APK sideloading, launching banned
 * apps/games, and searching/re-downloading deleted banned games in Play Store.
 */
object AppInstallAndUsageGuard {

    const val PLAY_STORE_PACKAGE = "com.android.vending"
    const val MIN_APP_LABEL_LENGTH = 3

    val INSTALLER_PACKAGES: Set<String> = setOf(
        "com.google.android.packageinstaller",
        "com.android.packageinstaller",
        "com.miui.global.packageinstaller",
        "com.miui.packageinstaller",
        "com.samsung.android.packageinstaller"
    )

    private val PLAY_STORE_EXACT_INSTALL_BUTTONS = setOf(
        "yükle",
        "install",
        "indir",
        "get",
        "تثبيت",
        "تنزيل"
    )

    private val PLAY_STORE_ACTIVE_DOWNLOAD_MARKERS = listOf(
        "yükleniyor",
        "indiriliyor",
        "bekleniyor",
        "downloading",
        "installing",
        "pending",
        "جارٍ التثبيت",
        "جاري التثبيت",
        "جارٍ التنزيل",
        "جاري التنزيل",
        "في انتظار"
    )

    private val INSTALLER_PROMPT_MARKERS = listOf(
        "bu uygulamayı yüklemek istiyor musunuz",
        "bu uygulama yüklensin mi",
        "do you want to install",
        "install this app",
        "هل تريد تثبيت هذا التطبيق",
        "تثبيت",
        "yükle",
        "install"
    )

    private val NON_ALNUM_REGEX = Regex("[^\\p{L}\\p{N}_]+")

    /**
     * Checks if launching [packageName] directly is forbidden by [bannedApps].
     */
    fun matchLaunchedPackage(packageName: String, bannedApps: List<BlockedAppRule>): BlockedAppRule? {
        if (bannedApps.isEmpty()) return null
        val target = packageName.lowercase(Locale.ROOT)
        return bannedApps.firstOrNull { rule ->
            rule.packageName?.equals(target, ignoreCase = true) == true
        }
    }

    /**
     * Checks if the user is viewing or searching for a banned app/game inside Play Store or an APK installer.
     */
    fun matchBannedAppInStoreOrInstaller(
        packageName: String,
        nodes: List<UiNodeSnapshot>,
        bannedApps: List<BlockedAppRule>
    ): BlockedAppRule? {
        if (bannedApps.isEmpty()) return null
        if (packageName != PLAY_STORE_PACKAGE && packageName !in INSTALLER_PACKAGES) return null

        for (node in nodes) {
            val combined = NsfwSearchDetector.normalizeText(
                "${node.text.orEmpty()} ${node.contentDescription.orEmpty()}"
            )
            if (combined.isEmpty()) continue
            val compact = " ${NON_ALNUM_REGEX.replace(combined, " ").trim()} "

            for (rule in bannedApps) {
                val pkg = rule.packageName?.lowercase(Locale.ROOT)
                if (pkg != null && combined.contains(pkg)) {
                    return rule
                }
                val normLabel = NsfwSearchDetector.normalizeText(rule.label)
                val compactLabel = NON_ALNUM_REGEX.replace(normLabel, " ").trim()
                if (compactLabel.length >= MIN_APP_LABEL_LENGTH && compact.contains(" $compactLabel ")) {
                    return rule
                }
            }
        }
        return null
    }

    private fun normalizeLabel(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        return raw.trim()
            .lowercase(Locale.ROOT)
            .replace("\u0307", "")
    }

    /**
     * Returns true if Play Store is displaying an install button / active download or if an
     * APK installer is prompting to install a package (excluding HTBM self-updates when unlocked).
     */
    fun isInstallAttempt(
        packageName: String,
        nodes: List<UiNodeSnapshot>,
        strictLockActive: Boolean
    ): Boolean {
        if (packageName == PLAY_STORE_PACKAGE) {
            for (node in nodes) {
                val text = normalizeLabel(node.text)
                val desc = normalizeLabel(node.contentDescription)

                if (text in PLAY_STORE_EXACT_INSTALL_BUTTONS || desc in PLAY_STORE_EXACT_INSTALL_BUTTONS) {
                    return true
                }
                if (PLAY_STORE_ACTIVE_DOWNLOAD_MARKERS.any { text.contains(it) || desc.contains(it) }) {
                    return true
                }
            }
            return false
        }

        if (packageName in INSTALLER_PACKAGES) {
            val mentionsHtbm = nodes.any { node ->
                val combined = "${normalizeLabel(node.text)} ${normalizeLabel(node.contentDescription)}"
                combined.contains("htbm") || combined.contains("com.htbm.shield")
            }
            // Allow manual HTBM self-update when strict lock is off; block everything when strict lock is active.
            if (mentionsHtbm && !strictLockActive) return false

            // Only treat as install attempt if it's not an uninstall dialog.
            val isUninstallScreen = nodes.any { node ->
                val combined = "${normalizeLabel(node.text)} ${normalizeLabel(node.contentDescription)}"
                combined.contains("kaldır") || combined.contains("uninstall") || combined.contains("إلغاء التثبيت")
            }
            if (isUninstallScreen) return false

            return nodes.any { node ->
                val text = normalizeLabel(node.text)
                val desc = normalizeLabel(node.contentDescription)
                INSTALLER_PROMPT_MARKERS.any { marker ->
                    text == marker || desc == marker ||
                        text.contains("yüklemek istiyor") ||
                        text.contains("want to install") ||
                        text.contains("تثبيت هذا التطبيق")
                }
            }
        }

        return false
    }
}
