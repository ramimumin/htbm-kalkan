package com.htbm.shield.data

/**
 * Immutable snapshot of the permanent strict-lock status.
 */
data class LockState(
    val strictLockActive: Boolean
)

/**
 * Shared duration formatter and lock status helpers.
 */
object LockPolicyEngine {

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
