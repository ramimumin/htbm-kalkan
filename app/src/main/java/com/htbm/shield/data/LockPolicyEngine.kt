package com.htbm.shield.data

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/**
 * Defines how an active strict lock can be released.
 */
enum class LockMode {
    COOLDOWN,
    WITNESS_PIN,
    BOTH
}

/**
 * Immutable snapshot of the current lock configuration and unlock request state.
 */
data class LockState(
    val strictLockActive: Boolean,
    val lockMode: LockMode,
    val cooldownMinutes: Int,
    val unlockRequestedAtMillis: Long,
    val hasWitnessPin: Boolean,
    val witnessName: String
)

/**
 * Pure Kotlin evaluator for cooldown timing, salted SHA-256 witness PIN verification,
 * and unlock eligibility.
 */
object LockPolicyEngine {

    private const val MIN_PIN_LENGTH = 4

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$salt:$pin".toByteArray(Charsets.UTF_8)
        return Base64.getEncoder().encodeToString(digest.digest(input))
    }

    fun verifyPin(pin: String, salt: String?, expectedHash: String?): Boolean {
        if (pin.length < MIN_PIN_LENGTH || salt.isNullOrBlank() || expectedHash.isNullOrBlank()) {
            return false
        }
        val actualBytes = hashPin(pin, salt).toByteArray(Charsets.UTF_8)
        val expectedBytes = expectedHash.toByteArray(Charsets.UTF_8)
        return MessageDigest.isEqual(actualBytes, expectedBytes)
    }

    fun remainingCooldownMillis(state: LockState, nowMillis: Long): Long {
        if (!state.strictLockActive || state.unlockRequestedAtMillis <= 0L) return 0L
        val requiredMillis = state.cooldownMinutes.coerceAtLeast(1) * 60_000L
        val elapsed = (nowMillis - state.unlockRequestedAtMillis).coerceAtLeast(0L)
        return (requiredMillis - elapsed).coerceAtLeast(0L)
    }

    fun isCooldownSatisfied(state: LockState, nowMillis: Long): Boolean {
        if (!state.strictLockActive) return true
        if (state.unlockRequestedAtMillis <= 0L) return false
        return remainingCooldownMillis(state, nowMillis) == 0L
    }

    /**
     * Evaluates whether the active strict lock may be deactivated right now.
     */
    fun canUnlock(
        state: LockState,
        pinInput: String?,
        salt: String?,
        expectedHash: String?,
        nowMillis: Long
    ): Boolean {
        if (!state.strictLockActive) return true
        return when (state.lockMode) {
            LockMode.COOLDOWN -> isCooldownSatisfied(state, nowMillis)
            LockMode.WITNESS_PIN -> verifyPin(pinInput.orEmpty(), salt, expectedHash)
            LockMode.BOTH -> {
                isCooldownSatisfied(state, nowMillis) &&
                    verifyPin(pinInput.orEmpty(), salt, expectedHash)
            }
        }
    }

    fun formatDuration(millis: Long): String {
        val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            "%02d sa %02d dk %02d sn".format(hours, minutes, seconds)
        } else {
            "%02d dk %02d sn".format(minutes, seconds)
        }
    }
}
