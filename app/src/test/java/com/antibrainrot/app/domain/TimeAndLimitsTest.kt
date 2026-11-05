package com.antibrainrot.app.domain

import com.antibrainrot.app.data.system.SystemTimeProvider
import com.antibrainrot.app.data.system.TimeProvider
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.repository.DailyUsage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class TimeAndLimitsTest {

    class FakeTimeProvider(
        private var fixedTime: Long = 1700000000000L // arbitrary fixed timestamp
    ) : TimeProvider {
        override fun currentTimeMillis(): Long = fixedTime

        override fun getStartOfDayMillis(now: Long): Long {
            val cal = Calendar.getInstance().apply {
                timeInMillis = now
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return cal.timeInMillis
        }

        fun advanceHours(hours: Int) {
            fixedTime += (hours * 3600 * 1000L)
        }

        fun advanceDays(days: Int) {
            fixedTime += (days * 24 * 3600 * 1000L)
        }
    }

    @Test
    fun testStartOfDayComputation() {
        val timeProvider = SystemTimeProvider()
        val now = System.currentTimeMillis()
        val startOfDay = timeProvider.getStartOfDayMillis(now)

        assertTrue("Start of day must be before or equal to current time", startOfDay <= now)
        assertTrue("Difference between now and start of day must be less than 24 hours", (now - startOfDay) < 86_400_000L)
    }

    @Test
    fun testMidnightRolloverRecalculatesStartOfDay() {
        val fakeTime = FakeTimeProvider()
        val day1Start = fakeTime.getStartOfDayMillis(fakeTime.currentTimeMillis())

        // Advance past midnight
        fakeTime.advanceHours(26)
        val day2Start = fakeTime.getStartOfDayMillis(fakeTime.currentTimeMillis())

        assertNotEquals("Start of day must change after rolling past midnight", day1Start, day2Start)
        assertTrue("New start of day must be greater than previous day's start", day2Start > day1Start)
    }

    @Test
    fun testDailyUsageProgressAndRemainingCalculation() {
        val usage = DailyUsage(
            platformId = PlatformId.YOUTUBE,
            usageSeconds = 1800L, // 30 minutes
            dailyLimitMinutes = 45,
            blockedCount = 3
        )

        assertEquals(30, usage.usageMinutes)
        assertEquals(15, usage.remainingMinutes)
        assertEquals(30f / 45f, usage.progressFraction, 0.001f)
    }

    @Test
    fun testDailyUsageExceededLimitsClampGracefully() {
        val usageOverLimit = DailyUsage(
            platformId = PlatformId.INSTAGRAM,
            usageSeconds = 3600L, // 60 minutes
            dailyLimitMinutes = 45,
            blockedCount = 5
        )

        assertEquals(60, usageOverLimit.usageMinutes)
        assertEquals(0, usageOverLimit.remainingMinutes) // does not go negative
        assertEquals(1.0f, usageOverLimit.progressFraction, 0.001f) // clamped to 1.0
    }

    @Test
    fun testDailyLimitBoundaryCoercion() {
        // Daily limits must be positive and within reasonable 24hr bounds (1..1440 min)
        val negativeLimit = -20
        val clampedNegative = negativeLimit.coerceIn(1, 1440)
        assertEquals(1, clampedNegative)

        val zeroLimit = 0
        val clampedZero = zeroLimit.coerceIn(1, 1440)
        assertEquals(1, clampedZero)

        val excessiveLimit = 999999
        val clampedExcessive = excessiveLimit.coerceIn(1, 1440)
        assertEquals(1440, clampedExcessive)

        val validLimit = 60
        val clampedValid = validLimit.coerceIn(1, 1440)
        assertEquals(60, clampedValid)
    }
}
