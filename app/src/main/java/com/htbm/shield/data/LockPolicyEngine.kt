package com.htbm.shield.data

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/**
 * Immutable snapshot of the Witness-PIN strict lock configuration.
 */
data class LockState(
    val strictLockActive: Boolean,
    val hasWitnessPin: Boolean,
    val witnessName: String
)

/**
 * Pure Kotlin evaluator for salted SHA-256 Witness PIN hashing, verification,
 * unlock eligibility, and duration formatting.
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

    /**
     * Strict lock can only be unlocked when the trusted Witness PIN matches.
     */
    fun canUnlock(
        state: LockState,
        pinInput: String?,
        salt: String?,
        expectedHash: String?
    ): Boolean {
        if (!state.strictLockActive) return true
        return verifyPin(pinInput.orEmpty(), salt, expectedHash)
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
