package com.htbm.shield.data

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
    fun `active strict lock unlocks only with valid witness pin`() {
        val salt = LockPolicyEngine.generateSalt()
        val hash = LockPolicyEngine.hashPin("9512", salt)
        val state = LockState(
            strictLockActive = true,
            hasWitnessPin = true,
            witnessName = "Abi"
        )

        assertFalse(LockPolicyEngine.canUnlock(state, null, salt, hash))
        assertFalse(LockPolicyEngine.canUnlock(state, "1111", salt, hash))
        assertFalse(LockPolicyEngine.canUnlock(state, "9512", null, hash))
        assertTrue(LockPolicyEngine.canUnlock(state, "9512", salt, hash))
    }

    @Test
    fun `inactive strict lock allows unlock without pin`() {
        val inactive = LockState(
            strictLockActive = false,
            hasWitnessPin = false,
            witnessName = ""
        )
        assertTrue(LockPolicyEngine.canUnlock(inactive, null, null, null))
    }

    @Test
    fun `all help topics provide non-blank Turkish English and Arabic explanations`() {
        HelpTopic.entries.forEach { topic ->
            listOf("tr", "en", "ar").forEach { lang ->
                val resolved = topic.resolve(lang)
                assertTrue(resolved.title.isNotBlank())
                assertTrue(resolved.body.isNotBlank())
            }
        }
    }
}
