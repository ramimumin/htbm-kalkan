package com.htbm.shield.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Persists HTBM shield configuration, lock state, cooldown progress, and salted witness PIN.
 */
class ShieldPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var blockReelsAndShorts: Boolean
        get() = prefs.getBoolean(KEY_BLOCK_REELS_SHORTS, true)
        set(value) = prefs.edit().putBoolean(KEY_BLOCK_REELS_SHORTS, value).apply()

    var blockInstagramReels: Boolean
        get() = prefs.getBoolean(KEY_BLOCK_IG_REELS, true)
        set(value) = prefs.edit().putBoolean(KEY_BLOCK_IG_REELS, value).apply()

    var blockInstagramExplore: Boolean
        get() = prefs.getBoolean(KEY_BLOCK_IG_EXPLORE, true)
        set(value) = prefs.edit().putBoolean(KEY_BLOCK_IG_EXPLORE, value).apply()

    var blockYoutubeShorts: Boolean
        get() = prefs.getBoolean(KEY_BLOCK_YT_SHORTS, true)
        set(value) = prefs.edit().putBoolean(KEY_BLOCK_YT_SHORTS, value).apply()

    var blockTiktok: Boolean
        get() = prefs.getBoolean(KEY_BLOCK_TIKTOK, true)
        set(value) = prefs.edit().putBoolean(KEY_BLOCK_TIKTOK, value).apply()

    var blockBrowserShorts: Boolean
        get() = prefs.getBoolean(KEY_BLOCK_BROWSER_SHORTS, true)
        set(value) = prefs.edit().putBoolean(KEY_BLOCK_BROWSER_SHORTS, value).apply()

    var blockStreamingSites: Boolean
        get() = prefs.getBoolean(KEY_BLOCK_STREAMING_SITES, true)
        set(value) = prefs.edit().putBoolean(KEY_BLOCK_STREAMING_SITES, value).apply()

    var blockPlayStoreInstalls: Boolean
        get() = prefs.getBoolean(KEY_BLOCK_PLAY_STORE_INSTALLS, true)
        set(value) = prefs.edit().putBoolean(KEY_BLOCK_PLAY_STORE_INSTALLS, value).apply()

    var blockAdultContent: Boolean
        get() = prefs.getBoolean(KEY_BLOCK_ADULT, true)
        set(value) = prefs.edit().putBoolean(KEY_BLOCK_ADULT, value).apply()

    var enforceSafeSearch: Boolean
        get() = prefs.getBoolean(KEY_ENFORCE_SAFESEARCH, true)
        set(value) = prefs.edit().putBoolean(KEY_ENFORCE_SAFESEARCH, value).apply()

    var blockNsfwSearch: Boolean
        get() = prefs.getBoolean(KEY_BLOCK_NSFW_SEARCH, true)
        set(value) = prefs.edit().putBoolean(KEY_BLOCK_NSFW_SEARCH, value).apply()

    var blockAlternateBrowsers: Boolean
        get() = prefs.getBoolean(KEY_BLOCK_ALT_BROWSERS, true)
        set(value) = prefs.edit().putBoolean(KEY_BLOCK_ALT_BROWSERS, value).apply()

    var grayscaleSocialEnabled: Boolean
        get() = prefs.getBoolean(KEY_GRAYSCALE_SOCIAL, false)
        set(value) = prefs.edit().putBoolean(KEY_GRAYSCALE_SOCIAL, value).apply()

    var onboardingCompleted: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, value).apply()

    var termsConsentAccepted: Boolean
        get() = prefs.getBoolean(KEY_TERMS_CONSENT_ACCEPTED, false)
        set(value) = prefs.edit().putBoolean(KEY_TERMS_CONSENT_ACCEPTED, value).apply()

    var appLanguage: AppLanguage
        get() {
            val raw = prefs.getString(KEY_APP_LANGUAGE, AppLanguage.SYSTEM.name)
            return runCatching { AppLanguage.valueOf(raw ?: AppLanguage.SYSTEM.name) }
                .getOrDefault(AppLanguage.SYSTEM)
        }
        set(value) = prefs.edit().putString(KEY_APP_LANGUAGE, value.name).apply()

    fun resolvedStrings(): AppStrings = AppStrings.forCode(appLanguage.resolveCode())

    var settingsGuardEnabled: Boolean
        get() = prefs.getBoolean(KEY_SETTINGS_GUARD, true)
        set(value) = prefs.edit().putBoolean(KEY_SETTINGS_GUARD, value).apply()

    var strictLockActive: Boolean
        get() = prefs.getBoolean(KEY_STRICT_LOCK, false)
        set(value) = prefs.edit().putBoolean(KEY_STRICT_LOCK, value).apply()

    var lockMode: LockMode
        get() {
            val raw = prefs.getString(KEY_LOCK_MODE, LockMode.COOLDOWN.name)
            return runCatching { LockMode.valueOf(raw ?: LockMode.COOLDOWN.name) }
                .getOrDefault(LockMode.COOLDOWN)
        }
        set(value) = prefs.edit().putString(KEY_LOCK_MODE, value.name).apply()

    var cooldownMinutes: Int
        get() = prefs.getInt(KEY_COOLDOWN_MINUTES, DEFAULT_COOLDOWN_MINUTES)
        set(value) = prefs.edit().putInt(KEY_COOLDOWN_MINUTES, value.coerceAtLeast(1)).apply()

    var unlockRequestedAtMillis: Long
        get() = prefs.getLong(KEY_UNLOCK_REQUESTED_AT, 0L)
        set(value) = prefs.edit().putLong(KEY_UNLOCK_REQUESTED_AT, value).apply()

    var witnessName: String
        get() = prefs.getString(KEY_WITNESS_NAME, "") ?: ""
        set(value) = prefs.edit().putString(KEY_WITNESS_NAME, value.trim()).apply()

    var blockedEventCount: Int
        get() = prefs.getInt(KEY_BLOCKED_COUNT, 0)
        set(value) = prefs.edit().putInt(KEY_BLOCKED_COUNT, value).apply()

    var reelsBlockedCount: Int
        get() = prefs.getInt(KEY_REELS_BLOCKED_COUNT, 0)
        set(value) = prefs.edit().putInt(KEY_REELS_BLOCKED_COUNT, value).apply()

    var adultBlockedCount: Int
        get() = prefs.getInt(KEY_ADULT_BLOCKED_COUNT, 0)
        set(value) = prefs.edit().putInt(KEY_ADULT_BLOCKED_COUNT, value).apply()

    var streakStartMillis: Long
        get() {
            val saved = prefs.getLong(KEY_STREAK_START_MILLIS, 0L)
            if (saved > 0L) return saved
            val now = System.currentTimeMillis()
            prefs.edit().putLong(KEY_STREAK_START_MILLIS, now).apply()
            return now
        }
        set(value) = prefs.edit().putLong(KEY_STREAK_START_MILLIS, value).apply()

    var panicEndsAtMillis: Long
        get() = prefs.getLong(KEY_PANIC_ENDS_AT, 0L)
        set(value) = prefs.edit().putLong(KEY_PANIC_ENDS_AT, value).apply()

    var bedtimeLockEnabled: Boolean
        get() = prefs.getBoolean(KEY_BEDTIME_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_BEDTIME_ENABLED, value).apply()

    var bedtimeStartMinute: Int
        get() = prefs.getInt(KEY_BEDTIME_START_MIN, 23 * 60)
        set(value) = prefs.edit().putInt(KEY_BEDTIME_START_MIN, value).apply()

    var bedtimeEndMinute: Int
        get() = prefs.getInt(KEY_BEDTIME_END_MIN, 6 * 60)
        set(value) = prefs.edit().putInt(KEY_BEDTIME_END_MIN, value).apply()

    fun currentBedtimeSchedule(): BedtimeSchedule {
        return BedtimeSchedule(
            enabled = bedtimeLockEnabled,
            startMinuteOfDay = bedtimeStartMinute,
            endMinuteOfDay = bedtimeEndMinute
        )
    }

    fun startPanicSession(durationMinutes: Int, nowMillis: Long = System.currentTimeMillis()) {
        val endsAt = nowMillis + durationMinutes.coerceAtLeast(1) * 60_000L
        if (endsAt > panicEndsAtMillis) {
            panicEndsAtMillis = endsAt
        }
    }

    fun recordUrgeTrigger(trigger: UrgeTrigger, resetStreak: Boolean, nowMillis: Long = System.currentTimeMillis()) {
        val key = KEY_TRIGGER_PREFIX + trigger.name
        val editor = prefs.edit().putInt(key, prefs.getInt(key, 0) + 1)
        if (resetStreak) {
            editor.putLong(KEY_STREAK_START_MILLIS, nowMillis)
        }
        editor.apply()
    }

    fun triggerCount(trigger: UrgeTrigger): Int {
        return prefs.getInt(KEY_TRIGGER_PREFIX + trigger.name, 0)
    }

    fun allTriggerCounts(): Map<UrgeTrigger, Int> {
        return UrgeTrigger.entries.associateWith { triggerCount(it) }
    }

    fun incrementReelsBlockedCount() {
        prefs.edit()
            .putInt(KEY_REELS_BLOCKED_COUNT, reelsBlockedCount + 1)
            .putInt(KEY_BLOCKED_COUNT, blockedEventCount + 1)
            .apply()
    }

    fun incrementAdultBlockedCount() {
        prefs.edit()
            .putInt(KEY_ADULT_BLOCKED_COUNT, adultBlockedCount + 1)
            .putInt(KEY_BLOCKED_COUNT, blockedEventCount + 1)
            .apply()
    }

    fun hasWitnessPin(): Boolean {
        return !prefs.getString(KEY_WITNESS_PIN_HASH, null).isNullOrBlank() &&
            !prefs.getString(KEY_WITNESS_PIN_SALT, null).isNullOrBlank()
    }

    fun setWitnessPin(pin: String): Boolean {
        if (pin.length < 4) return false
        val salt = LockPolicyEngine.generateSalt()
        val hash = LockPolicyEngine.hashPin(pin, salt)
        prefs.edit()
            .putString(KEY_WITNESS_PIN_SALT, salt)
            .putString(KEY_WITNESS_PIN_HASH, hash)
            .apply()
        return true
    }

    fun clearWitnessPin() {
        prefs.edit()
            .remove(KEY_WITNESS_PIN_SALT)
            .remove(KEY_WITNESS_PIN_HASH)
            .apply()
    }

    fun currentLockState(): LockState {
        return LockState(
            strictLockActive = strictLockActive,
            lockMode = lockMode,
            cooldownMinutes = cooldownMinutes,
            unlockRequestedAtMillis = unlockRequestedAtMillis,
            hasWitnessPin = hasWitnessPin(),
            witnessName = witnessName
        )
    }

    fun activateStrictLock() {
        prefs.edit()
            .putBoolean(KEY_STRICT_LOCK, true)
            .putLong(KEY_UNLOCK_REQUESTED_AT, 0L)
            .apply()
    }

    fun requestUnlock(nowMillis: Long = System.currentTimeMillis()) {
        if (strictLockActive && unlockRequestedAtMillis == 0L) {
            unlockRequestedAtMillis = nowMillis
        }
    }

    fun cancelUnlockRequest() {
        unlockRequestedAtMillis = 0L
    }

    fun tryUnlock(pinInput: String? = null, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val allowed = LockPolicyEngine.canUnlock(
            state = currentLockState(),
            pinInput = pinInput,
            salt = prefs.getString(KEY_WITNESS_PIN_SALT, null),
            expectedHash = prefs.getString(KEY_WITNESS_PIN_HASH, null),
            nowMillis = nowMillis
        )
        if (!allowed) return false

        prefs.edit()
            .putBoolean(KEY_STRICT_LOCK, false)
            .putLong(KEY_UNLOCK_REQUESTED_AT, 0L)
            .apply()
        return true
    }

    @Synchronized
    fun getBlockedChannels(): List<String> {
        val raw = prefs.getStringSet(KEY_BLOCKED_CHANNELS, emptySet()).orEmpty()
        return raw.sortedBy { it.lowercase() }
    }

    @Synchronized
    fun addBlockedChannel(channelInput: String): Boolean {
        val cleaned = channelInput.trim()
        val normalized = com.htbm.shield.accessibility.BlockedChannelDetector.normalizeChannelInput(cleaned)
        if (normalized.length < com.htbm.shield.accessibility.BlockedChannelDetector.MIN_CHANNEL_LENGTH) {
            return false
        }
        val next = prefs.getStringSet(KEY_BLOCKED_CHANNELS, emptySet()).orEmpty().toMutableSet()
        // Prevent duplicate normalized entries while preserving the user's readable label
        val duplicate = next.any {
            com.htbm.shield.accessibility.BlockedChannelDetector.normalizeChannelInput(it) == normalized
        }
        if (duplicate) return false
        next.add(cleaned)
        prefs.edit().putStringSet(KEY_BLOCKED_CHANNELS, next).apply()
        return true
    }

    @Synchronized
    fun removeBlockedChannel(channel: String): Boolean {
        if (strictLockActive) return false
        val next = prefs.getStringSet(KEY_BLOCKED_CHANNELS, emptySet()).orEmpty().toMutableSet()
        val removed = next.remove(channel)
        if (removed) {
            prefs.edit().putStringSet(KEY_BLOCKED_CHANNELS, next).apply()
        }
        return removed
    }

    @Synchronized
    fun getBlockedApps(): List<com.htbm.shield.accessibility.BlockedAppRule> {
        val raw = prefs.getStringSet(KEY_BLOCKED_APPS, emptySet()).orEmpty()
        return raw.mapNotNull { com.htbm.shield.accessibility.BlockedAppRule.fromStorageString(it) }
            .sortedBy { it.label.lowercase() }
    }

    @Synchronized
    fun addBlockedApp(labelInput: String, packageName: String? = null): Boolean {
        val cleanLabel = labelInput.trim()
        val cleanPkg = packageName?.trim()?.takeIf { it.isNotEmpty() }
        if (cleanPkg == null && cleanLabel.length < com.htbm.shield.accessibility.AppInstallAndUsageGuard.MIN_APP_LABEL_LENGTH) {
            return false
        }
        val candidate = com.htbm.shield.accessibility.BlockedAppRule(
            id = (cleanPkg ?: cleanLabel).lowercase(),
            label = cleanLabel.ifEmpty { cleanPkg.orEmpty() },
            packageName = cleanPkg
        )
        val existing = getBlockedApps()
        if (existing.any {
                (cleanPkg != null && it.packageName.equals(cleanPkg, ignoreCase = true)) ||
                    it.label.equals(candidate.label, ignoreCase = true)
            }
        ) {
            return false
        }
        val next = prefs.getStringSet(KEY_BLOCKED_APPS, emptySet()).orEmpty().toMutableSet()
        next.add(candidate.toStorageString())
        prefs.edit().putStringSet(KEY_BLOCKED_APPS, next).apply()
        return true
    }

    @Synchronized
    fun removeBlockedApp(ruleId: String): Boolean {
        if (strictLockActive) return false
        val next = prefs.getStringSet(KEY_BLOCKED_APPS, emptySet()).orEmpty()
            .filterNot { raw ->
                com.htbm.shield.accessibility.BlockedAppRule.fromStorageString(raw)?.id == ruleId
            }
            .toSet()
        prefs.edit().putStringSet(KEY_BLOCKED_APPS, next).apply()
        return true
    }

    @Synchronized
    fun getBlockedDomains(): List<String> {
        return prefs.getStringSet(KEY_BLOCKED_DOMAINS, emptySet()).orEmpty().sorted()
    }

    @Synchronized
    fun addBlockedDomain(rawDomain: String): Boolean {
        val host = com.htbm.shield.vpn.AdultDomainFilter.normalizeCustomDomainInput(rawDomain)
        if (host.length < 4 || !host.contains('.')) return false
        val next = prefs.getStringSet(KEY_BLOCKED_DOMAINS, emptySet()).orEmpty().toMutableSet()
        if (!next.add(host)) return false
        prefs.edit().putStringSet(KEY_BLOCKED_DOMAINS, next).apply()
        return true
    }

    @Synchronized
    fun removeBlockedDomain(domain: String): Boolean {
        if (strictLockActive) return false
        val next = prefs.getStringSet(KEY_BLOCKED_DOMAINS, emptySet()).orEmpty().toMutableSet()
        val removed = next.remove(domain)
        if (removed) {
            prefs.edit().putStringSet(KEY_BLOCKED_DOMAINS, next).apply()
        }
        return removed
    }

    fun incrementBlockedCount() {
        blockedEventCount = blockedEventCount + 1
    }

    var motivationStatement: String
        get() {
            val stored = prefs.getString(KEY_MOTIVATION_STATEMENT, null)?.trim()
            if (!stored.isNullOrEmpty()) return stored
            return when (appLanguage.resolveCode()) {
                "ar" -> DEFAULT_MOTIVATION_TEXT_AR
                "en" -> DEFAULT_MOTIVATION_TEXT_EN
                else -> DEFAULT_MOTIVATION_TEXT
            }
        }
        set(value) = prefs.edit().putString(KEY_MOTIVATION_STATEMENT, value.trim()).apply()

    fun hasCustomMotivationStatement(): Boolean {
        val raw = prefs.getString(KEY_MOTIVATION_STATEMENT, null)?.trim().orEmpty()
        return raw.length >= PenaltyPolicyEngine.MIN_MOTIVATION_LENGTH
    }

    fun nextReminderIndex(category: ReminderCategory): Int {
        val key = KEY_REMINDER_INDEX_PREFIX + category.name
        val current = prefs.getInt(key, 0)
        prefs.edit().putInt(key, current + 1).apply()
        return current
    }

    fun currentPenaltyState(): BrowserPenaltyState {
        val rawList = prefs.getString(KEY_PENALTY_TIMESTAMPS, "").orEmpty()
        val parsedTimestamps = if (rawList.isBlank()) {
            emptyList()
        } else {
            rawList.split(',').mapNotNull { it.toLongOrNull() }
        }
        return BrowserPenaltyState(
            recentAttemptTimestamps = parsedTimestamps,
            browserLockUntilMillis = prefs.getLong(KEY_BROWSER_LOCK_UNTIL, 0L),
            dailyLockDateKey = prefs.getString(KEY_DAILY_LOCK_DATE, "") ?: "",
            dailyLockCount = prefs.getInt(KEY_DAILY_LOCK_COUNT, 0),
            mandatoryMotivationRequired = prefs.getBoolean(KEY_MANDATORY_MOTIVATION, false),
            motivationCompletions = prefs.getInt(KEY_MOTIVATION_COMPLETIONS, 0)
        )
    }

    private fun savePenaltyState(state: BrowserPenaltyState) {
        prefs.edit()
            .putString(KEY_PENALTY_TIMESTAMPS, state.recentAttemptTimestamps.joinToString(","))
            .putLong(KEY_BROWSER_LOCK_UNTIL, state.browserLockUntilMillis)
            .putString(KEY_DAILY_LOCK_DATE, state.dailyLockDateKey)
            .putInt(KEY_DAILY_LOCK_COUNT, state.dailyLockCount)
            .putBoolean(KEY_MANDATORY_MOTIVATION, state.mandatoryMotivationRequired)
            .putInt(KEY_MOTIVATION_COMPLETIONS, state.motivationCompletions)
            .apply()
    }

    @Synchronized
    fun recordAdultAttempt(nowMillis: Long = System.currentTimeMillis()): PenaltyTransitionResult {
        val result = PenaltyPolicyEngine.recordAdultAttempt(currentPenaltyState(), nowMillis)
        savePenaltyState(result.nextState)
        return result
    }

    @Synchronized
    fun submitMotivationRepetition(typedInput: String): Pair<BrowserPenaltyState, Boolean> {
        val result = PenaltyPolicyEngine.submitMotivationRepetition(
            current = currentPenaltyState(),
            expectedMotivation = motivationStatement,
            typedInput = typedInput
        )
        if (result.second) {
            savePenaltyState(result.first)
        }
        return result
    }

    companion object {
        private const val PREFS_NAME = "htbm_shield_prefs"
        private const val DEFAULT_COOLDOWN_MINUTES = 24 * 60
        private const val KEY_BLOCK_REELS_SHORTS = "block_reels_shorts"
        private const val KEY_BLOCK_IG_REELS = "block_ig_reels"
        private const val KEY_BLOCK_IG_EXPLORE = "block_ig_explore"
        private const val KEY_BLOCK_YT_SHORTS = "block_yt_shorts"
        private const val KEY_BLOCK_TIKTOK = "block_tiktok"
        private const val KEY_BLOCK_BROWSER_SHORTS = "block_browser_shorts"
        private const val KEY_BLOCK_STREAMING_SITES = "block_streaming_sites"
        private const val KEY_BLOCK_PLAY_STORE_INSTALLS = "block_play_store_installs"
        private const val KEY_BLOCKED_CHANNELS = "blocked_channels"
        private const val KEY_BLOCKED_APPS = "blocked_apps"
        private const val KEY_BLOCKED_DOMAINS = "blocked_domains"
        private const val KEY_BLOCK_ADULT = "block_adult"
        private const val KEY_ENFORCE_SAFESEARCH = "enforce_safesearch"
        private const val KEY_BLOCK_NSFW_SEARCH = "block_nsfw_search"
        private const val KEY_BLOCK_ALT_BROWSERS = "block_alt_browsers"
        private const val KEY_GRAYSCALE_SOCIAL = "grayscale_social"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_TERMS_CONSENT_ACCEPTED = "terms_consent_accepted"
        private const val KEY_APP_LANGUAGE = "app_language"
        private const val KEY_SETTINGS_GUARD = "settings_guard"
        private const val KEY_STRICT_LOCK = "strict_lock"
        private const val KEY_LOCK_MODE = "lock_mode"
        private const val KEY_COOLDOWN_MINUTES = "cooldown_minutes"
        private const val KEY_UNLOCK_REQUESTED_AT = "unlock_requested_at"
        private const val KEY_WITNESS_PIN_HASH = "witness_pin_hash"
        private const val KEY_WITNESS_PIN_SALT = "witness_pin_salt"
        private const val KEY_WITNESS_NAME = "witness_name"
        private const val KEY_BLOCKED_COUNT = "blocked_count"
        private const val KEY_REELS_BLOCKED_COUNT = "reels_blocked_count"
        private const val KEY_ADULT_BLOCKED_COUNT = "adult_blocked_count"
        private const val KEY_STREAK_START_MILLIS = "streak_start_millis"
        private const val KEY_PANIC_ENDS_AT = "panic_ends_at"
        private const val KEY_BEDTIME_ENABLED = "bedtime_enabled"
        private const val KEY_BEDTIME_START_MIN = "bedtime_start_min"
        private const val KEY_BEDTIME_END_MIN = "bedtime_end_min"
        private const val KEY_TRIGGER_PREFIX = "trigger_count_"
        private const val KEY_MOTIVATION_STATEMENT = "motivation_statement"
        private const val KEY_REMINDER_INDEX_PREFIX = "reminder_idx_"
        private const val KEY_PENALTY_TIMESTAMPS = "penalty_timestamps"
        private const val KEY_BROWSER_LOCK_UNTIL = "browser_lock_until"
        private const val KEY_DAILY_LOCK_DATE = "daily_lock_date"
        private const val KEY_DAILY_LOCK_COUNT = "daily_lock_count"
        private const val KEY_MANDATORY_MOTIVATION = "mandatory_motivation"
        private const val KEY_MOTIVATION_COMPLETIONS = "motivation_completions"
        const val DEFAULT_MOTIVATION_TEXT =
            "Rabbimin rizasi ve kendi gelecegim icin haramdan uzak durmaya soz veriyorum"
        const val DEFAULT_MOTIVATION_TEXT_EN =
            "I promise myself for Allah's sake to stay away from haram and guard my future"
        const val DEFAULT_MOTIVATION_TEXT_AR =
            "أعاهد الله على ترك الحرام وحفظ نفسي ومستقبلي"
    }
}
