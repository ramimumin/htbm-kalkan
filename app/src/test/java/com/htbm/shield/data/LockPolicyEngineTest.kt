package com.htbm.shield.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LockPolicyEngineTest {

    @Test
    fun `salted SHA-256 pin hashing verifies matching pin and rejects mismatch`() {
        val salt = LockPolicyEngine.generateSalt()
        val hash = LockPolicyEngine.hashPin("4829", salt)

        assertNotEquals("4829", hash)
        assertTrue(LockPolicyEngine.verifyPin("4829", salt, hash))
        assertFalse(LockPolicyEngine.verifyPin("0000", salt, hash))
        assertFalse(LockPolicyEngine.verifyPin("123", salt, hash))
    }

    @Test
    fun `cooldown mode blocks unlock until elapsed`() {
        val start = 1_000_000L
        val state = LockState(
            strictLockActive = true,
            lockMode = LockMode.COOLDOWN,
            cooldownMinutes = 15,
            unlockRequestedAtMillis = start,
            hasWitnessPin = false,
            witnessName = ""
        )

        val halfway = start + 5 * 60_000L
        assertEquals(10 * 60_000L, LockPolicyEngine.remainingCooldownMillis(state, halfway))
        assertFalse(LockPolicyEngine.canUnlock(state, null, null, null, halfway))

        val completed = start + 15 * 60_000L
        assertEquals(0L, LockPolicyEngine.remainingCooldownMillis(state, completed))
        assertTrue(LockPolicyEngine.canUnlock(state, null, null, null, completed))
    }

    @Test
    fun `both mode requires completed cooldown and valid witness pin`() {
        val salt = LockPolicyEngine.generateSalt()
        val hash = LockPolicyEngine.hashPin("9512", salt)
        val start = 5_000_000L
        val state = LockState(
            strictLockActive = true,
            lockMode = LockMode.BOTH,
            cooldownMinutes = 60,
            unlockRequestedAtMillis = start,
            hasWitnessPin = true,
            witnessName = "Abi"
        )

        // Right PIN before cooldown completes -> still blocked
        assertFalse(LockPolicyEngine.canUnlock(state, "9512", salt, hash, start + 30 * 60_000L))
        // Wrong PIN after cooldown completes -> still blocked
        assertFalse(LockPolicyEngine.canUnlock(state, "1111", salt, hash, start + 61 * 60_000L))
        // Right PIN after cooldown completes -> allowed
        assertTrue(LockPolicyEngine.canUnlock(state, "9512", salt, hash, start + 61 * 60_000L))
    }
}
