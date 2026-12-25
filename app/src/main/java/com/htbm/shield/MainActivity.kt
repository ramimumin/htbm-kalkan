package com.htbm.shield

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.htbm.shield.accessibility.GrayscaleFocusController
import com.htbm.shield.accessibility.HtbmAccessibilityService
import com.htbm.shield.admin.DeviceShieldManager
import com.htbm.shield.admin.LauncherVisibilityManager
import com.htbm.shield.data.AppLanguage
import com.htbm.shield.data.AppStrings
import com.htbm.shield.data.BedtimeSchedule
import com.htbm.shield.data.BrowserPenaltyState
import com.htbm.shield.data.LocalAppStrings
import com.htbm.shield.data.LockMode
import com.htbm.shield.data.LockPolicyEngine
import com.htbm.shield.data.LockState
import com.htbm.shield.data.PenaltyPolicyEngine
import com.htbm.shield.data.ReminderCategory
import com.htbm.shield.data.ShieldPreferences
import com.htbm.shield.data.UrgeTrigger
import com.htbm.shield.data.WellnessTracker
import com.htbm.shield.ui.BedtimeLockCard
import com.htbm.shield.ui.BlockedAppsCard
import com.htbm.shield.ui.BlockedDomainsCard
import com.htbm.shield.ui.CrisisPanicCard
import com.htbm.shield.ui.FeedbackAndTrustDialog
import com.htbm.shield.ui.InformedConsentDialog
import com.htbm.shield.ui.InstalledAppsPickerDialog
import com.htbm.shield.ui.InterventionActivity
import com.htbm.shield.ui.SetupGuideDialog
import com.htbm.shield.ui.WellnessStreakCard
import com.htbm.shield.vpn.HtbmLocalVpnService
import kotlinx.coroutines.delay

