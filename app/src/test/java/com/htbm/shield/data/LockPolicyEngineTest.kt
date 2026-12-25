package com.htbm.shield.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LockPolicyEngineTest {

    @Test
    fun `lock state reflects permanent strict lock flag cleanly`() {
        val unlocked = LockState(strictLockActive = false)
        val locked = LockState(strictLockActive = true)
        assertEquals(false, unlocked.strictLockActive)
        assertEquals(true, locked.strictLockActive)
    }

    @Test
    fun `formatDuration formats minutes and hours cleanly`() {
        assertEquals("05 dk 00 sn", LockPolicyEngine.formatDuration(5 * 60_000L))
        assertEquals("01 sa 00 dk 00 sn", LockPolicyEngine.formatDuration(60 * 60_000L))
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
