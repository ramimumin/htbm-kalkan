package com.htbm.shield.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneOffset

class PenaltyPolicyEngineTest {

    @Test
    fun `three attempts within one hour lock browser for one hour and debounce rapid hits`() {
        val base = 1_700_000_000_000L
        var state = BrowserPenaltyState()

        val r1 = PenaltyPolicyEngine.recordAdultAttempt(state, base, ZoneOffset.UTC)
        assertTrue(r1.attemptCounted)
        assertFalse(r1.triggeredOneHourLock)
        state = r1.nextState

        // Within 5-second debounce -> ignored so one page load doesn't count multiple times
        val rRapid = PenaltyPolicyEngine.recordAdultAttempt(state, base + 2_000L, ZoneOffset.UTC)
        assertFalse(rRapid.attemptCounted)
        state = rRapid.nextState

        val r2 = PenaltyPolicyEngine.recordAdultAttempt(state, base + 60_000L, ZoneOffset.UTC)
        assertTrue(r2.attemptCounted)
        assertFalse(r2.triggeredOneHourLock)
        state = r2.nextState

        val r3 = PenaltyPolicyEngine.recordAdultAttempt(state, base + 120_000L, ZoneOffset.UTC)
        assertTrue(r3.attemptCounted)
        assertTrue(r3.triggeredOneHourLock)
        assertFalse(r3.triggeredMandatoryChallenge)
        state = r3.nextState

        assertTrue(PenaltyPolicyEngine.isBrowserLocked(state, base + 121_000L))
        assertEquals(1, state.dailyLockCount)
    }

    @Test
    fun `second one-hour lock on same day triggers mandatory 5x motivation writing challenge`() {
        val base = 1_700_000_000_000L
        val firstLockEnd = base + PenaltyPolicyEngine.ONE_HOUR_MILLIS + 10_000L
        var state = BrowserPenaltyState(
            browserLockUntilMillis = 0L,
            dailyLockDateKey = PenaltyPolicyEngine.localDateKey(base, ZoneOffset.UTC),
            dailyLockCount = 1
        )

        state = PenaltyPolicyEngine.recordAdultAttempt(state, firstLockEnd, ZoneOffset.UTC).nextState
        state = PenaltyPolicyEngine.recordAdultAttempt(state, firstLockEnd + 10_000L, ZoneOffset.UTC).nextState
        val lock2 = PenaltyPolicyEngine.recordAdultAttempt(state, firstLockEnd + 20_000L, ZoneOffset.UTC)

        assertTrue(lock2.triggeredOneHourLock)
        assertTrue(lock2.triggeredMandatoryChallenge)
        state = lock2.nextState
        assertTrue(state.mandatoryMotivationRequired)

        val expected = "Rabbimin rizasi icin temiz kalacagim"
        // Wrong text is rejected
        val (afterWrong, acceptedWrong) = PenaltyPolicyEngine.submitMotivationRepetition(state, expected, "yanlis yazi")
        assertFalse(acceptedWrong)
        assertEquals(0, afterWrong.motivationCompletions)

        // Must type exact sentence 5 times to unlock
        for (step in 1..4) {
            val (next, ok) = PenaltyPolicyEngine.submitMotivationRepetition(state, expected, expected)
            assertTrue(ok)
            assertTrue(next.mandatoryMotivationRequired)
            assertEquals(step, next.motivationCompletions)
            state = next
        }

        val (finalState, okFinal) = PenaltyPolicyEngine.submitMotivationRepetition(state, expected, "  $expected  ")
        assertTrue(okFinal)
        assertFalse(finalState.mandatoryMotivationRequired)
        assertFalse(PenaltyPolicyEngine.isBrowserLocked(finalState, firstLockEnd + 30_000L))
    }
}
