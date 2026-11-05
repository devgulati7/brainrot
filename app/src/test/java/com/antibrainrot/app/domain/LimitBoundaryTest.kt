package com.antibrainrot.app.domain

import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.repository.DailyUsage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LimitBoundaryTest {

    @Test
    fun testBoundarySecondsEnforcement() {
        val limitMinutes = 45
        val limitSeconds = limitMinutes * 60L // 2700 seconds

        // 1 second before limit (44 min 59 sec = 2699s)
        val usageBefore = DailyUsage(
            platformId = PlatformId.YOUTUBE,
            usageSeconds = limitSeconds - 1,
            dailyLimitMinutes = limitMinutes,
            blockedCount = 0
        )
        assertFalse("Limit should not be reached at T - 1 second", usageBefore.isLimitReached)
        assertEquals(1, usageBefore.remainingMinutes)
        assertEquals(1L, usageBefore.remainingSeconds)
        assertTrue(usageBefore.progressFraction < 1.0f)

        // Exact limit boundary (45 min 0 sec = 2700s)
        val usageExact = DailyUsage(
            platformId = PlatformId.YOUTUBE,
            usageSeconds = limitSeconds,
            dailyLimitMinutes = limitMinutes,
            blockedCount = 0
        )
        assertTrue("Limit must be reached at exact boundary (T seconds)", usageExact.isLimitReached)
        assertEquals(0, usageExact.remainingMinutes)
        assertEquals(0L, usageExact.remainingSeconds)
        assertEquals(1.0f, usageExact.progressFraction, 0.0001f)

        // 1 second over limit (45 min 1 sec = 2701s)
        val usageAfter = DailyUsage(
            platformId = PlatformId.YOUTUBE,
            usageSeconds = limitSeconds + 1,
            dailyLimitMinutes = limitMinutes,
            blockedCount = 0
        )
        assertTrue("Limit must remain reached at T + 1 second", usageAfter.isLimitReached)
        assertEquals(0, usageAfter.remainingMinutes)
        assertEquals(0L, usageAfter.remainingSeconds)
        assertEquals(1.0f, usageAfter.progressFraction, 0.0001f)
    }

    @Test
    fun testSmoothProgressFractionAtMidpoint() {
        val limitMinutes = 60 // 3600s
        val midpointUsage = DailyUsage(
            platformId = PlatformId.INSTAGRAM,
            usageSeconds = 1800L, // 30 min exactly
            dailyLimitMinutes = limitMinutes,
            blockedCount = 0
        )

        assertEquals(0.5f, midpointUsage.progressFraction, 0.001f)
        assertEquals(30, midpointUsage.remainingMinutes)
        assertEquals(1800L, midpointUsage.remainingSeconds)
    }

    @Test
    fun testZeroLimitDisabledPlatformHandling() {
        val zeroLimitUsage = DailyUsage(
            platformId = PlatformId.FACEBOOK,
            usageSeconds = 120L,
            dailyLimitMinutes = 0,
            blockedCount = 0
        )

        assertFalse("Zero limit must not trigger limit reached state", zeroLimitUsage.isLimitReached)
        assertEquals(0f, zeroLimitUsage.progressFraction, 0.001f)
    }
}
