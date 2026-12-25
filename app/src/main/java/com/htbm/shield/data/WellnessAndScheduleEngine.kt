package com.htbm.shield.data

/**
 * Represents a daily bedtime strict-lock schedule using 24-hour clock minutes from midnight.
 */
data class BedtimeSchedule(
    val enabled: Boolean = true,
    val startMinuteOfDay: Int = 23 * 60,
    val endMinuteOfDay: Int = 6 * 60
) {
    fun formatWindow(): String = "${formatClock(startMinuteOfDay)} – ${formatClock(endMinuteOfDay)}"

    companion object {
        fun formatClock(minuteOfDay: Int): String {
            val normalized = ((minuteOfDay % 1440) + 1440) % 1440
            return "%02d:%02d".format(normalized / 60, normalized % 60)
        }
    }
}

/**
 * Evaluates whether the current local time falls within the configured bedtime lock window.
 */
object BedtimeLockEvaluator {

    fun isInsideWindow(schedule: BedtimeSchedule, minuteOfDay: Int): Boolean {
        if (!schedule.enabled) return false
        val current = ((minuteOfDay % 1440) + 1440) % 1440
        val start = ((schedule.startMinuteOfDay % 1440) + 1440) % 1440
        val end = ((schedule.endMinuteOfDay % 1440) + 1440) % 1440

        if (start == end) return false
        return if (start < end) {
            current in start until end
        } else {
            // Overnight window wrapping across midnight (e.g. 23:00 -> 06:00).
            current >= start || current < end
        }
    }
}

/**
 * Common emotional or situational triggers recorded during tough urge moments.
 */
enum class UrgeTrigger(val labelTr: String) {
    STRESS("Stres / Kaygı"),
    BOREDOM("Can Sıkıntısı"),
    LONELINESS("Yalnızlık"),
    LATE_NIGHT("Gece Geç Saat")
}

/**
 * Computes clean-day streaks, recovery milestones, panic-mode timing, and estimated time saved.
 */
object WellnessTracker {

    private const val MILLIS_PER_DAY = 86_400_000L
    private const val ESTIMATED_MINUTES_PER_REELS_BLOCK = 12
    private const val ESTIMATED_MINUTES_PER_ADULT_BLOCK = 20

    val HIGH_RISK_PACKAGES: Set<String> = setOf(
        "com.instagram.android",
        "com.google.android.youtube",
        "com.zhiliaoapp.musically",
        "com.ss.android.ugc.trill",
        "com.zhiliaoapp.musically.go",
        "com.twitter.android",
        "com.reddit.frontpage",
        "org.telegram.messenger",
        "org.telegram.messenger.web",
        "com.android.chrome",
        "com.sec.android.app.sbrowser",
        "org.mozilla.firefox",
        "com.brave.browser",
        "com.microsoft.emmx",
        "com.opera.browser"
    )

    fun cleanDays(streakStartMillis: Long, nowMillis: Long): Int {
        if (streakStartMillis <= 0L || nowMillis <= streakStartMillis) return 0
        return ((nowMillis - streakStartMillis) / MILLIS_PER_DAY).toInt()
    }

    fun milestoneTitle(cleanDays: Int): String {
        return when {
            cleanDays >= 90 -> "90+ Gün: Tam Özgürlük ve Yeni Yaşam"
            cleanDays >= 30 -> "30+ Gün: Zihin Berraklaşıyor"
            cleanDays >= 21 -> "21+ Gün: Yeni Alışkanlık Oturdu"
            cleanDays >= 7 -> "7+ Gün: Dopamin Dengeleniyor"
            cleanDays >= 3 -> "3+ Gün: İlk Zorlu Dalgayı Aştın"
            cleanDays >= 1 -> "1+ Gün: Güçlü Başlangıç"
            else -> "İlk Gün: Kararlılık Adımı"
        }
    }

    fun estimatedSavedMinutes(reelsBlockedCount: Int, adultBlockedCount: Int): Int {
        val reelsSaved = reelsBlockedCount.coerceAtLeast(0) * ESTIMATED_MINUTES_PER_REELS_BLOCK
        val adultSaved = adultBlockedCount.coerceAtLeast(0) * ESTIMATED_MINUTES_PER_ADULT_BLOCK
        return reelsSaved + adultSaved
    }

    fun formatSavedTime(totalMinutes: Int): String {
        val safe = totalMinutes.coerceAtLeast(0)
        val hours = safe / 60
        val mins = safe % 60
        return if (hours > 0) "${hours} sa ${mins} dk" else "${mins} dk"
    }

    fun isPanicActive(panicEndsAtMillis: Long, nowMillis: Long): Boolean {
        return panicEndsAtMillis > nowMillis
    }

    fun remainingPanicMillis(panicEndsAtMillis: Long, nowMillis: Long): Long {
        return (panicEndsAtMillis - nowMillis).coerceAtLeast(0L)
    }
}
