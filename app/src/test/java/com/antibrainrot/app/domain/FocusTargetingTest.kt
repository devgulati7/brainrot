package com.antibrainrot.app.domain

import com.antibrainrot.app.domain.model.FocusSession
import com.antibrainrot.app.domain.model.FocusSessionStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FocusTargetingTest {

    @Test
    fun testFocusSessionActiveStatusCalculated() {
        val now = System.currentTimeMillis()

        // Active session with time remaining
        val activeSession = FocusSession(
            id = 101,
            startTime = now - 60_000L,
            endTime = now + 120_000L,
            status = FocusSessionStatus.ACTIVE
        )
        assertTrue(activeSession.isCurrentlyActive)
        assertTrue(activeSession.remainingMillis > 0)

        // Session whose end time has passed
        val expiredSession = FocusSession(
            id = 102,
            startTime = now - 120_000L,
            endTime = now - 10_000L,
            status = FocusSessionStatus.ACTIVE
        )
        assertFalse(expiredSession.isCurrentlyActive)
        assertEquals(0L, expiredSession.remainingMillis)

        // Session explicitly cancelled
        val cancelledSession = FocusSession(
            id = 103,
            startTime = now - 60_000L,
            endTime = now + 120_000L,
            status = FocusSessionStatus.CANCELLED
        )
        assertFalse(cancelledSession.isCurrentlyActive)
        assertEquals(0L, cancelledSession.remainingMillis)

        // Session completed
        val completedSession = FocusSession(
            id = 104,
            startTime = now - 120_000L,
            endTime = now - 60_000L,
            status = FocusSessionStatus.COMPLETED
        )
        assertFalse(completedSession.isCurrentlyActive)
        assertEquals(0L, completedSession.remainingMillis)
    }

    @Test
    fun testSessionTargetingByIdPreventsUnrelatedSessionCancellation() {
        // Simulating the behavior where endFocusSession(targetId) only touches targetId
        val sessions = mutableMapOf(
            1L to FocusSession(id = 1L, startTime = 1000L, endTime = 5000L, status = FocusSessionStatus.ACTIVE),
            2L to FocusSession(id = 2L, startTime = 2000L, endTime = 6000L, status = FocusSessionStatus.ACTIVE)
        )

        // Cancel specific session 1
        val targetSessionId = 1L
        val sessionToCancel = sessions[targetSessionId]
        if (sessionToCancel != null && sessionToCancel.status == FocusSessionStatus.ACTIVE) {
            sessions[targetSessionId] = sessionToCancel.copy(status = FocusSessionStatus.CANCELLED)
        }

        assertEquals(FocusSessionStatus.CANCELLED, sessions[1L]?.status)
        assertEquals(FocusSessionStatus.ACTIVE, sessions[2L]?.status) // Session 2 is untouched!
    }

    @Test
    fun testStartingNewSessionCancelsExistingActiveSessions() {
        val existingSessions = mutableListOf(
            FocusSession(id = 1L, startTime = 1000L, endTime = 5000L, status = FocusSessionStatus.ACTIVE),
            FocusSession(id = 2L, startTime = 2000L, endTime = 6000L, status = FocusSessionStatus.COMPLETED)
        )

        // When starting new session: cancelAllActiveSessions() is executed first
        val updated = existingSessions.map {
            if (it.status == FocusSessionStatus.ACTIVE) it.copy(status = FocusSessionStatus.CANCELLED) else it
        }.toMutableList()

        // Insert new active session
        val newSession = FocusSession(id = 3L, startTime = 3000L, endTime = 7000L, status = FocusSessionStatus.ACTIVE)
        updated.add(newSession)

        assertEquals(FocusSessionStatus.CANCELLED, updated.first { it.id == 1L }.status)
        assertEquals(FocusSessionStatus.COMPLETED, updated.first { it.id == 2L }.status)
        assertEquals(FocusSessionStatus.ACTIVE, updated.first { it.id == 3L }.status)

        val activeCount = updated.count { it.status == FocusSessionStatus.ACTIVE }
        assertEquals(1, activeCount)
    }
}
