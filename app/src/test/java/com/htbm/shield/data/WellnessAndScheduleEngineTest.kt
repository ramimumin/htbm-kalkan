package com.htbm.shield.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WellnessAndScheduleEngineTest {

    @Test
    fun `overnight bedtime schedule handles midnight wrap and boundary minutes`() {
        val schedule = BedtimeSchedule(
            enabled = true,
            startMinuteOfDay = 23 * 60,
            endMinuteOfDay = 6 * 60
        )

        assertTrue(BedtimeLockEvaluator.isInsideWindow(schedule, 23 * 60))
        assertTrue(BedtimeLockEvaluator.isInsideWindow(schedule, 2 * 60 + 15))
        assertFalse(BedtimeLockEvaluator.isInsideWindow(schedule, 6 * 60))
        assertFalse(BedtimeLockEvaluator.isInsideWindow(schedule, 15 * 60))
        assertFalse(BedtimeLockEvaluator.isInsideWindow(schedule.copy(enabled = false), 23 * 60 + 30))
    }

    @Test
    fun `wellness tracker computes clean days, milestones, and estimated saved time`() {
        val dayMs = 86_400_000L
        val start = 1_000_000L

        assertEquals(0, WellnessTracker.cleanDays(start, start + dayMs / 2))
        assertEquals(7, WellnessTracker.cleanDays(start, start + 7 * dayMs))
        assertTrue(WellnessTracker.milestoneTitle(7).contains("Dopamin"))

        val savedMins = WellnessTracker.estimatedSavedMinutes(reelsBlockedCount = 5, adultBlockedCount = 1)
        assertEquals(80, savedMins)
        assertEquals("1 sa 20 dk", WellnessTracker.formatSavedTime(savedMins))
    }

    @Test
    fun `panic mode tracks remaining time until expiry`() {
        val now = 10_000_000L
        val endsAt = now + 600_000L

        assertTrue(WellnessTracker.isPanicActive(endsAt, now + 1000L))
        assertEquals(599_000L, WellnessTracker.remainingPanicMillis(endsAt, now + 1000L))
        assertFalse(WellnessTracker.isPanicActive(endsAt, endsAt))
        assertEquals(0L, WellnessTracker.remainingPanicMillis(endsAt, endsAt + 5000L))
    }
}
