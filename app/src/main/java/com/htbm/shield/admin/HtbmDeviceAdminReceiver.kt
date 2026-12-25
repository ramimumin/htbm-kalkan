package com.htbm.shield.admin

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.UserManager
import com.htbm.shield.data.ShieldPreferences

/**
 * Receives Device Admin and Device Owner lifecycle callbacks for HTBM.
 */
class HtbmDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        val prefs = ShieldPreferences(context)
        DeviceShieldManager(context).applyLockPolicies(prefs.strictLockActive)
    }

    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        super.onProfileProvisioningComplete(context, intent)
        val prefs = ShieldPreferences(context)
        DeviceShieldManager(context).applyLockPolicies(prefs.strictLockActive)
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        val prefs = ShieldPreferences(context)
        val lang = prefs.appLanguage.resolveCode()
        return if (prefs.strictLockActive) {
            when (lang) {
                "ar" -> "قفل HTBM الصارم نشط! يجب إدخال رمز الشاهد داخل التطبيق أولاً."
                "en" -> "HTBM strict lock is active! Enter your Witness PIN inside the app first."
                else -> "HTBM katı kilidi aktif! Önce uygulama içinden Şahit PIN'i girmelisiniz."
            }
        } else {
            when (lang) {
                "ar" -> "درع ضبط النفس على وشك التعطيل. إزالته توقف الحماية."
                "en" -> "HTBM self-control shield is about to be disabled."
                else -> "HTBM öz-kontrol kalkanı kapatılmak üzere. Korumayı kaldırmak bağımlılık kilidini devre dışı bırakır."
            }
        }
    }
}

/**
 * Manages OS-level tamper resistance via DevicePolicyManager (Device Owner & Device Admin).
 */
class DeviceShieldManager(private val context: Context) {

    private val dpm: DevicePolicyManager =
        context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager

    val adminComponent: ComponentName =
        ComponentName(context, HtbmDeviceAdminReceiver::class.java)

    fun isDeviceAdminActive(): Boolean = dpm.isAdminActive(adminComponent)

    fun isDeviceOwnerActive(): Boolean = dpm.isDeviceOwnerApp(context.packageName)

    fun isUninstallBlocked(): Boolean {
        if (!isDeviceOwnerActive()) return false
        return runCatching {
            dpm.isUninstallBlocked(adminComponent, context.packageName)
        }.getOrDefault(false)
    }

    /**
     * Applies baseline and strict-lock OS policies when Device Owner privilege is present.
     */
    fun applyLockPolicies(strictLockActive: Boolean, blockInstalls: Boolean = true): Boolean {
        if (!isDeviceOwnerActive()) return false

        dpm.setUninstallBlocked(adminComponent, context.packageName, true)
        dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_UNINSTALL_APPS)
        dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_SAFE_BOOT)

        if (strictLockActive) {
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_APPS_CONTROL)
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_CONFIG_VPN)
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_DEBUGGING_FEATURES)
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_ADD_USER)
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_MODIFY_ACCOUNTS)
            dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_FACTORY_RESET)
            if (blockInstalls) {
                dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_INSTALL_APPS)
                dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_INSTALL_UNKNOWN_SOURCES)
            } else {
                dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_INSTALL_APPS)
                dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_INSTALL_UNKNOWN_SOURCES)
            }
            if (VpnService.prepare(context) == null) {
                enforceAlwaysOnVpn(true)
            }
        } else {
            dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_APPS_CONTROL)
            dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_CONFIG_VPN)
            dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_DEBUGGING_FEATURES)
            dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_ADD_USER)
            dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_MODIFY_ACCOUNTS)
            dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_FACTORY_RESET)
            dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_INSTALL_APPS)
            dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_INSTALL_UNKNOWN_SOURCES)
            enforceAlwaysOnVpn(false)
        }
        return true
    }

    /**
     * Releases the uninstall block only when strict lock is already inactive (maintenance mode).
     */
    fun releaseUninstallBlockForMaintenance(): Boolean {
        if (!isDeviceOwnerActive()) return false
        dpm.setUninstallBlocked(adminComponent, context.packageName, false)
        dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_UNINSTALL_APPS)
        dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_SAFE_BOOT)
        dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_APPS_CONTROL)
        dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_CONFIG_VPN)
        dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_DEBUGGING_FEATURES)
        dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_ADD_USER)
        dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_MODIFY_ACCOUNTS)
        dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_FACTORY_RESET)
        dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_INSTALL_APPS)
        dpm.clearUserRestriction(adminComponent, UserManager.DISALLOW_INSTALL_UNKNOWN_SOURCES)
        enforceAlwaysOnVpn(false)
        return true
    }

    /**
     * Locks the local VPN as Always-On so the user cannot turn off +18 DNS filtering.
     */
    fun enforceAlwaysOnVpn(enable: Boolean): Boolean {
        if (!isDeviceOwnerActive()) return false
        return runCatching {
            if (enable) {
                dpm.setAlwaysOnVpnPackage(adminComponent, context.packageName, true)
            } else {
                dpm.setAlwaysOnVpnPackage(adminComponent, null, false)
            }
            true
        }.getOrDefault(false)
    }

    /**
     * Builds the intent to prompt the user to enable standard Device Admin.
     */
    fun createActivateAdminIntent(): Intent {
        val lang = ShieldPreferences(context).appLanguage.resolveCode()
        val explanation = when (lang) {
            "ar" -> "مطلوب لمنع إزالة التطبيق بسهولة أثناء تفعيل قفل الشاهد."
            "en" -> "Required to prevent easily uninstalling HTBM while the Witness PIN lock is active."
            else -> "Kilit aktifken uygulamanın kolayca silinmesini önlemek için Cihaz Yöneticisi izni gerekir."
        }
        return Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, explanation)
        }
    }

    companion object {
        const val ADB_DEVICE_OWNER_COMMAND =
            "adb shell dpm set-device-owner com.htbm.shield/.admin.HtbmDeviceAdminReceiver"
    }
}
