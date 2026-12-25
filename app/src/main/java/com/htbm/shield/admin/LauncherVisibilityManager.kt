package com.htbm.shield.admin

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/**
 * Toggles visibility of the HTBM launcher icon alias in the home screen / app drawer.
 * When hidden, HTBM remains accessible via the Quick Settings tile or active VPN notification.
 */
object LauncherVisibilityManager {

    private const val LAUNCHER_ALIAS_CLASS = "com.htbm.shield.LauncherAlias"

    fun isLauncherIconHidden(context: Context): Boolean {
        val component = ComponentName(context, LAUNCHER_ALIAS_CLASS)
        val state = context.packageManager.getComponentEnabledSetting(component)
        return state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED
    }

    fun setLauncherIconHidden(context: Context, hide: Boolean) {
        val component = ComponentName(context, LAUNCHER_ALIAS_CLASS)
        val newState = if (hide) {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        }
        context.packageManager.setComponentEnabledSetting(
            component,
            newState,
            PackageManager.DONT_KILL_APP
        )
    }
}
