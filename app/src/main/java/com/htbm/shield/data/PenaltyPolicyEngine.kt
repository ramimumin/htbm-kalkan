package com.htbm.shield.data

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Snapshot of escalating browser penalty state and mandatory 5x motivation writing challenge.
 */
data class BrowserPenaltyState(
    val recentAttemptTimestamps: List<Long> = emptyList(),
    val browserLockUntilMillis: Long = 0L,
    val dailyLockDateKey: String = "",
    val dailyLockCount: Int = 0,
    val mandatoryMotivationRequired: Boolean = false,
    val motivationCompletions: Int = 0
)

data class PenaltyTransitionResult(
    val nextState: BrowserPenaltyState,
    val attemptCounted: Boolean,
    val triggeredOneHourLock: Boolean,
    val triggeredMandatoryChallenge: Boolean
)

/**
 * Pure Kotlin state machine implementing the escalating +18 browser penalty:
 * - 3 distinct +18 attempts within 1 hour -> 1-hour full browser lock.
 * - 2 such 1-hour locks on the same local calendar day -> mandatory 5x typing of saved motivation text.
 */
object PenaltyPolicyEngine {

    const val ONE_HOUR_MILLIS = 60 * 60_000L
    const val ATTEMPT_DEBOUNCE_MILLIS = 5_000L
    const val ATTEMPTS_FOR_ONE_HOUR_LOCK = 3
    const val DAILY_LOCKS_FOR_MANDATORY_CHALLENGE = 2
    const val REQUIRED_MOTIVATION_REPETITIONS = 5
    const val MIN_MOTIVATION_LENGTH = 15

    private val DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE

    fun localDateKey(nowMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate().format(DATE_FORMATTER)
    }

    fun isBrowserLocked(state: BrowserPenaltyState, nowMillis: Long): Boolean {
        return state.mandatoryMotivationRequired || state.browserLockUntilMillis > nowMillis
    }

    fun remainingBrowserLockMillis(state: BrowserPenaltyState, nowMillis: Long): Long {
        return (state.browserLockUntilMillis - nowMillis).coerceAtLeast(0L)
    }

    fun recordAdultAttempt(
        current: BrowserPenaltyState,
        nowMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): PenaltyTransitionResult {
        val todayKey = localDateKey(nowMillis, zoneId)
        val normalizedDailyCount = if (current.dailyLockDateKey == todayKey) current.dailyLockCount else 0
        val prunedAttempts = current.recentAttemptTimestamps.filter { ts ->
            nowMillis - ts in 0 until ONE_HOUR_MILLIS
        }

        val lastAttempt = prunedAttempts.maxOrNull() ?: 0L
        if (lastAttempt > 0L && (nowMillis - lastAttempt) < ATTEMPT_DEBOUNCE_MILLIS) {
            return PenaltyTransitionResult(
                nextState = current.copy(
                    recentAttemptTimestamps = prunedAttempts,
                    dailyLockDateKey = todayKey,
                    dailyLockCount = normalizedDailyCount
                ),
                attemptCounted = false,
                triggeredOneHourLock = false,
                triggeredMandatoryChallenge = false
            )
        }

        // If already locked for 1 hour, don't stack extra locks while the current lock hasn't expired.
        if (current.browserLockUntilMillis > nowMillis || current.mandatoryMotivationRequired) {
            val updatedAttempts = (prunedAttempts + nowMillis).takeLast(10)
            return PenaltyTransitionResult(
                nextState = current.copy(
                    recentAttemptTimestamps = updatedAttempts,
                    dailyLockDateKey = todayKey,
                    dailyLockCount = normalizedDailyCount
                ),
                attemptCounted = true,
                triggeredOneHourLock = false,
                triggeredMandatoryChallenge = false
            )
        }

        val updatedAttempts = prunedAttempts + nowMillis
        if (updatedAttempts.size >= ATTEMPTS_FOR_ONE_HOUR_LOCK) {
            val nextDailyCount = normalizedDailyCount + 1
            val triggerMandatory = nextDailyCount >= DAILY_LOCKS_FOR_MANDATORY_CHALLENGE
            val nextState = current.copy(
                recentAttemptTimestamps = emptyList(),
                browserLockUntilMillis = nowMillis + ONE_HOUR_MILLIS,
                dailyLockDateKey = todayKey,
                dailyLockCount = nextDailyCount,
                mandatoryMotivationRequired = current.mandatoryMotivationRequired || triggerMandatory,
                motivationCompletions = if (triggerMandatory && !current.mandatoryMotivationRequired) 0 else current.motivationCompletions
            )
            return PenaltyTransitionResult(
                nextState = nextState,
                attemptCounted = true,
                triggeredOneHourLock = true,
                triggeredMandatoryChallenge = triggerMandatory
            )
        }

        return PenaltyTransitionResult(
            nextState = current.copy(
                recentAttemptTimestamps = updatedAttempts,
                dailyLockDateKey = todayKey,
                dailyLockCount = normalizedDailyCount
            ),
            attemptCounted = true,
            triggeredOneHourLock = false,
            triggeredMandatoryChallenge = false
        )
    }

    /**
     * Validates one repetition of the user's saved motivation statement (exact normalized whitespace match).
     * Unlocks [mandatoryMotivationRequired] only after [REQUIRED_MOTIVATION_REPETITIONS] completions.
     */
    fun submitMotivationRepetition(
        current: BrowserPenaltyState,
        expectedMotivation: String,
        typedInput: String
    ): Pair<BrowserPenaltyState, Boolean> {
        val expectedNorm = normalizeSentence(expectedMotivation)
        val typedNorm = normalizeSentence(typedInput)
        if (expectedNorm.isEmpty() || expectedNorm != typedNorm) {
            return current to false
        }

        val nextCount = current.motivationCompletions + 1
        return if (nextCount >= REQUIRED_MOTIVATION_REPETITIONS) {
            current.copy(
                mandatoryMotivationRequired = false,
                motivationCompletions = 0,
                browserLockUntilMillis = 0L
            ) to true
        } else {
            current.copy(motivationCompletions = nextCount) to true
        }
    }

    fun normalizeSentence(text: String): String {
        return text.trim().replace(Regex("\\s+"), " ")
    }
}
