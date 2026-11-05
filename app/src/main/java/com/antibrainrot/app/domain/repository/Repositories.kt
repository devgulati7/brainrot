package com.antibrainrot.app.domain.repository

import com.antibrainrot.app.domain.model.BlockedAttempt
import com.antibrainrot.app.domain.model.FilterRule
import com.antibrainrot.app.domain.model.FocusSession
import com.antibrainrot.app.domain.model.PlatformConfig
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.model.UsageSession
import kotlinx.coroutines.flow.Flow

data class DailyUsage(
    val platformId: PlatformId,
    val usageSeconds: Long,
    val dailyLimitMinutes: Int,
    val blockedCount: Int,
    val browserUsageSeconds: Long = 0L,
    val nativeAppUsageSeconds: Long = 0L
) {
    val usageMinutes: Int
        get() = (usageSeconds / 60).toInt()

    val remainingSeconds: Long
        get() = ((dailyLimitMinutes * 60L) - usageSeconds).coerceAtLeast(0L)

    val remainingMinutes: Int
        get() = ((remainingSeconds + 59L) / 60L).toInt()

    val isLimitReached: Boolean
        get() = dailyLimitMinutes > 0 && usageSeconds >= (dailyLimitMinutes * 60L)

    val progressFraction: Float
        get() = if (dailyLimitMinutes > 0) (usageSeconds.toFloat() / (dailyLimitMinutes * 60f)).coerceIn(0f, 1f) else 0f
}

interface PlatformRepository {
    fun getAllConfigs(): Flow<List<PlatformConfig>>
    fun getConfigFlow(platformId: PlatformId): Flow<PlatformConfig?>
    suspend fun getConfig(platformId: PlatformId): PlatformConfig?
    suspend fun updateConfig(config: PlatformConfig)
    suspend fun setFilteringEnabled(platformId: PlatformId, enabled: Boolean)
    suspend fun setDailyLimit(platformId: PlatformId, limitMinutes: Int)
}

interface FilterRuleRepository {
    fun getActiveRules(platformId: PlatformId): Flow<List<FilterRule>>
    fun getAllRules(): Flow<List<FilterRule>>
    suspend fun updateRule(rule: FilterRule)
}

interface FocusRepository {
    fun getLatestSessionFlow(): Flow<FocusSession?>
    suspend fun getActiveSession(): FocusSession?
    suspend fun startFocusSession(durationMinutes: Int): FocusSession
    suspend fun endFocusSession(sessionId: Long)
    suspend fun reconcileExpiredSessions(): Int = 0
}

interface UsageRepository {
    fun getDailyUsageFlow(): Flow<List<DailyUsage>>
    fun getPlatformUsageToday(platformId: PlatformId): Flow<Long>
    fun getBlockedAttemptsToday(): Flow<Int>
    fun getBlockedAttemptsList(): Flow<List<BlockedAttempt>>
    suspend fun recordUsageSession(platformId: PlatformId, startTime: Long, durationSeconds: Long)
    suspend fun recordBlockedAttempt(platformId: PlatformId, reason: String)
    suspend fun clearUsageStatistics()
}
