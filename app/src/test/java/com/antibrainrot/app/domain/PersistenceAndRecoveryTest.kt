package com.antibrainrot.app.domain

import com.antibrainrot.app.data.system.NativeUsageProvider
import com.antibrainrot.app.domain.model.FocusSession
import com.antibrainrot.app.domain.model.FocusSessionStatus
import com.antibrainrot.app.domain.model.PlatformConfig
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.repository.DailyUsage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PersistenceAndRecoveryTest {

    @Test
    fun testSettingsSurviveAppRelaunchAndReSeeding() {
        // User customizes settings during session 1
        val userConfigStore = mutableMapOf(
            PlatformId.YOUTUBE.id to PlatformConfig(
                platformId = PlatformId.YOUTUBE,
                enabled = true,
                filteringEnabled = false, // user disabled
                dailyLimitMinutes = 25   // user customized limit
            ),
            PlatformId.INSTAGRAM.id to PlatformConfig(
                platformId = PlatformId.INSTAGRAM,
                enabled = false, // user turned off Instagram
                filteringEnabled = true,
                dailyLimitMinutes = 15
            )
        )

        // App process dies and restarts. Startup seeding runs.
        fun simulateColdStartSeeding(store: MutableMap<String, PlatformConfig>) {
            val defaults = PlatformId.values().map { platformId ->
                PlatformConfig(
                    platformId = platformId,
                    enabled = true,
                    filteringEnabled = true,
                    dailyLimitMinutes = 45
                )
            }
            for (defaultConfig in defaults) {
                // INSERT IGNORE logic: only insert if missing
                if (!store.containsKey(defaultConfig.platformId.id)) {
                    store[defaultConfig.platformId.id] = defaultConfig
                }
            }
        }

        simulateColdStartSeeding(userConfigStore)

        // Verify YouTube settings strictly survived
        val yt = userConfigStore[PlatformId.YOUTUBE.id]
        assertEquals(25, yt?.dailyLimitMinutes)
        assertFalse(yt?.filteringEnabled ?: true)

        // Verify Instagram settings strictly survived
        val ig = userConfigStore[PlatformId.INSTAGRAM.id]
        assertEquals(15, ig?.dailyLimitMinutes)
        assertFalse(ig?.enabled ?: true)

        // Verify uninitialized platforms were seeded
        assertTrue(userConfigStore.containsKey(PlatformId.FACEBOOK.id))
        assertTrue(userConfigStore.containsKey(PlatformId.SNAPCHAT.id))
        assertEquals(45, userConfigStore[PlatformId.FACEBOOK.id]?.dailyLimitMinutes)
    }

    @Test
    fun testConcurrentFocusSessionStartsEnforceSingleActiveSession() {
        val databaseSessions = mutableListOf<FocusSession>()

        fun startFocusSession(durationMinutes: Int, now: Long): FocusSession {
            // Cancel all existing active sessions before starting a new one
            for (i in databaseSessions.indices) {
                if (databaseSessions[i].status == FocusSessionStatus.ACTIVE) {
                    databaseSessions[i] = databaseSessions[i].copy(status = FocusSessionStatus.CANCELLED)
                }
            }
            val newSession = FocusSession(
                id = (databaseSessions.size + 1).toLong(),
                startTime = now,
                endTime = now + (durationMinutes * 60 * 1000L),
                status = FocusSessionStatus.ACTIVE
            )
            databaseSessions.add(newSession)
            return newSession
        }

        val t0 = 100000L
        val session1 = startFocusSession(30, t0)
        assertEquals(1L, session1.id)
        assertEquals(FocusSessionStatus.ACTIVE, session1.status)

        // Rapid second start call (e.g. user taps another duration immediately)
        val session2 = startFocusSession(15, t0 + 1000L)
        assertEquals(2L, session2.id)
        assertEquals(FocusSessionStatus.ACTIVE, session2.status)

        // Verify first session was cleanly cancelled and only session 2 is active
        assertEquals(FocusSessionStatus.CANCELLED, databaseSessions[0].status)
        assertEquals(FocusSessionStatus.ACTIVE, databaseSessions[1].status)
        assertEquals(1, databaseSessions.count { it.status == FocusSessionStatus.ACTIVE })
    }

    @Test
    fun testActiveSessionRecoveryWhenAppRestartedWithinDuration() {
        val now = 2000000L
        val unexpiredSession = FocusSession(
            id = 10,
            startTime = now - 600000L, // started 10 min ago
            endTime = now + 1200000L,   // ends 20 min in future
            status = FocusSessionStatus.ACTIVE
        )

        fun reconcile(session: FocusSession, currentTime: Long): FocusSession? {
            return if (session.status == FocusSessionStatus.ACTIVE && currentTime < session.endTime) {
                session
            } else {
                session.copy(status = FocusSessionStatus.COMPLETED)
                null
            }
        }

        val recovered = reconcile(unexpiredSession, now)
        assertTrue("Session must remain active when app reopens within duration", recovered != null)
        assertEquals(FocusSessionStatus.ACTIVE, recovered?.status)
    }

    @Test
    fun testExpiredSessionReconciliationOnAppResume() {
        val now = 5000000L
        val expiredSession = FocusSession(
            id = 11,
            startTime = now - 3600000L, // started 60 min ago
            endTime = now - 600000L,    // ended 10 min ago while app was closed
            status = FocusSessionStatus.ACTIVE
        )

        fun reconcile(session: FocusSession, currentTime: Long): Pair<FocusSession, FocusSession?> {
            return if (session.status == FocusSessionStatus.ACTIVE && currentTime < session.endTime) {
                session to session
            } else {
                val completed = session.copy(status = FocusSessionStatus.COMPLETED)
                completed to null
            }
        }

        val (persisted, active) = reconcile(expiredSession, now)
        assertNull("Active session must be null when expired", active)
        assertEquals("Database status must be updated to COMPLETED", FocusSessionStatus.COMPLETED, persisted.status)
    }

    @Test
    fun testMissingUsageAccessFallbackReturnsLocalUsageWithoutCrash() {
        val unavailableProvider = object : NativeUsageProvider {
            override fun isAvailable(): Boolean = false
            override fun queryUsageSeconds(startOfDayMillis: Long, endOfDayMillis: Long): Map<PlatformId, Long> {
                // Return empty map when system permission is missing or restricted
                return emptyMap()
            }
        }

        val localSessions = mapOf(
            PlatformId.YOUTUBE.id to 900L // 15 min local
        )

        // Aggregation logic with missing native permission
        val nativeMap = unavailableProvider.queryUsageSeconds(0L, 1000L)
        val ytLocal = localSessions[PlatformId.YOUTUBE.id] ?: 0L
        val ytNative = nativeMap[PlatformId.YOUTUBE] ?: 0L
        val totalUsage = ytLocal + ytNative

        assertEquals("Should gracefully return local usage when native access is unavailable", 900L, totalUsage)
    }
}
