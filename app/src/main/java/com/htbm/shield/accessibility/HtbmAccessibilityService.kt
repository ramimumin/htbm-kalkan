package com.htbm.shield.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast
import com.htbm.shield.data.AppStrings
import com.htbm.shield.data.BedtimeLockEvaluator
import com.htbm.shield.data.LockPolicyEngine
import com.htbm.shield.data.PenaltyPolicyEngine
import com.htbm.shield.data.ReminderCategory
import com.htbm.shield.data.ShieldPreferences
import com.htbm.shield.data.WellnessTracker
import com.htbm.shield.ui.ShieldNotificationHelper
import java.util.Calendar

/**
 * Observes foreground UI changes to guard shield settings while strict lock is active
 * and surgically block Reels, Shorts, TikTok, and browser short-video feeds.
 */
class HtbmAccessibilityService : AccessibilityService() {

    private lateinit var prefs: ShieldPreferences
    private lateinit var overlayManager: ShieldOverlayManager
    private var lastInterventionAtMs: Long = 0L
    private var lastFullScreenAtMs: Long = 0L
    private var lastToastAtMs: Long = 0L
    private var lastNotifCheckAtMs: Long = 0L
    private var lastHtbmSettingsContextAtMs: Long = 0L
    private var consecutiveSettingsHits: Int = 0
    private var consecutiveShortFormHits: Int = 0
    private var grayscaleAppliedByService: Boolean = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        prefs = ShieldPreferences(this)
        overlayManager = ShieldOverlayManager(this)
        ShieldNotificationHelper.ensurePersistentNotification(this)
    }

    override fun onDestroy() {
        if (grayscaleAppliedByService) {
            GrayscaleFocusController.setGrayscaleEnabled(this, false)
            grayscaleAppliedByService = false
        }
        if (::overlayManager.isInitialized) {
            overlayManager.dismiss()
        }
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val activeEvent = event ?: return
        val packageName = activeEvent.packageName?.toString() ?: return

        if (!::prefs.isInitialized) prefs = ShieldPreferences(this)
        if (!::overlayManager.isInitialized) overlayManager = ShieldOverlayManager(this)

        val nowElapsed = SystemClock.elapsedRealtime()
        if (nowElapsed - lastNotifCheckAtMs >= PERSISTENT_NOTIF_REFRESH_MS) {
            lastNotifCheckAtMs = nowElapsed
            ShieldNotificationHelper.ensurePersistentNotification(this)
        }

        if (prefs.settingsGuardEnabled &&
            prefs.strictLockActive &&
            packageName in SettingsGuardMatcher.GUARDED_PACKAGES
        ) {
            val handledTamper = handleSettingsGuard(packageName)
            if (handledTamper) return
            // Do not return early for package installers or "android" system package.
            if (packageName !in AppInstallAndUsageGuard.INSTALLER_PACKAGES &&
                packageName != SettingsGuardMatcher.ANDROID_SYSTEM_PACKAGE
            ) {
                return
            }
        } else if (packageName !in SettingsGuardMatcher.GUARDED_PACKAGES) {
            consecutiveSettingsHits = 0
            lastHtbmSettingsContextAtMs = 0L
        }

        val bannedApps = prefs.getBlockedApps()
        val launchedBannedApp = AppInstallAndUsageGuard.matchLaunchedPackage(packageName, bannedApps)
        if (launchedBannedApp != null) {
            val strings = prefs.resolvedStrings()
            triggerHomeIntervention(
                titleText = strings.overlayBannedAppTitle,
                bodyText = strings.overlayBannedAppLaunchBodyFmt.format(launchedBannedApp.label)
            )
            postBlockAlertNotification(
                title = strings.overlayBannedAppTitle,
                body = strings.overlayBannedAppLaunchBodyFmt.format(launchedBannedApp.label),
                category = ReminderCategory.SHORT_FORM_TIME,
                reasonLabel = launchedBannedApp.label
            )
            return
        }

        val shouldGrayscale = prefs.grayscaleSocialEnabled &&
            GrayscaleFocusController.isGrayscaleTarget(packageName)
        if (shouldGrayscale != grayscaleAppliedByService) {
            if (GrayscaleFocusController.setGrayscaleEnabled(this, shouldGrayscale)) {
                grayscaleAppliedByService = shouldGrayscale
            } else if (!shouldGrayscale) {
                grayscaleAppliedByService = false
            }
        }

        val isHighRiskPkg = packageName in WellnessTracker.HIGH_RISK_PACKAGES
        if (isHighRiskPkg && handleCrisisOrBedtimeLock()) {
            return
        }

        if (prefs.blockAdultContent &&
            packageName in ShortFormFeedDetector.BROWSER_PACKAGES
        ) {
            val penaltyState = prefs.currentPenaltyState()
            val nowMillis = System.currentTimeMillis()
            if (PenaltyPolicyEngine.isBrowserLocked(penaltyState, nowMillis)) {
                triggerBrowserPenaltyLock(penaltyState.mandatoryMotivationRequired, nowMillis, penaltyState.browserLockUntilMillis)
                return
            }
        }

        if (prefs.blockAdultContent &&
            prefs.blockAlternateBrowsers &&
            packageName in ShortFormFeedDetector.ALTERNATE_BYPASS_BROWSERS
        ) {
            val strings = prefs.resolvedStrings()
            triggerHomeIntervention(
                titleText = strings.overlayAltBrowserTitle,
                bodyText = strings.overlayAltBrowserBody
            )
            return
        }

        if (prefs.blockStreamingSites &&
            packageName in ShortFormFeedDetector.STREAMING_APP_PACKAGES
        ) {
            val strings = prefs.resolvedStrings()
            triggerHomeIntervention(
                titleText = strings.overlayStreamingTitle,
                bodyText = strings.overlayStreamingBody
            )
            postBlockAlertNotification(
                title = strings.overlayStreamingTitle,
                body = strings.overlayStreamingBody,
                category = ReminderCategory.SHORT_FORM_TIME,
                reasonLabel = strings.shortFormLabel(ShortFormTarget.STREAMING_SITE)
            )
            return
        }

        val isShortFormPkg = (prefs.blockReelsAndShorts || prefs.blockStreamingSites) &&
            packageName in ShortFormFeedDetector.MONITORED_PACKAGES
        val isSearchPkg = (prefs.blockAdultContent && (
            (prefs.blockNsfwSearch && packageName in NsfwSearchDetector.MONITORED_SEARCH_PACKAGES) ||
                (prefs.blockAlternateBrowsers && packageName == NsfwSearchDetector.PLAY_STORE_PACKAGE)
            )) || (prefs.blockStreamingSites && packageName == NsfwSearchDetector.PLAY_STORE_PACKAGE)
        val bannedChannels = prefs.getBlockedChannels().toSet()
        val customDomains = prefs.getBlockedDomains()
        val isChannelPkg = bannedChannels.isNotEmpty() && packageName in BlockedChannelDetector.MONITORED_CHANNEL_PACKAGES
        val isStoreOrInstaller = packageName == AppInstallAndUsageGuard.PLAY_STORE_PACKAGE ||
            packageName in AppInstallAndUsageGuard.INSTALLER_PACKAGES
        val isBrowserCustomDomainPkg = customDomains.isNotEmpty() && packageName in ShortFormFeedDetector.BROWSER_PACKAGES

        if (isShortFormPkg || isSearchPkg || isChannelPkg || isStoreOrInstaller || isBrowserCustomDomainPkg) {
            handleContentProtection(
                packageName = packageName,
                checkShortForm = isShortFormPkg,
                checkNsfwSearch = isSearchPkg,
                bannedChannels = bannedChannels,
                bannedApps = bannedApps,
                customDomains = customDomains
            )
        } else {
            consecutiveShortFormHits = 0
        }
    }

    private fun handleCrisisOrBedtimeLock(): Boolean {
        val nowMillis = System.currentTimeMillis()
        val strings = prefs.resolvedStrings()
        if (WellnessTracker.isPanicActive(prefs.panicEndsAtMillis, nowMillis)) {
            val remaining = strings.formatDuration(
                WellnessTracker.remainingPanicMillis(prefs.panicEndsAtMillis, nowMillis)
            )
            triggerHomeIntervention(
                titleText = strings.overlayPanicTitle,
                bodyText = strings.overlayPanicBodyFmt.format(remaining)
            )
            return true
        }

        val schedule = prefs.currentBedtimeSchedule()
        if (BedtimeLockEvaluator.isInsideWindow(schedule, currentMinuteOfDay())) {
            triggerHomeIntervention(
                titleText = strings.overlayBedtimeTitle,
                bodyText = strings.overlayBedtimeBodyFmt.format(schedule.formatWindow())
            )
            return true
        }
        return false
    }

    private fun triggerBrowserPenaltyLock(
        mandatoryChallenge: Boolean,
        nowMillis: Long,
        lockUntilMillis: Long
    ) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastInterventionAtMs < INTERVENTION_DEBOUNCE_MS) return
        lastInterventionAtMs = now
        prefs.incrementBlockedCount()

        val strings = prefs.resolvedStrings()
        val subtitle = if (mandatoryChallenge) {
            strings.penaltyMandatoryDesc
        } else {
            val remaining = strings.formatDuration((lockUntilMillis - nowMillis).coerceAtLeast(0L))
            strings.browserLocked1hDescFmt.format(remaining)
        }
        overlayManager.showBlockedBanner(titleText = strings.browserLocked1hTitle, bodyText = subtitle)
        performGlobalAction(GLOBAL_ACTION_HOME)
        postBlockAlertNotification(
            title = strings.browserLocked1hTitle,
            body = subtitle,
            category = ReminderCategory.ADULT_AND_GAZE,
            reasonLabel = subtitle
        )
    }

    private fun postBlockAlertNotification(
        title: String,
        body: String,
        category: ReminderCategory,
        reasonLabel: String
    ) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastFullScreenAtMs < FULLSCREEN_LAUNCH_DEBOUNCE_MS) return
        lastFullScreenAtMs = now
        ShieldNotificationHelper.showBlockAlertNotification(
            context = this,
            title = title,
            body = body,
            category = category,
            reasonLabel = reasonLabel
        )
    }

    private fun triggerHomeIntervention(titleText: String, bodyText: String) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastInterventionAtMs < INTERVENTION_DEBOUNCE_MS) return
        lastInterventionAtMs = now
        prefs.incrementBlockedCount()
        overlayManager.showBlockedBanner(titleText = titleText, bodyText = bodyText)
        performGlobalAction(GLOBAL_ACTION_HOME)
    }

    private fun currentMinuteOfDay(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    private fun resolveTargetWindowRoot(packageName: String): AccessibilityNodeInfo? {
        val active = rootInActiveWindow
        if (active != null && active.packageName?.toString() == packageName) {
            return active
        }
        val matchingWindow = windows?.firstOrNull { win ->
            win.root?.packageName?.toString() == packageName
        }
        return matchingWindow?.root ?: active
    }

    private fun handleSettingsGuard(packageName: String): Boolean {
        val root = resolveTargetWindowRoot(packageName) ?: return false
        val nodes = ArrayList<UiNodeSnapshot>(MAX_COLLECTED_NODES)
        collectNodeSnapshots(root, nodes, depth = 0)
        val texts = nodes.flatMap { listOfNotNull(it.text, it.contentDescription) }

        val now = SystemClock.elapsedRealtime()
        if (packageName != SettingsGuardMatcher.ANDROID_SYSTEM_PACKAGE &&
            SettingsGuardMatcher.mentionsApp(texts)
        ) {
            lastHtbmSettingsContextAtMs = now
        }
        val recentContext = (now - lastHtbmSettingsContextAtMs) <= SETTINGS_CONTEXT_WINDOW_MS

        if (!SettingsGuardMatcher.isTamperAttempt(packageName, texts, recentContext)) {
            if (packageName != SettingsGuardMatcher.ANDROID_SYSTEM_PACKAGE) {
                consecutiveSettingsHits = 0
            }
            return false
        }

        if (now - lastInterventionAtMs < SETTINGS_INTERVENTION_DEBOUNCE_MS) return true
        lastInterventionAtMs = now
        consecutiveSettingsHits += 1

        prefs.incrementBlockedCount()

        if (consecutiveSettingsHits >= SETTINGS_HOME_FALLBACK_THRESHOLD) {
            performGlobalAction(GLOBAL_ACTION_HOME)
            consecutiveSettingsHits = 0
        } else {
            performGlobalAction(GLOBAL_ACTION_BACK)
        }

        if (now - lastToastAtMs >= TOAST_COOLDOWN_MS) {
            lastToastAtMs = now
            val msg = AppStrings.forCode(prefs.appLanguage.resolveCode()).settingsLockedToast
            Toast.makeText(
                applicationContext,
                msg,
                Toast.LENGTH_SHORT
            ).show()
        }
        return true
    }

    private fun handleContentProtection(
        packageName: String,
        checkShortForm: Boolean,
        checkNsfwSearch: Boolean,
        bannedChannels: Set<String>,
        bannedApps: List<BlockedAppRule>,
        customDomains: List<String>
    ) {
        val isTiktokImmediate = checkShortForm &&
            prefs.blockReelsAndShorts &&
            prefs.blockTiktok &&
            packageName in ShortFormFeedDetector.TIKTOK_PACKAGES

        val nodes = if (isTiktokImmediate) {
            emptyList()
        } else {
            val root = resolveTargetWindowRoot(packageName) ?: return
            ArrayList<UiNodeSnapshot>(MAX_COLLECTED_NODES).also { list ->
                collectNodeSnapshots(root, list, depth = 0)
            }
        }

        val strings = prefs.resolvedStrings()
        val bannedStoreApp = AppInstallAndUsageGuard.matchBannedAppInStoreOrInstaller(packageName, nodes, bannedApps)
        if (bannedStoreApp != null) {
            val now = SystemClock.elapsedRealtime()
            if (now - lastInterventionAtMs >= INTERVENTION_DEBOUNCE_MS) {
                lastInterventionAtMs = now
                prefs.incrementReelsBlockedCount()
                val body = strings.overlayBannedAppStoreBodyFmt.format(bannedStoreApp.label)
                overlayManager.showBlockedBanner(
                    titleText = strings.overlayBannedAppTitle,
                    bodyText = body
                )
                performGlobalAction(GLOBAL_ACTION_BACK)
                postBlockAlertNotification(
                    title = strings.overlayBannedAppTitle,
                    body = body,
                    category = ReminderCategory.SHORT_FORM_TIME,
                    reasonLabel = bannedStoreApp.label
                )
            }
            return
        }

        if (prefs.blockPlayStoreInstalls &&
            AppInstallAndUsageGuard.isInstallAttempt(packageName, nodes, prefs.strictLockActive)
        ) {
            val now = SystemClock.elapsedRealtime()
            if (now - lastInterventionAtMs >= INTERVENTION_DEBOUNCE_MS) {
                lastInterventionAtMs = now
                consecutiveShortFormHits += 1
                prefs.incrementBlockedCount()
                overlayManager.showBlockedBanner(
                    titleText = strings.overlayPlayStoreTitle,
                    bodyText = strings.overlayPlayStoreBody
                )
                if (consecutiveShortFormHits >= HOME_FALLBACK_THRESHOLD) {
                    performGlobalAction(GLOBAL_ACTION_HOME)
                    consecutiveShortFormHits = 0
                } else {
                    performGlobalAction(GLOBAL_ACTION_BACK)
                }
                postBlockAlertNotification(
                    title = strings.overlayPlayStoreTitle,
                    body = strings.overlayPlayStoreBody,
                    category = ReminderCategory.SHORT_FORM_TIME,
                    reasonLabel = strings.overlayPlayStoreTitle
                )
            }
            return
        }

        if (packageName in ShortFormFeedDetector.BROWSER_PACKAGES && customDomains.isNotEmpty()) {
            val matchedDomain = nodes.firstNotNullOfOrNull { node ->
                val urlCandidate = "${node.text.orEmpty()} ${node.contentDescription.orEmpty()}".lowercase()
                customDomains.firstOrNull { domain -> urlCandidate.contains(domain) }
            }
            if (matchedDomain != null) {
                val body = strings.overlayCustomSiteBodyFmt.format(matchedDomain)
                triggerHomeIntervention(
                    titleText = strings.overlayCustomSiteTitle,
                    bodyText = body
                )
                postBlockAlertNotification(
                    title = strings.overlayCustomSiteTitle,
                    body = body,
                    category = ReminderCategory.SHORT_FORM_TIME,
                    reasonLabel = matchedDomain
                )
                return
            }
        }

        if (checkNsfwSearch && (prefs.blockAlternateBrowsers || prefs.blockStreamingSites) &&
            NsfwSearchDetector.isBypassStoreSearch(packageName, nodes)
        ) {
            triggerHomeIntervention(
                titleText = strings.overlayPlayStoreTitle,
                bodyText = strings.overlayPlayStoreBody
            )
            return
        }

        if (checkNsfwSearch && prefs.blockAdultContent && prefs.blockNsfwSearch &&
            (NsfwSearchDetector.isExplicitSearch(packageName, nodes) ||
                NsfwSearchDetector.isSensitiveSocialScreen(packageName, nodes))
        ) {
            val now = SystemClock.elapsedRealtime()
            if (now - lastInterventionAtMs < INTERVENTION_DEBOUNCE_MS) return
            lastInterventionAtMs = now
            consecutiveShortFormHits += 1

            prefs.incrementAdultBlockedCount()
            val transition = prefs.recordAdultAttempt()
            overlayManager.showBlockedBanner(
                titleText = strings.overlayAdultTitle,
                bodyText = strings.overlayAdultBody
            )
            if (transition.triggeredOneHourLock || consecutiveShortFormHits >= HOME_FALLBACK_THRESHOLD) {
                performGlobalAction(GLOBAL_ACTION_HOME)
                consecutiveShortFormHits = 0
            } else {
                performGlobalAction(GLOBAL_ACTION_BACK)
            }
            postBlockAlertNotification(
                title = strings.overlayAdultTitle,
                body = strings.overlayAdultBody,
                category = ReminderCategory.ADULT_AND_GAZE,
                reasonLabel = strings.statAdultShield
            )
            return
        }

        val matchedChannel = BlockedChannelDetector.detectBlockedChannel(packageName, nodes, bannedChannels)
        if (matchedChannel != null) {
            val now = SystemClock.elapsedRealtime()
            if (now - lastInterventionAtMs < INTERVENTION_DEBOUNCE_MS) return
            lastInterventionAtMs = now

            prefs.incrementReelsBlockedCount()
            val body = strings.overlayChannelBodyFmt.format(matchedChannel)
            overlayManager.showBlockedBanner(
                titleText = strings.overlayChannelTitle,
                bodyText = body
            )
            if (packageName == ShortFormFeedDetector.YOUTUBE_PACKAGE) {
                // Close only the banned video; keep the user inside YouTube.
                consecutiveShortFormHits = 0
                performGlobalAction(GLOBAL_ACTION_BACK)
            } else {
                consecutiveShortFormHits += 1
                if (consecutiveShortFormHits >= HOME_FALLBACK_THRESHOLD) {
                    performGlobalAction(GLOBAL_ACTION_HOME)
                    consecutiveShortFormHits = 0
                } else {
                    performGlobalAction(GLOBAL_ACTION_BACK)
                }
            }
            postBlockAlertNotification(
                title = strings.overlayChannelTitle,
                body = body,
                category = ReminderCategory.SHORT_FORM_TIME,
                reasonLabel = matchedChannel
            )
            return
        }

        if (!checkShortForm) {
            consecutiveShortFormHits = 0
            return
        }

        val reelsActive = prefs.blockReelsAndShorts
        val config = ShortFormFilterConfig(
            blockInstagramReels = reelsActive && prefs.blockInstagramReels,
            blockInstagramExplore = reelsActive && prefs.blockInstagramExplore,
            blockYoutubeShorts = reelsActive && prefs.blockYoutubeShorts,
            blockTiktok = reelsActive && prefs.blockTiktok,
            blockBrowserShorts = reelsActive && prefs.blockBrowserShorts,
            blockStreamingSites = prefs.blockStreamingSites
        )

        val target = ShortFormFeedDetector.detect(packageName, nodes, config)
        if (target == null) {
            consecutiveShortFormHits = 0
            return
        }

        val now = SystemClock.elapsedRealtime()
        if (now - lastInterventionAtMs < INTERVENTION_DEBOUNCE_MS) return
        lastInterventionAtMs = now
        consecutiveShortFormHits += 1

        val label = strings.shortFormLabel(target)
        prefs.incrementReelsBlockedCount()
        val body = strings.overlayFocusBodyFmt.format(label)
        overlayManager.showBlockedBanner(
            titleText = strings.overlayFocusTitle,
            bodyText = body
        )

        if (target == ShortFormTarget.YOUTUBE_SHORTS) {
            // Stay inside YouTube and only close the Short video.
            consecutiveShortFormHits = 0
            performGlobalAction(GLOBAL_ACTION_BACK)
            postBlockAlertNotification(
                title = strings.overlayFocusTitle,
                body = body,
                category = ReminderCategory.SHORT_FORM_TIME,
                reasonLabel = label
            )
            return
        }

        if (target == ShortFormTarget.TIKTOK ||
            target == ShortFormTarget.STREAMING_SITE ||
            consecutiveShortFormHits >= HOME_FALLBACK_THRESHOLD
        ) {
            performGlobalAction(GLOBAL_ACTION_HOME)
            consecutiveShortFormHits = 0
        } else {
            performGlobalAction(GLOBAL_ACTION_BACK)
        }
        postBlockAlertNotification(
            title = strings.overlayFocusTitle,
            body = body,
            category = ReminderCategory.SHORT_FORM_TIME,
            reasonLabel = label
        )
    }

    private fun collectNodeSnapshots(
        node: AccessibilityNodeInfo,
        out: MutableList<UiNodeSnapshot>,
        depth: Int,
        inheritedSelected: Boolean = false
    ) {
        if (depth > MAX_TREE_DEPTH || out.size >= MAX_COLLECTED_NODES) return

        val viewId = node.viewIdResourceName
        val text = node.text?.toString()?.takeIf { it.isNotBlank() }
        val desc = node.contentDescription?.toString()?.takeIf { it.isNotBlank() }
        val childCount = node.childCount
        val selfSelected = node.isSelected
        // Propagate selected state only across compact tab/button containers (childCount <= 4)
        // so an outer selected tab container marks its inner "Shorts"/"Reels" label as selected.
        val effectiveSelected = selfSelected || inheritedSelected

        if (viewId != null || text != null || desc != null || effectiveSelected) {
            out.add(UiNodeSnapshot(viewId = viewId, text = text, contentDescription = desc, selected = effectiveSelected))
        }

        val passSelectedToChildren = effectiveSelected && childCount <= 4
        for (i in 0 until childCount) {
            if (out.size >= MAX_COLLECTED_NODES) break
            val child = node.getChild(i) ?: continue
            collectNodeSnapshots(child, out, depth + 1, passSelectedToChildren)
        }
    }

    override fun onInterrupt() = Unit

    companion object {
        private const val MAX_TREE_DEPTH = 32
        private const val MAX_COLLECTED_NODES = 1200
        private const val INTERVENTION_DEBOUNCE_MS = 500L
        private const val SETTINGS_INTERVENTION_DEBOUNCE_MS = 180L
        private const val FULLSCREEN_LAUNCH_DEBOUNCE_MS = 1_600L
        private const val TOAST_COOLDOWN_MS = 3_000L
        private const val PERSISTENT_NOTIF_REFRESH_MS = 15_000L
        private const val SETTINGS_CONTEXT_WINDOW_MS = 12_000L
        private const val SETTINGS_HOME_FALLBACK_THRESHOLD = 2
        private const val HOME_FALLBACK_THRESHOLD = 3

        /**
         * Returns true if this AccessibilityService is currently enabled in Android Settings.
         */
        fun isEnabled(context: Context): Boolean {
            val expected = ComponentName(context, HtbmAccessibilityService::class.java)
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false

            return enabledServices.split(':').any { rawComponent ->
                ComponentName.unflattenFromString(rawComponent) == expected
            }
        }
    }
}