/**
 * Main entry point with a calm daylight 3-tab interface (Özet, Kalkanlar, Kilit).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF0284C7),
                    onPrimary = Color.White,
                    background = Color(0xFFF6F8FB),
                    surface = Color.White,
                    surfaceVariant = Color(0xFFF1F5F9),
                    onBackground = Color(0xFF0F172A),
                    onSurface = Color(0xFF0F172A)
                )
            ) {
                HtbmDashboardScreen()
            }
        }
    }
}

private enum class DashboardTab(val badgeGlyph: String) {
    HOME("●"),
    SHIELDS("◈"),
    LOCK("◆");

    fun label(strings: AppStrings): String = when (this) {
        HOME -> strings.tabHome
        SHIELDS -> strings.tabShields
        LOCK -> strings.tabLock
    }
}

private data class ShieldStatusSnapshot(
    val isDeviceOwner: Boolean,
    val isUninstallBlocked: Boolean,
    val isDeviceAdmin: Boolean,
    val isAccessibilityEnabled: Boolean,
    val isVpnRunning: Boolean,
    val isBatteryExempt: Boolean,
    val isNotificationsGranted: Boolean,
    val hasGrayscalePermission: Boolean,
    val isLauncherIconHidden: Boolean,
    val conflictingPrivateDns: String?,
    val blockedCount: Int,
    val reelsBlockedCount: Int,
    val adultBlockedCount: Int
)

private fun detectConflictingPrivateDns(context: android.content.Context): String? {
    return runCatching {
        val resolver = context.contentResolver
        val mode = Settings.Global.getString(resolver, "private_dns_mode") ?: return null
        if (mode != "hostname") return null
        val host = Settings.Global.getString(resolver, "private_dns_specifier")?.trim().orEmpty()
        val safeHosts = setOf(
            "family.cloudflare-dns.com",
            "adult-filter-dns.cleanbrowsing.org",
            "family-filter-dns.cleanbrowsing.org",
            "family.adguard-dns.com"
        )
        if (host.isEmpty() || host.lowercase() in safeHosts) null else host
    }.getOrNull()
}

private val COOLDOWN_PRESETS = listOf(15, 60, 360, 1440, 4320)

@Composable
private fun HtbmDashboardScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val prefs = remember { ShieldPreferences(context) }
    val shieldManager = remember { DeviceShieldManager(context) }
    var appLanguage by remember { mutableStateOf(prefs.appLanguage) }
    val strings = remember(appLanguage) { AppStrings.forCode(appLanguage.resolveCode()) }
    val isRtl = remember(appLanguage) { appLanguage.isRtl() }

    fun l(tr: String, en: String, ar: String): String = when (strings.langCode) {
        "ar" -> ar
        "en" -> en
        else -> tr
    }
    val powerManager = remember { context.getSystemService(PowerManager::class.java) }

    fun readStatus(): ShieldStatusSnapshot {
        return ShieldStatusSnapshot(
            isDeviceOwner = shieldManager.isDeviceOwnerActive(),
            isUninstallBlocked = shieldManager.isUninstallBlocked(),
            isDeviceAdmin = shieldManager.isDeviceAdminActive(),
            isAccessibilityEnabled = HtbmAccessibilityService.isEnabled(context),
            isVpnRunning = HtbmLocalVpnService.isRunning,
            isBatteryExempt = powerManager?.isIgnoringBatteryOptimizations(context.packageName) == true,
            isNotificationsGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            },
            hasGrayscalePermission = GrayscaleFocusController.hasSecureSettingsPermission(context),
            isLauncherIconHidden = LauncherVisibilityManager.isLauncherIconHidden(context),
            conflictingPrivateDns = detectConflictingPrivateDns(context),
            blockedCount = prefs.blockedEventCount,
            reelsBlockedCount = prefs.reelsBlockedCount,
            adultBlockedCount = prefs.adultBlockedCount
        )
    }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf(readStatus()) }
    var lockState by remember { mutableStateOf(prefs.currentLockState()) }
    var blockReels by remember { mutableStateOf(prefs.blockReelsAndShorts) }
    var blockIgReels by remember { mutableStateOf(prefs.blockInstagramReels) }
    var blockIgExplore by remember { mutableStateOf(prefs.blockInstagramExplore) }
    var blockYtShorts by remember { mutableStateOf(prefs.blockYoutubeShorts) }
    var blockTiktok by remember { mutableStateOf(prefs.blockTiktok) }
    var blockBrowserShorts by remember { mutableStateOf(prefs.blockBrowserShorts) }
    var blockStreamingSites by remember { mutableStateOf(prefs.blockStreamingSites) }
    var blockPlayStoreInstalls by remember { mutableStateOf(prefs.blockPlayStoreInstalls) }
    var blockedChannels by remember { mutableStateOf(prefs.getBlockedChannels()) }
    var blockedApps by remember { mutableStateOf(prefs.getBlockedApps()) }
    var blockedDomains by remember { mutableStateOf(prefs.getBlockedDomains()) }
    var showAppPicker by remember { mutableStateOf(false) }
    var blockAdult by remember { mutableStateOf(prefs.blockAdultContent) }
    var enforceSafeSearch by remember { mutableStateOf(prefs.enforceSafeSearch) }
    var blockNsfwSearch by remember { mutableStateOf(prefs.blockNsfwSearch) }
    var blockAltBrowsers by remember { mutableStateOf(prefs.blockAlternateBrowsers) }
    var grayscaleSocial by remember { mutableStateOf(prefs.grayscaleSocialEnabled) }
    var settingsGuard by remember { mutableStateOf(prefs.settingsGuardEnabled) }
    var streakStartMillis by remember { mutableLongStateOf(prefs.streakStartMillis) }
    var panicEndsAtMillis by remember { mutableLongStateOf(prefs.panicEndsAtMillis) }
    var bedtimeSchedule by remember { mutableStateOf(prefs.currentBedtimeSchedule()) }
    var triggerCounts by remember { mutableStateOf(prefs.allTriggerCounts()) }
    var penaltyState by remember { mutableStateOf(prefs.currentPenaltyState()) }
    var motivationInput by remember { mutableStateOf(prefs.motivationStatement) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var showPinDialog by remember { mutableStateOf(false) }
    var termsAccepted by remember { mutableStateOf(prefs.termsConsentAccepted) }
    var showSetupGuide by remember { mutableStateOf(prefs.termsConsentAccepted && !prefs.onboardingCompleted) }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    fun refreshAll() {
        status = readStatus()
        lockState = prefs.currentLockState()
        streakStartMillis = prefs.streakStartMillis
        panicEndsAtMillis = prefs.panicEndsAtMillis
        bedtimeSchedule = prefs.currentBedtimeSchedule()
        triggerCounts = prefs.allTriggerCounts()
        penaltyState = prefs.currentPenaltyState()
        blockedChannels = prefs.getBlockedChannels()
        blockedApps = prefs.getBlockedApps()
        blockedDomains = prefs.getBlockedDomains()
        nowMillis = System.currentTimeMillis()
    }

    LaunchedEffect(
        lockState.strictLockActive,
        lockState.unlockRequestedAtMillis,
        panicEndsAtMillis,
        penaltyState.browserLockUntilMillis
    ) {
        while (lockState.strictLockActive ||
            WellnessTracker.isPanicActive(panicEndsAtMillis, nowMillis) ||
            penaltyState.browserLockUntilMillis > nowMillis
        ) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshAll()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (VpnService.prepare(context) == null) {
            HtbmLocalVpnService.start(context)
            shieldManager.applyLockPolicies(prefs.strictLockActive)
            refreshAll()
        }
    }

    val adminLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        refreshAll()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        refreshAll()
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !status.isNotificationsGranted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    CompositionLocalProvider(
        LocalAppStrings provides strings,
        LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
    if (!termsAccepted) {
        InformedConsentDialog(
            selectedLanguage = appLanguage,
            onSelectLanguage = { lang ->
                val oldDefault = prefs.motivationStatement
                prefs.appLanguage = lang
                appLanguage = lang
                if (!prefs.hasCustomMotivationStatement() || motivationInput == oldDefault) {
                    motivationInput = prefs.motivationStatement
                }
            },
            onAccept = {
                prefs.termsConsentAccepted = true
                termsAccepted = true
                if (!prefs.onboardingCompleted) {
                    showSetupGuide = true
                }
            },
            onDecline = {
                (context as? android.app.Activity)?.finishAffinity()
            }
        )
    }

    if (showSetupGuide) {
        SetupGuideDialog(
            isAccessibilityEnabled = status.isAccessibilityEnabled,
            isVpnRunning = status.isVpnRunning,
            isNotificationsGranted = status.isNotificationsGranted,
            isBatteryExempt = status.isBatteryExempt,
            isDeviceAdmin = status.isDeviceAdmin || status.isDeviceOwner,
            onRequestNotifications = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            onOpenAppInfo = {
                val intent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:${context.packageName}")
                )
                context.startActivity(intent)
            },
            onOpenAccessibility = {
                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            },
            onStartVpn = {
                val prepareIntent = VpnService.prepare(context)
                if (prepareIntent != null) {
                    vpnPermissionLauncher.launch(prepareIntent)
                } else {
                    HtbmLocalVpnService.start(context)
                    shieldManager.applyLockPolicies(lockState.strictLockActive)
                    refreshAll()
                }
            },
            onRequestBattery = {
                val intent = Intent(
                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:${context.packageName}")
                )
                context.startActivity(intent)
            },
            onActivateAdmin = {
                adminLauncher.launch(shieldManager.createActivateAdminIntent())
            },
            onGoToLockTab = {
                selectedTabIndex = DashboardTab.LOCK.ordinal
            },
            onDismiss = {
                prefs.onboardingCompleted = true
                showSetupGuide = false
            }
        )
    }

    if (showAppPicker) {
        val bannedPkgSet = blockedApps.mapNotNull { it.packageName?.lowercase() }.toSet()
        InstalledAppsPickerDialog(
            alreadyBannedPackages = bannedPkgSet,
            onPickApp = { label, pkg ->
                if (prefs.addBlockedApp(label, pkg)) {
                    blockedApps = prefs.getBlockedApps()
                    feedbackMessage = l(
                        "'$label' yasaklı uygulamalar/oyunlar listesine eklendi.",
                        "'$label' added to banned apps/games.",
                        "تمت إضافة '$label' إلى قائمة التطبيقات/الألعاب المحظورة."
                    )
                }
            },
            onDismiss = { showAppPicker = false }
        )
    }

    if (showFeedbackDialog) {
        val activeLayers = listOf(
            status.isDeviceOwner || status.isDeviceAdmin,
            status.isAccessibilityEnabled,
            status.isVpnRunning
        ).count { it }
        FeedbackAndTrustDialog(
            activeLayersCount = activeLayers,
            isVpnRunning = status.isVpnRunning,
            isAccessibilityEnabled = status.isAccessibilityEnabled,
            onDismiss = { showFeedbackDialog = false }
        )
    }

    if (showPinDialog) {
        WitnessPinDialog(
            initialWitnessName = lockState.witnessName,
            onDismiss = { showPinDialog = false },
            onSave = { witness, pin ->
                prefs.witnessName = witness
                if (prefs.setWitnessPin(pin)) {
                    feedbackMessage = l(
                        "Şahit PIN güvenle kaydedildi.",
                        "Witness PIN saved securely.",
                        "تم حفظ رمز الشاهد بأمان."
                    )
                    showPinDialog = false
                    refreshAll()
                } else {
                    feedbackMessage = l(
                        "PIN en az 4 karakter olmalıdır.",
                        "PIN must be at least 4 characters.",
                        "يجب أن يكون الرمز 4 أرقام أو أكثر."
                    )
                }
            }
        )
    }

    val activeTab = DashboardTab.entries[selectedTabIndex]

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                DashboardTab.entries.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        icon = { Text(tab.badgeGlyph, style = MaterialTheme.typography.titleMedium) },
                        label = { Text(tab.label(strings)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HeaderSection(
                status = status,
                lockState = lockState,
                selectedLanguage = appLanguage,
                onSelectLanguage = { lang ->
                    val oldDefault = prefs.motivationStatement
                    prefs.appLanguage = lang
                    appLanguage = lang
                    if (!prefs.hasCustomMotivationStatement() || motivationInput == oldDefault) {
                        motivationInput = prefs.motivationStatement
                    }
                    if (HtbmLocalVpnService.isRunning) {
                        HtbmLocalVpnService.start(context)
                    }
                },
                onOpenSetup = { selectedTabIndex = DashboardTab.LOCK.ordinal }
            )

            if (feedbackMessage != null) {
                Surface(
                    color = Color(0xFFE0F2FE),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = feedbackMessage.orEmpty(),
                        color = Color(0xFF0369A1),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            when (activeTab) {
                DashboardTab.HOME -> {
                    if (PenaltyPolicyEngine.isBrowserLocked(penaltyState, nowMillis)) {
                        BrowserPenaltyBannerCard(
                            penaltyState = penaltyState,
                            nowMillis = nowMillis,
                            onOpenChallenge = {
                                context.startActivity(
                                    InterventionActivity.createIntent(
                                        context = context,
                                        category = ReminderCategory.ADULT_AND_GAZE,
                                        reasonLabel = if (penaltyState.mandatoryMotivationRequired) {
                                            l(
                                                "Zorunlu 5× Motivasyon Görevi",
                                                "Mandatory 5× Motivation Task",
                                                "مهمة كتابة التحفيز الإلزامية (5×)"
                                            )
                                        } else {
                                            l(
                                                "Tarayıcı 1 Saatlik Kilit",
                                                "1-Hour Browser Lock",
                                                "قفل المتصفح لمدة ساعة"
                                            )
                                        }
                                    )
                                )
                            }
                        )
                    }

                    WellnessStreakCard(
                        streakStartMillis = streakStartMillis,
                        nowMillis = nowMillis,
                        reelsBlockedCount = status.reelsBlockedCount,
                        adultBlockedCount = status.adultBlockedCount,
                        triggerCounts = triggerCounts,
                        onLogTrigger = { trigger: UrgeTrigger, resetStreak: Boolean ->
                            prefs.recordUrgeTrigger(trigger, resetStreak)
                            refreshAll()
                            val trigLabel = strings.triggerLabel(trigger)
                            feedbackMessage = if (resetStreak) {
                                l(
                                    "Not alındı ($trigLabel) ve seri bugünden yeniden başladı. Devam ediyoruz.",
                                    "Logged ($trigLabel) and clean streak restarted from today.",
                                    "تم تسجيل الملاحظة ($trigLabel) وإعادة بدء السلسلة من اليوم."
                                )
                            } else {
                                l(
                                    "Farkındalık notu eklendi ($trigLabel). Güçlü duruşun kaydedildi.",
                                    "Awareness note logged ($trigLabel). Stay strong.",
                                    "تم تسجيل ملاحظة الوعي ($trigLabel). ثباتك مسجل."
                                )
                            }
                        }
                    )

                    CrisisPanicCard(
                        panicEndsAtMillis = panicEndsAtMillis,
                        nowMillis = nowMillis,
                        onStartPanic = { minutes ->
                            prefs.startPanicSession(minutes)
                            refreshAll()
                            feedbackMessage = l(
                                "Sakinleşme molası $minutes dakika için başlatıldı.",
                                "Calm break started for $minutes minutes.",
                                "بدأت استراحة الهدوء لمدة $minutes دقيقة."
                            )
                        }
                    )

                    QuickOverviewCard(
                        status = status,
                        onGoToShields = { selectedTabIndex = DashboardTab.SHIELDS.ordinal },
                        onOpenGuide = { showSetupGuide = true },
                        onOpenFeedback = { showFeedbackDialog = true },
                        onOpenAdultReminders = {
                            context.startActivity(
                                InterventionActivity.createIntent(
                                    context = context,
                                    category = ReminderCategory.ADULT_AND_GAZE,
                                    reasonLabel = strings.btnAdultReminders
                                )
                            )
                        },
                        onOpenTimeReminders = {
                            context.startActivity(
                                InterventionActivity.createIntent(
                                    context = context,
                                    category = ReminderCategory.SHORT_FORM_TIME,
                                    reasonLabel = strings.btnTimeReminders
                                )
                            )
                        }
                    )
                }

                DashboardTab.SHIELDS -> {
                    ShieldsSection(
                        lockActive = lockState.strictLockActive,
                        blockReels = blockReels,
                        blockIgReels = blockIgReels,
                        blockIgExplore = blockIgExplore,
                        blockYtShorts = blockYtShorts,
                        blockTiktok = blockTiktok,
                        blockBrowserShorts = blockBrowserShorts,
                        blockStreamingSites = blockStreamingSites,
                        blockPlayStoreInstalls = blockPlayStoreInstalls,
                        blockAdult = blockAdult,
                        enforceSafeSearch = enforceSafeSearch,
                        blockNsfwSearch = blockNsfwSearch,
                        blockAltBrowsers = blockAltBrowsers,
                        grayscaleSocial = grayscaleSocial,
                        hasGrayscalePermission = status.hasGrayscalePermission,
                        settingsGuard = settingsGuard,
                        onToggleReels = { blockReels = it; prefs.blockReelsAndShorts = it },
                        onToggleIgReels = { blockIgReels = !blockIgReels; prefs.blockInstagramReels = blockIgReels },
                        onToggleIgExplore = { blockIgExplore = !blockIgExplore; prefs.blockInstagramExplore = blockIgExplore },
                        onToggleYtShorts = { blockYtShorts = !blockYtShorts; prefs.blockYoutubeShorts = blockYtShorts },
                        onToggleTiktok = { blockTiktok = !blockTiktok; prefs.blockTiktok = blockTiktok },
                        onToggleBrowserShorts = { blockBrowserShorts = !blockBrowserShorts; prefs.blockBrowserShorts = blockBrowserShorts },
                        onToggleStreamingSites = { blockStreamingSites = it; prefs.blockStreamingSites = it },
                        onTogglePlayStoreInstalls = { blockPlayStoreInstalls = it; prefs.blockPlayStoreInstalls = it },
                        onToggleAdult = { blockAdult = it; prefs.blockAdultContent = it },
                        onToggleSafeSearch = { enforceSafeSearch = !enforceSafeSearch; prefs.enforceSafeSearch = enforceSafeSearch },
                        onToggleNsfwSearch = { blockNsfwSearch = !blockNsfwSearch; prefs.blockNsfwSearch = blockNsfwSearch },
                        onToggleAltBrowsers = { blockAltBrowsers = !blockAltBrowsers; prefs.blockAlternateBrowsers = blockAltBrowsers },
                        onToggleGrayscaleSocial = { enabled ->
                            if (enabled && !status.hasGrayscalePermission) {
                                feedbackMessage = l(
                                    "Gri ekran için ADB izni gerekir: ${GrayscaleFocusController.ADB_GRANT_COMMAND}",
                                    "Grayscale requires one-time ADB permission: ${GrayscaleFocusController.ADB_GRANT_COMMAND}",
                                    "وضع التدرج الرمادي يتطلب إذن ADB لمرة واحدة: ${GrayscaleFocusController.ADB_GRANT_COMMAND}"
                                )
                            } else {
                                grayscaleSocial = enabled
                                prefs.grayscaleSocialEnabled = enabled
                            }
                        },
                        onToggleSettingsGuard = { settingsGuard = it; prefs.settingsGuardEnabled = it }
                    )

                    BlockedChannelsCard(
                        channels = blockedChannels,
                        lockActive = lockState.strictLockActive,
                        onAddChannel = { input ->
                            val added = prefs.addBlockedChannel(input)
                            if (added) {
                                blockedChannels = prefs.getBlockedChannels()
                                feedbackMessage = l(
                                    "'${input.trim()}' yasaklı kanallar listesine eklendi.",
                                    "'${input.trim()}' added to banned channels.",
                                    "تمت إضافة '${input.trim()}' إلى القنوات المحظورة."
                                )
                            } else {
                                feedbackMessage = l(
                                    "En az 3 harfli yeni bir kanal adı veya @kullanıcı_adı girin.",
                                    "Enter a new channel name or @handle (at least 3 chars).",
                                    "أدخل اسم قناة جديداً أو @معرف من 3 أحرف على الأقل."
                                )
                            }
                        },
                        onRemoveChannel = { channel ->
                            if (prefs.removeBlockedChannel(channel)) {
                                blockedChannels = prefs.getBlockedChannels()
                                feedbackMessage = l(
                                    "'$channel' yasaklı listeden kaldırıldı.",
                                    "'$channel' removed from banned list.",
                                    "تمت إزالة '$channel' من قائمة الحظر."
                                )
                            } else {
                                feedbackMessage = strings.lockDeleteBlockedNote
                            }
                        }
                    )

                    BlockedAppsCard(
                        apps = blockedApps,
                        lockActive = lockState.strictLockActive,
                        onOpenPicker = { showAppPicker = true },
                        onAddAppName = { name ->
                            if (prefs.addBlockedApp(name, null)) {
                                blockedApps = prefs.getBlockedApps()
                                feedbackMessage = l(
                                    "'${name.trim()}' yasaklı oyun/uygulamalara eklendi.",
                                    "'${name.trim()}' added to banned games/apps.",
                                    "تمت إضافة '${name.trim()}' إلى الألعاب والتطبيقات المحظورة."
                                )
                            } else {
                                feedbackMessage = l(
                                    "En az 3 harfli yeni bir oyun veya uygulama adı girin.",
                                    "Enter a new game or app name (at least 3 chars).",
                                    "أدخل اسم لعبة أو تطبيق جديداً من 3 أحرف على الأقل."
                                )
                            }
                        },
                        onRemoveApp = { ruleId ->
                            if (prefs.removeBlockedApp(ruleId)) {
                                blockedApps = prefs.getBlockedApps()
                                feedbackMessage = l(
                                    "Uygulama yasaklı listeden kaldırıldı.",
                                    "App removed from banned list.",
                                    "تمت إزالة التطبيق من قائمة الحظر."
                                )
                            } else {
                                feedbackMessage = strings.lockDeleteBlockedNote
                            }
                        }
                    )

                    BlockedDomainsCard(
                        domains = blockedDomains,
                        lockActive = lockState.strictLockActive,
                        onAddDomain = { raw ->
                            if (prefs.addBlockedDomain(raw)) {
                                blockedDomains = prefs.getBlockedDomains()
                                feedbackMessage = l(
                                    "Site yasaklı listeye eklendi.",
                                    "Website added to banned list.",
                                    "تمت إضافة الموقع إلى قائمة الحظر."
                                )
                            } else {
                                feedbackMessage = l(
                                    "Geçerli bir alan adı girin (ör. ornek.com).",
                                    "Enter a valid domain (e.g. example.com).",
                                    "أدخل نطاق موقع صحيحاً (مثل example.com)."
                                )
                            }
                        },
                        onRemoveDomain = { domain ->
                            if (prefs.removeBlockedDomain(domain)) {
                                blockedDomains = prefs.getBlockedDomains()
                                feedbackMessage = l(
                                    "'$domain' yasaklı sitelerden kaldırıldı.",
                                    "'$domain' removed from banned sites.",
                                    "تمت إزالة '$domain' من المواقع المحظورة."
                                )
                            } else {
                                feedbackMessage = strings.lockDeleteBlockedNote
                            }
                        }
                    )

                    BedtimeLockCard(
                        schedule = bedtimeSchedule,
                        strictLockActive = lockState.strictLockActive,
                        onToggleEnabled = { enabled ->
                            prefs.bedtimeLockEnabled = enabled
                            bedtimeSchedule = prefs.currentBedtimeSchedule()
                        },
                        onSelectWindow = { startMin, endMin ->
                            prefs.bedtimeStartMinute = startMin
                            prefs.bedtimeEndMinute = endMin
                            bedtimeSchedule = BedtimeSchedule(
                                enabled = prefs.bedtimeLockEnabled,
                                startMinuteOfDay = startMin,
                                endMinuteOfDay = endMin
                            )
                        }
                    )
                }

                DashboardTab.LOCK -> {
                    PermissionsSetupCard(
                        status = status,
                        onOpenAccessibility = {
                            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        },
                        onStartVpn = {
                            val prepareIntent = VpnService.prepare(context)
                            if (prepareIntent != null) {
                                vpnPermissionLauncher.launch(prepareIntent)
                            } else {
                                HtbmLocalVpnService.start(context)
                                shieldManager.applyLockPolicies(lockState.strictLockActive)
                                refreshAll()
                            }
                        },
                        onRequestBattery = {
                            val intent = Intent(
                                Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                Uri.parse("package:${context.packageName}")
                            )
                            context.startActivity(intent)
                        },
                        onRequestNotifications = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        onOpenNetworkSettings = {
                            context.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS))
                        },
                        onOpenGuide = { showSetupGuide = true },
                        onOpenFeedback = { showFeedbackDialog = true }
                    )

                    MotivationStatementCard(
                        motivationText = motivationInput,
                        lockActive = lockState.strictLockActive,
                        onTextChange = { motivationInput = it },
                        onSave = {
                            if (motivationInput.trim().length < PenaltyPolicyEngine.MIN_MOTIVATION_LENGTH) {
                                feedbackMessage = l(
                                    "Motivasyon sözün en az ${PenaltyPolicyEngine.MIN_MOTIVATION_LENGTH} karakter olmalı.",
                                    "Motivation oath must be at least ${PenaltyPolicyEngine.MIN_MOTIVATION_LENGTH} characters.",
                                    "يجب أن تكون عبارة التحفيز ${PenaltyPolicyEngine.MIN_MOTIVATION_LENGTH} أحرف على الأقل."
                                )
                            } else {
                                prefs.motivationStatement = motivationInput
                                feedbackMessage = l(
                                    "Kişisel motivasyon sözün kaydedildi.",
                                    "Personal motivation oath saved.",
                                    "تم حفظ عبارة التحفيز الخاصة بك."
                                )
                            }
                        }
                    )

                    StrictLockCard(
                        lockState = lockState,
                        nowMillis = nowMillis,
                        isDeviceOwner = status.isDeviceOwner,
                        isUninstallBlocked = status.isUninstallBlocked,
                        onSelectLockMode = { mode ->
                            prefs.lockMode = mode
                            refreshAll()
                        },
                        onSelectCooldown = { minutes ->
                            prefs.cooldownMinutes = minutes
                            refreshAll()
                        },
                        onOpenWitnessPin = { showPinDialog = true },
                        onActivateStrictLock = {
                            val needsPin = lockState.lockMode != LockMode.COOLDOWN
                            if (!prefs.termsConsentAccepted) {
                                termsAccepted = false
                            } else if (motivationInput.trim().length < PenaltyPolicyEngine.MIN_MOTIVATION_LENGTH) {
                                feedbackMessage = l(
                                    "Kilidi açmadan önce en az ${PenaltyPolicyEngine.MIN_MOTIVATION_LENGTH} karakterlik motivasyon sözünü kaydetmelisin.",
                                    "Save your motivation oath (${PenaltyPolicyEngine.MIN_MOTIVATION_LENGTH}+ chars) before activating strict lock.",
                                    "احفظ عبارة التحفيز (${PenaltyPolicyEngine.MIN_MOTIVATION_LENGTH}+ أحرف) قبل تفعيل القفل الصارم."
                                )
                            } else if (needsPin && !lockState.hasWitnessPin) {
                                feedbackMessage = l(
                                    "Önce en az 4 haneli Şahit PIN belirlemelisin.",
                                    "Set a 4+ digit Witness PIN first.",
                                    "عيّن رمز الشاهد من 4 أرقام أو أكثر أولاً."
                                )
                                showPinDialog = true
                            } else {
                                prefs.motivationStatement = motivationInput
                                prefs.activateStrictLock()
                                shieldManager.applyLockPolicies(true, prefs.blockPlayStoreInstalls)
                                refreshAll()
                                feedbackMessage = l(
                                    "Öz-kontrol kilidi aktif. Artık kalkan senin yerine nöbette.",
                                    "Strict self-control lock is active. Shield is on guard.",
                                    "تم تفعيل قفل ضبط النفس الصارم. الدرع يحرسك الآن."
                                )
                            }
                        },
                        onRequestUnlock = {
                            prefs.requestUnlock()
                            nowMillis = System.currentTimeMillis()
                            refreshAll()
                            feedbackMessage = l(
                                "Soğuma süresi başlatıldı.",
                                "Unlock cooldown timer started.",
                                "بدأ عداد فترة التبريد لفتح القفل."
                            )
                        },
                        onCancelUnlock = {
                            prefs.cancelUnlockRequest()
                            refreshAll()
                            feedbackMessage = l(
                                "İstek iptal edildi, korumaya devam.",
                                "Unlock request cancelled. Protection continues.",
                                "تم إلغاء طلب الفتح وتستمر الحماية."
                            )
                        },
                        onTryUnlock = { pinInput ->
                            val unlocked = prefs.tryUnlock(pinInput, System.currentTimeMillis())
                            if (unlocked) {
                                shieldManager.applyLockPolicies(false, false)
                                refreshAll()
                                feedbackMessage = l(
                                    "Öz-kontrol kilidi açıldı.",
                                    "Strict lock unlocked.",
                                    "تم فتح قفل ضبط النفس."
                                )
                            } else {
                                feedbackMessage = l(
                                    "Süre henüz dolmadı veya Şahit PIN hatalı.",
                                    "Cooldown has not finished yet or Witness PIN is wrong.",
                                    "لم تنتهِ فترة الانتظار بعد أو رمز الشاهد غير صحيح."
                                )
                            }
                        },
                        onReleaseMaintenance = {
                            val released = shieldManager.releaseUninstallBlockForMaintenance()
                            refreshAll()
                            feedbackMessage = if (released) {
                                l(
                                    "Bakım modu: geçici silme kilidi kaldırıldı.",
                                    "Maintenance mode: temporary uninstall lock lifted.",
                                    "وضع الصيانة: تم رفع قفل منع الحذف مؤقتاً."
                                )
                            } else {
                                l(
                                    "Silme kilidi kaldırılamadı.",
                                    "Could not release uninstall lock.",
                                    "تعذر رفع قفل منع الحذف."
                                )
                            }
                        }
                    )

                    DeviceOwnerSetupCard(
                        status = status,
                        lockActive = lockState.strictLockActive,
                        onToggleLauncherHide = { hide ->
                            LauncherVisibilityManager.setLauncherIconHidden(context, hide)
                            refreshAll()
                            feedbackMessage = if (hide) {
                                l(
                                    "Ana ekran ikonu gizlendi. Uygulamayı VPN bildirimine dokunarak veya Hızlı Ayarlar kutucuğundan açabilirsin.",
                                    "Launcher icon hidden. Reopen HTBM from the VPN notification or Quick Settings tile.",
                                    "تم إخفاء أيقونة الشاشة الرئيسية. أعد فتح التطبيق من إشعار VPN أو مربع الإعدادات السريعة."
                                )
                            } else {
                                l(
                                    "Ana ekran ikonu tekrar görünür yapıldı.",
                                    "Launcher icon is visible again.",
                                    "أصبحت أيقونة الشاشة الرئيسية مرئية مرة أخرى."
                                )
                            }
                        },
                        onSyncPolicies = {
                            val applied = shieldManager.applyLockPolicies(
                                lockState.strictLockActive,
                                prefs.blockPlayStoreInstalls
                            )
                            refreshAll()
                            feedbackMessage = if (applied) {
                                l(
                                    "Silinemezlik politikaları senkronize edildi.",
                                    "Anti-uninstall policies synchronized.",
                                    "تمت مزامنة سياسات منع الحذف."
                                )
                            } else {
                                l(
                                    "Politikalar uygulanamadı.",
                                    "Could not apply policies.",
                                    "تعذر تطبيق السياسات."
                                )
                            }
                        },
                        onActivateAdmin = {
                            adminLauncher.launch(shieldManager.createActivateAdminIntent())
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
    }
}

@Composable
private fun HeaderSection(
    status: ShieldStatusSnapshot,
    lockState: LockState,
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenSetup: () -> Unit
) {
    val strings = LocalAppStrings.current
    val activeLayers = listOf(
        status.isDeviceOwner || status.isDeviceAdmin,
        status.isAccessibilityEnabled,
        status.isVpnRunning
    ).count { it }

    val (pillBg, pillText, pillLabel) = when {
        activeLayers == 3 && lockState.strictLockActive ->
            Triple(Color(0xFFDCFCE7), Color(0xFF166534), strings.fullProtectionPill)
        activeLayers >= 2 ->
            Triple(Color(0xFFE0F2FE), Color(0xFF0369A1), strings.layersOpenFmt.format(activeLayers))
        else ->
            Triple(Color(0xFFFEF3C7), Color(0xFF92400E), strings.setupPendingPill)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "HTBM",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = strings.appSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B)
                )
            }

            Surface(
                onClick = onOpenSetup,
                color = pillBg,
                shape = CircleShape
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(pillText)
                    )
                    Text(
                        text = pillLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = pillText
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppLanguage.entries.forEach { lang ->
                FilterChip(
                    selected = selectedLanguage == lang,
                    onClick = { onSelectLanguage(lang) },
                    label = { Text(lang.pillLabelFor(strings.langCode), style = MaterialTheme.typography.labelMedium) }
                )
            }
        }
    }
}

@Composable
private fun QuickOverviewCard(
    status: ShieldStatusSnapshot,
    onGoToShields: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenFeedback: () -> Unit,
    onOpenAdultReminders: () -> Unit,
    onOpenTimeReminders: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.todaySummaryTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    TextButton(onClick = onOpenGuide) {
                        Text(strings.btnGuide)
                    }
                    TextButton(onClick = onOpenFeedback) {
                        Text(strings.btnFeedback)
                    }
                    TextButton(onClick = onGoToShields) {
                        Text(strings.btnConfigure)
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChip(
                    value = "${status.reelsBlockedCount}",
                    label = strings.statReelsShorts,
                    modifier = Modifier.weight(1f)
                )
                StatChip(
                    value = "${status.adultBlockedCount}",
                    label = strings.statAdultShield,
                    modifier = Modifier.weight(1f)
                )
                StatChip(
                    value = if (status.isUninstallBlocked) strings.stateLocked else strings.stateOpen,
                    label = strings.statUninstallLock,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenAdultReminders,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(strings.btnAdultReminders)
                }
                OutlinedButton(
                    onClick = onOpenTimeReminders,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(strings.btnTimeReminders)
                }
            }
        }
    }
}

@Composable
private fun StatChip(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF64748B)
            )
        }
    }
}

@Composable
private fun ShieldsSection(
    lockActive: Boolean,
    blockReels: Boolean,
    blockIgReels: Boolean,
    blockIgExplore: Boolean,
    blockYtShorts: Boolean,
    blockTiktok: Boolean,
    blockBrowserShorts: Boolean,
    blockStreamingSites: Boolean,
    blockPlayStoreInstalls: Boolean,
    blockAdult: Boolean,
    enforceSafeSearch: Boolean,
    blockNsfwSearch: Boolean,
    blockAltBrowsers: Boolean,
    grayscaleSocial: Boolean,
    hasGrayscalePermission: Boolean,
    settingsGuard: Boolean,
    onToggleReels: (Boolean) -> Unit,
    onToggleIgReels: () -> Unit,
    onToggleIgExplore: () -> Unit,
    onToggleYtShorts: () -> Unit,
    onToggleTiktok: () -> Unit,
    onToggleBrowserShorts: () -> Unit,
    onToggleStreamingSites: (Boolean) -> Unit,
    onTogglePlayStoreInstalls: (Boolean) -> Unit,
    onToggleAdult: (Boolean) -> Unit,
    onToggleSafeSearch: () -> Unit,
    onToggleNsfwSearch: () -> Unit,
    onToggleAltBrowsers: () -> Unit,
    onToggleGrayscaleSocial: (Boolean) -> Unit,
    onToggleSettingsGuard: (Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (lockActive) strings.shieldsLockedTitle else strings.shieldsTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            ModuleToggleRow(
                title = strings.reelsToggleTitle,
                subtitle = strings.reelsToggleDesc,
                checked = blockReels,
                enabled = !lockActive,
                onCheckedChange = onToggleReels
            )

            if (blockReels) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(selected = blockIgReels, enabled = !lockActive, onClick = onToggleIgReels, label = { Text(strings.chipIgReels) })
                    FilterChip(selected = blockIgExplore, enabled = !lockActive, onClick = onToggleIgExplore, label = { Text(strings.chipIgExplore) })
                    FilterChip(selected = blockYtShorts, enabled = !lockActive, onClick = onToggleYtShorts, label = { Text(strings.chipYtShorts) })
                    FilterChip(selected = blockTiktok, enabled = !lockActive, onClick = onToggleTiktok, label = { Text(strings.chipTiktok) })
                    FilterChip(selected = blockBrowserShorts, enabled = !lockActive, onClick = onToggleBrowserShorts, label = { Text(strings.chipBrowser) })
                }
            }

            ModuleToggleRow(
                title = strings.streamingToggleTitle,
                subtitle = strings.streamingToggleDesc,
                checked = blockStreamingSites,
                enabled = !lockActive,
                onCheckedChange = onToggleStreamingSites
            )

            ModuleToggleRow(
                title = strings.playStoreToggleTitle,
                subtitle = strings.playStoreToggleDesc,
                checked = blockPlayStoreInstalls,
                enabled = !lockActive,
                onCheckedChange = onTogglePlayStoreInstalls
            )

            ModuleToggleRow(
                title = strings.adultToggleTitle,
                subtitle = strings.adultToggleDesc,
                checked = blockAdult,
                enabled = !lockActive,
                onCheckedChange = onToggleAdult
            )

            if (blockAdult) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(selected = enforceSafeSearch, enabled = !lockActive, onClick = onToggleSafeSearch, label = { Text(strings.chipForceSafeSearch) })
                    FilterChip(selected = blockNsfwSearch, enabled = !lockActive, onClick = onToggleNsfwSearch, label = { Text(strings.chipNsfwSearch) })
                    FilterChip(selected = blockAltBrowsers, enabled = !lockActive, onClick = onToggleAltBrowsers, label = { Text(strings.chipAltBrowsers) })
                }
            }

            ModuleToggleRow(
                title = strings.grayscaleTitle,
                subtitle = if (hasGrayscalePermission) {
                    strings.grayscaleReadyDesc
                } else {
                    strings.grayscaleNeedsAdbDesc
                },
                checked = grayscaleSocial,
                enabled = !lockActive,
                onCheckedChange = onToggleGrayscaleSocial
            )

            ModuleToggleRow(
                title = strings.settingsGuardTitle,
                subtitle = strings.settingsGuardDesc,
                checked = settingsGuard,
                enabled = !lockActive,
                onCheckedChange = onToggleSettingsGuard
            )
        }
    }
}

@Composable
private fun BlockedChannelsCard(
    channels: List<String>,
    lockActive: Boolean,
    onAddChannel: (String) -> Unit,
    onRemoveChannel: (String) -> Unit
) {
    var channelInput by remember { mutableStateOf("") }
    val strings = LocalAppStrings.current

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = strings.bannedChannelsTitleFmt.format(channels.size),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = strings.bannedChannelsDesc,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = channelInput,
                    onValueChange = { channelInput = it },
                    label = { Text(strings.bannedChannelsHint) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        onAddChannel(channelInput)
                        channelInput = ""
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.btnBan)
                }
            }

            if (channels.isEmpty()) {
                Text(
                    text = strings.bannedChannelsEmpty,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8)
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    channels.forEach { channel ->
                        FilterChip(
                            selected = true,
                            onClick = {
                                if (!lockActive) {
                                    onRemoveChannel(channel)
                                }
                            },
                            label = {
                                Text(if (lockActive) channel else "$channel  ×")
                            }
                        )
                    }
                }
                if (lockActive) {
                    Text(
                        text = strings.lockDeleteBlockedNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD97706)
                    )
                }
            }
        }
    }
}

@Composable
private fun BrowserPenaltyBannerCard(
    penaltyState: BrowserPenaltyState,
    nowMillis: Long,
    onOpenChallenge: () -> Unit
) {
    val strings = LocalAppStrings.current
    val remaining = strings.formatDuration(
        PenaltyPolicyEngine.remainingBrowserLockMillis(penaltyState, nowMillis)
    )
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (penaltyState.mandatoryMotivationRequired) {
                    strings.penaltyMandatoryTitleFmt.format(penaltyState.motivationCompletions)
                } else {
                    strings.penaltyTimedTitleFmt.format(remaining)
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF991B1B)
            )
            Text(
                text = if (penaltyState.mandatoryMotivationRequired) {
                    strings.penaltyMandatoryDesc
                } else {
                    strings.penaltyTimedDesc
                },
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF7F1D1D)
            )
            Button(
                onClick = onOpenChallenge,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
            ) {
                Text(if (penaltyState.mandatoryMotivationRequired) strings.btnOpen5xChallenge else strings.btnOpenReminder)
            }
        }
    }
}

@Composable
private fun MotivationStatementCard(
    motivationText: String,
    lockActive: Boolean,
    onTextChange: (String) -> Unit,
    onSave: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (lockActive) strings.motivationTitleLocked else strings.motivationTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = strings.motivationDesc,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B)
            )
            OutlinedTextField(
                value = motivationText,
                onValueChange = onTextChange,
                enabled = !lockActive,
                label = { Text(strings.motivationLabel) },
                modifier = Modifier.fillMaxWidth()
            )
            if (!lockActive) {
                OutlinedButton(
                    onClick = onSave,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.btnSaveMotivation)
                }
            }
        }
    }
}

@Composable
private fun PermissionsSetupCard(
    status: ShieldStatusSnapshot,
    onOpenAccessibility: () -> Unit,
    onStartVpn: () -> Unit,
    onRequestBattery: () -> Unit,
    onRequestNotifications: () -> Unit,
    onOpenNetworkSettings: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenFeedback: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.permissionsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onOpenFeedback) {
                        Text(strings.btnSecurityFeedback)
                    }
                    TextButton(onClick = onOpenGuide) {
                        Text(strings.btnGuide)
                    }
                }
            }

            PermissionActionRow(
                title = strings.permAccessibility,
                enabled = status.isAccessibilityEnabled,
                buttonLabel = strings.btnOpenSettings,
                onClick = onOpenAccessibility
            )
            PermissionActionRow(
                title = strings.permVpn,
                enabled = status.isVpnRunning,
                buttonLabel = strings.btnStart,
                onClick = onStartVpn
            )
            PermissionActionRow(
                title = strings.permNotifications,
                enabled = status.isNotificationsGranted,
                buttonLabel = strings.btnGrant,
                onClick = onRequestNotifications
            )
            PermissionActionRow(
                title = strings.permBattery,
                enabled = status.isBatteryExempt,
                buttonLabel = strings.btnGrant,
                onClick = onRequestBattery
            )

            if (status.conflictingPrivateDns != null) {
                Surface(
                    color = Color(0xFFFEF3C7),
                    border = BorderStroke(1.dp, Color(0xFFFCD34D)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = strings.privateDnsWarningFmt.format(status.conflictingPrivateDns),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF92400E)
                        )
                        Text(
                            text = strings.privateDnsAdvice,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF78350F)
                        )
                        OutlinedButton(
                            onClick = onOpenNetworkSettings,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(strings.btnOpenNetworkSettings, color = Color(0xFF92400E))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceOwnerSetupCard(
    status: ShieldStatusSnapshot,
    lockActive: Boolean,
    onToggleLauncherHide: (Boolean) -> Unit,
    onSyncPolicies: () -> Unit,
    onActivateAdmin: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = strings.deviceOwnerTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            ModuleToggleRow(
                title = strings.hideLauncherTitle,
                subtitle = strings.hideLauncherDesc,
                checked = status.isLauncherIconHidden,
                enabled = !lockActive || !status.isLauncherIconHidden,
                onCheckedChange = onToggleLauncherHide
            )

            Text(
                text = if (status.isDeviceOwner) {
                    strings.deviceOwnerActiveDesc
                } else {
                    strings.deviceOwnerInactiveDesc
                },
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF475569)
            )
            Text(
                text = DeviceShieldManager.ADB_DEVICE_OWNER_COMMAND,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF0369A1),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF1F5F9), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            )
            if (status.isDeviceOwner) {
                Button(onClick = onSyncPolicies, shape = RoundedCornerShape(12.dp)) {
                    Text(strings.btnSyncPolicies)
                }
            } else if (!status.isDeviceAdmin) {
                OutlinedButton(onClick = onActivateAdmin, shape = RoundedCornerShape(12.dp)) {
                    Text(strings.btnEnableAdmin)
                }
            }
        }
    }
}

@Composable
private fun StrictLockCard(
    lockState: LockState,
    nowMillis: Long,
    isDeviceOwner: Boolean,
    isUninstallBlocked: Boolean,
    onSelectLockMode: (LockMode) -> Unit,
    onSelectCooldown: (Int) -> Unit,
    onOpenWitnessPin: () -> Unit,
    onActivateStrictLock: () -> Unit,
    onRequestUnlock: () -> Unit,
    onCancelUnlock: () -> Unit,
    onTryUnlock: (String?) -> Unit,
    onReleaseMaintenance: () -> Unit
) {
    val strings = LocalAppStrings.current
    var pinInput by remember { mutableStateOf("") }
    val remainingMs = LockPolicyEngine.remainingCooldownMillis(lockState, nowMillis)
    val cooldownSatisfied = LockPolicyEngine.isCooldownSatisfied(lockState, nowMillis)
    val needsCooldown = lockState.lockMode != LockMode.WITNESS_PIN
    val needsPin = lockState.lockMode != LockMode.COOLDOWN
    val witnessFallback = when (strings.langCode) {
        "ar" -> "الشاهد"
        "en" -> "Witness"
        else -> "Şahit"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (lockState.strictLockActive) strings.strictLockActiveTitle else strings.strictLockTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (lockState.strictLockActive) Color(0xFF047857) else Color(0xFF0F172A)
            )

            if (!lockState.strictLockActive) {
                Text(
                    text = strings.selectUnlockRule,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B)
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = lockState.lockMode == LockMode.COOLDOWN,
                        onClick = { onSelectLockMode(LockMode.COOLDOWN) },
                        label = { Text(strings.modeCooldown) }
                    )
                    FilterChip(
                        selected = lockState.lockMode == LockMode.WITNESS_PIN,
                        onClick = { onSelectLockMode(LockMode.WITNESS_PIN) },
                        label = { Text(strings.modeWitnessPin) }
                    )
                    FilterChip(
                        selected = lockState.lockMode == LockMode.BOTH,
                        onClick = { onSelectLockMode(LockMode.BOTH) },
                        label = { Text(strings.modeBoth) }
                    )
                }

                if (needsCooldown) {
                    Text(
                        text = strings.cooldownDurationLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B)
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        COOLDOWN_PRESETS.forEach { minutes ->
                            FilterChip(
                                selected = lockState.cooldownMinutes == minutes,
                                onClick = { onSelectCooldown(minutes) },
                                label = { Text(strings.formatCooldownPreset(minutes)) }
                            )
                        }
                    }
                }

                if (needsPin) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (lockState.hasWitnessPin) {
                                strings.pinSavedFmt.format(lockState.witnessName.ifBlank { witnessFallback })
                            } else {
                                strings.pinNotSet
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (lockState.hasWitnessPin) Color(0xFF047857) else Color(0xFFD97706)
                        )
                        OutlinedButton(onClick = onOpenWitnessPin, shape = RoundedCornerShape(12.dp)) {
                            Text(if (lockState.hasWitnessPin) strings.btnChange else strings.btnSetPin)
                        }
                    }
                }

                Button(
                    onClick = onActivateStrictLock,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.btnActivateLock)
                }

                if (isDeviceOwner && isUninstallBlocked) {
                    OutlinedButton(
                        onClick = onReleaseMaintenance,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.btnReleaseMaintenance)
                    }
                }
            } else {
                Text(
                    text = strings.lockProtectedNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF475569)
                )

                if (needsCooldown) {
                    when {
                        lockState.unlockRequestedAtMillis == 0L -> {
                            OutlinedButton(
                                onClick = onRequestUnlock,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(strings.btnStartUnlockTimer)
                            }
                        }

                        !cooldownSatisfied -> {
                            Text(
                                text = strings.remainingTimeFmt.format(strings.formatDuration(remainingMs)),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFD97706)
                            )
                            OutlinedButton(
                                onClick = onCancelUnlock,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(strings.btnCancelUnlockKeepShield)
                            }
                        }

                        else -> {
                            Text(
                                text = strings.cooldownDoneNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF047857)
                            )
                        }
                    }
                }

                if (needsPin && (!needsCooldown || cooldownSatisfied)) {
                    val label = lockState.witnessName.ifBlank { witnessFallback }
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it },
                        label = { Text(strings.pinInputFmt.format(label)) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (!needsCooldown || cooldownSatisfied) {
                    Button(
                        onClick = {
                            onTryUnlock(pinInput)
                            pinInput = ""
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.btnUnlock)
                    }
                }
            }
        }
    }
}

@Composable
private fun WitnessPinDialog(
    initialWitnessName: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    val strings = LocalAppStrings.current
    var witnessName by remember { mutableStateOf(initialWitnessName) }
    var pin by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.witnessDialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.witnessDialogDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF475569)
                )
                OutlinedTextField(
                    value = witnessName,
                    onValueChange = { witnessName = it },
                    label = { Text(strings.witnessNameHint) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it },
                    label = { Text(strings.witnessPinHint) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(witnessName, pin) }) {
                Text(strings.btnSave)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.btnCancel)
            }
        }
    )
}

@Composable
private fun PermissionActionRow(
    title: String,
    enabled: Boolean,
    buttonLabel: String,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF0F172A))
            Text(
                text = if (enabled) strings.stateActive else strings.stateSetupNeeded,
                style = MaterialTheme.typography.bodySmall,
                color = if (enabled) Color(0xFF059669) else Color(0xFFD97706)
            )
        }
        Button(
            onClick = onClick,
            enabled = !enabled,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                disabledContainerColor = Color(0xFFF1F5F9),
                disabledContentColor = Color(0xFF94A3B8)
            )
        ) {
            Text(if (enabled) strings.stateReady else buttonLabel)
        }
    }
}

@Composable
private fun ModuleToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF0F172A)
            )
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange
        )
    }
}
