package com.antibrainrot.app.domain

import com.antibrainrot.app.domain.model.FocusSession
import com.antibrainrot.app.domain.model.FocusSessionStatus
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.repository.DailyUsage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainModelTest {

    @Test
    fun testDailyUsageCalculations() {
        val usage = DailyUsage(
            platformId = PlatformId.YOUTUBE,
            usageSeconds = 1800L, // 30 mins
            dailyLimitMinutes = 45,
            blockedCount = 5
        )

        assertEquals(30, usage.usageMinutes)
        assertEquals(15, usage.remainingMinutes)
        assertEquals(30f / 45f, usage.progressFraction, 0.001f)

        val exceededUsage = DailyUsage(
            platformId = PlatformId.INSTAGRAM,
            usageSeconds = 3600L, // 60 mins
            dailyLimitMinutes = 45,
            blockedCount = 12
        )

        assertEquals(60, exceededUsage.usageMinutes)
        assertEquals(0, exceededUsage.remainingMinutes)
        assertEquals(1.0f, exceededUsage.progressFraction, 0.001f)
    }

    @Test
    fun testFocusSessionStatus() {
        val now = System.currentTimeMillis()
        val activeSession = FocusSession(
            id = 1,
            startTime = now - 5000,
            endTime = now + 60000,
            status = FocusSessionStatus.ACTIVE
        )
        assertTrue(activeSession.isCurrentlyActive)
        assertTrue(activeSession.remainingMillis > 0)

        val expiredSession = FocusSession(
            id = 2,
            startTime = now - 60000,
            endTime = now - 1000,
            status = FocusSessionStatus.ACTIVE
        )
        assertFalse(expiredSession.isCurrentlyActive)
        assertEquals(0L, expiredSession.remainingMillis)

        val cancelledSession = FocusSession(
            id = 3,
            startTime = now - 5000,
            endTime = now + 60000,
            status = FocusSessionStatus.CANCELLED
        )
        assertFalse(cancelledSession.isCurrentlyActive)
    }
}
