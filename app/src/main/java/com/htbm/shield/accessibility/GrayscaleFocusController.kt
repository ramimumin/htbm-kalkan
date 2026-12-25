package com.htbm.shield.accessibility

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.core.content.ContextCompat

/**
 * Toggles system-wide monochrome (grayscale) display mode when the user enters distracting
 * social or video apps, reducing visual dopamine appeal.
 *
 * Requires WRITE_SECURE_SETTINGS (granted via Device Owner or a one-time ADB command).
 */
object GrayscaleFocusController {

    private const val SETTING_DALTONIZER_ENABLED = "accessibility_display_daltonizer_enabled"
    private const val SETTING_DALTONIZER_MODE = "accessibility_display_daltonizer"
    private const val DALTONIZER_MONOCHROMACY = 0

    val TARGET_PACKAGES: Set<String> = setOf(
        ShortFormFeedDetector.INSTAGRAM_PACKAGE,
        ShortFormFeedDetector.YOUTUBE_PACKAGE,
        "com.twitter.android",
        "com.twitter.android.lite",
        "com.reddit.frontpage",
        "com.snapchat.android",
        "com.facebook.katana"
    ) + ShortFormFeedDetector.TIKTOK_PACKAGES

    const val ADB_GRANT_COMMAND =
        "adb shell pm grant com.htbm.shield android.permission.WRITE_SECURE_SETTINGS"

    fun hasSecureSettingsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_SECURE_SETTINGS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun isGrayscaleTarget(packageName: String): Boolean = packageName in TARGET_PACKAGES

    fun setGrayscaleEnabled(context: Context, enable: Boolean): Boolean {
        if (!hasSecureSettingsPermission(context)) return false
        return runCatching {
            val resolver = context.contentResolver
            if (enable) {
                Settings.Secure.putInt(resolver, SETTING_DALTONIZER_MODE, DALTONIZER_MONOCHROMACY)
                Settings.Secure.putInt(resolver, SETTING_DALTONIZER_ENABLED, 1)
            } else {
                Settings.Secure.putInt(resolver, SETTING_DALTONIZER_ENABLED, 0)
            }
            true
        }.getOrDefault(false)
    }
}
