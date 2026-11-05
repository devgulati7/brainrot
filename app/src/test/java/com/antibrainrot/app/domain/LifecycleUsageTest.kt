package com.antibrainrot.app.domain

import com.antibrainrot.app.domain.model.PlatformId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LifecycleUsageTest {

    class SessionRecorder {
        var isSessionActive: Boolean = false
        var activeStartTime: Long = 0L
        val recordedSessions = mutableListOf<Long>() // durationSeconds

        fun onPageInteractive(now: Long) {
            if (!isSessionActive) {
                isSessionActive = true
                activeStartTime = now
            }
        }

        fun onSessionResumed(now: Long, isPageLoaded: Boolean) {
            if (!isSessionActive && isPageLoaded) {
                isSessionActive = true
                activeStartTime = now
            }
        }

        fun onSessionPaused(now: Long) {
            if (!isSessionActive || activeStartTime == 0L) return
            val durationSeconds = (now - activeStartTime) / 1000L
            isSessionActive = false
            activeStartTime = 0L

            if (durationSeconds > 0) {
                recordedSessions.add(durationSeconds)
            }
        }
    }

    @Test
    fun testTimeBeforePageInteractiveIsNotCounted() {
        val recorder = SessionRecorder()
        var virtualTime = 1000000L

        // ViewModel initialized, page loading for 5 seconds
        virtualTime += 5000L
        // Page finishes loading and becomes interactive
        recorder.onPageInteractive(virtualTime)

        // User browses for 30 seconds
        virtualTime += 30000L
        recorder.onSessionPaused(virtualTime)

        assertEquals("Should only record the 30 active seconds, not loading time", 1, recorder.recordedSessions.size)
        assertEquals(30L, recorder.recordedSessions[0])
    }

    @Test
    fun testRepeatedSessionPausedCallsDoNotDoubleCount() {
        val recorder = SessionRecorder()
        var virtualTime = 1000000L

        recorder.onPageInteractive(virtualTime)
        virtualTime += 20000L // 20s active

        // Simulate BackHandler -> onDispose -> onCleared triple trigger
        recorder.onSessionPaused(virtualTime)
        recorder.onSessionPaused(virtualTime)
        recorder.onSessionPaused(virtualTime)

        assertEquals("Session must only be recorded once despite multiple pause/end calls", 1, recorder.recordedSessions.size)
        assertEquals(20L, recorder.recordedSessions[0])
    }

    @Test
    fun testBackgroundTimeIsNotCounted() {
        val recorder = SessionRecorder()
        var virtualTime = 1000000L

        // 1. User browses for 15 seconds
        recorder.onPageInteractive(virtualTime)
        virtualTime += 15000L
        // App is backgrounded (ON_PAUSE)
        recorder.onSessionPaused(virtualTime)

        // 2. App stays in background for 3 hours (10,800,000 ms)
        virtualTime += 10800000L

        // 3. User resumes app (ON_RESUME) and browses for another 10 seconds
        recorder.onSessionResumed(virtualTime, isPageLoaded = true)
        virtualTime += 10000L
        recorder.onSessionPaused(virtualTime)

        assertEquals(2, recorder.recordedSessions.size)
        assertEquals(15L, recorder.recordedSessions[0])
        assertEquals(10L, recorder.recordedSessions[1])
        val totalRecorded = recorder.recordedSessions.sum()
        assertEquals("Background time must not be counted in total usage", 25L, totalRecorded)
    }
}
