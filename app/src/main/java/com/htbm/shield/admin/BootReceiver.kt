package com.htbm.shield.admin

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.VpnService
import com.htbm.shield.data.ShieldPreferences
import com.htbm.shield.ui.ShieldNotificationHelper
import com.htbm.shield.vpn.HtbmLocalVpnService

/**
 * Re-applies Device Owner lock policies, restores persistent notification, and restarts local VPN.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }

        val prefs = ShieldPreferences(context)
        DeviceShieldManager(context).applyLockPolicies(prefs.strictLockActive)
        ShieldNotificationHelper.ensurePersistentNotification(context, forceUpdate = true)

        if (prefs.blockAdultContent && VpnService.prepare(context) == null) {
            runCatching { HtbmLocalVpnService.start(context) }
        }
    }
}
