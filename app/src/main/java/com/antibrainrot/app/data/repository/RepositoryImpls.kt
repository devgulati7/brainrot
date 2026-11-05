package com.antibrainrot.app.data.repository

import android.content.Context
import com.antibrainrot.app.data.database.AntiBrainrotDatabase
import com.antibrainrot.app.data.database.entity.BlockedAttemptEntity
import com.antibrainrot.app.data.database.entity.FilterRuleEntity
import com.antibrainrot.app.data.database.entity.FocusSessionEntity
import com.antibrainrot.app.data.database.entity.PlatformConfigEntity
import com.antibrainrot.app.data.database.entity.UsageSessionEntity
import com.antibrainrot.app.data.system.AndroidNativeUsageProvider
import com.antibrainrot.app.data.system.NativeUsageProvider
import com.antibrainrot.app.data.system.SystemTimeProvider
import com.antibrainrot.app.data.system.TimeProvider
import com.antibrainrot.app.domain.model.BlockedAttempt
import com.antibrainrot.app.domain.model.FilterRule
import com.antibrainrot.app.domain.model.FilterRuleValidator
import com.antibrainrot.app.domain.model.FocusSession
import com.antibrainrot.app.domain.model.FocusSessionStatus
import com.antibrainrot.app.domain.model.PlatformConfig
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.model.PlatformMeta
import com.antibrainrot.app.domain.repository.DailyUsage
import com.antibrainrot.app.domain.repository.FilterRuleRepository
import com.antibrainrot.app.domain.repository.FocusRepository
import com.antibrainrot.app.domain.repository.PlatformRepository
import com.antibrainrot.app.domain.repository.UsageRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class PlatformRepositoryImpl(
    private val database: AntiBrainrotDatabase
) : PlatformRepository {

    override fun getAllConfigs(): Flow<List<PlatformConfig>> {
        return database.platformConfigDao().getAllConfigs().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getConfigFlow(platformId: PlatformId): Flow<PlatformConfig?> {
        return database.platformConfigDao().getConfigFlow(platformId.id).map { it?.toDomain() }
    }

    override suspend fun getConfig(platformId: PlatformId): PlatformConfig? {
        return database.platformConfigDao().getConfig(platformId.id)?.toDomain()
    }

    override suspend fun updateConfig(config: PlatformConfig) {
        val validatedLimit = config.dailyLimitMinutes.coerceIn(1, 1440)
        database.platformConfigDao().insertOrUpdate(
            PlatformConfigEntity.fromDomain(config.copy(dailyLimitMinutes = validatedLimit))
        )
    }

    override suspend fun setFilteringEnabled(platformId: PlatformId, enabled: Boolean) {
        val current = getConfig(platformId) ?: PlatformConfig(platformId = platformId)
        updateConfig(current.copy(filteringEnabled = enabled))
    }

    override suspend fun setDailyLimit(platformId: PlatformId, limitMinutes: Int) {
        val validatedMinutes = limitMinutes.coerceIn(1, 1440)
        val current = getConfig(platformId) ?: PlatformConfig(platformId = platformId)
        updateConfig(current.copy(dailyLimitMinutes = validatedMinutes))
    }
}

class FilterRuleRepositoryImpl(
    private val database: AntiBrainrotDatabase
) : FilterRuleRepository {

    override fun getActiveRules(platformId: PlatformId): Flow<List<FilterRule>> {
        return database.filterRuleDao().getActiveRulesForPlatform(platformId.id).map { list ->
            list.map { it.toDomain() }.filter { FilterRuleValidator.isValidRule(it) }
        }
    }

    override fun getAllRules(): Flow<List<FilterRule>> {
        return database.filterRuleDao().getAllRules().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun updateRule(rule: FilterRule) {
        val validation = FilterRuleValidator.validate(rule)
        require(validation is FilterRuleValidator.ValidationResult.Valid) {
            (validation as FilterRuleValidator.ValidationResult.Invalid).reason
        }
        database.filterRuleDao().updateRule(FilterRuleEntity.fromDomain(rule))
    }
}

class FocusRepositoryImpl(
    private val database: AntiBrainrotDatabase,
    private val timeProvider: TimeProvider = SystemTimeProvider()
) : FocusRepository {

    override fun getLatestSessionFlow(): Flow<FocusSession?> {
        return database.focusSessionDao().getLatestSessionFlow().map { it?.toDomain() }
    }

    override suspend fun reconcileExpiredSessions(): Int {
        val now = timeProvider.currentTimeMillis()
        return database.focusSessionDao().markExpiredSessionsCompleted(now)
    }

    override suspend fun getActiveSession(): FocusSession? {
        reconcileExpiredSessions()
        val entity = database.focusSessionDao().getActiveSession() ?: return null
        val domain = entity.toDomain()
        return if (domain.isCurrentlyActive) domain else {
            reconcileExpiredSessions()
            null
        }
    }

    override suspend fun startFocusSession(durationMinutes: Int): FocusSession {
        val validatedDuration = durationMinutes.coerceIn(1, 1440)
        // Prevent multiple simultaneous active sessions
        database.focusSessionDao().cancelAllActiveSessions()

        val now = timeProvider.currentTimeMillis()
        val endTime = now + (validatedDuration * 60 * 1000L)
        val entity = FocusSessionEntity(
            startTime = now,
            endTime = endTime,
            status = FocusSessionStatus.ACTIVE.name
        )
        val id = database.focusSessionDao().insertSession(entity)
        return entity.copy(id = id).toDomain()
    }

    override suspend fun endFocusSession(sessionId: Long) {
        // Specifically cancel the session by its exact ID and ACTIVE status
        database.focusSessionDao().cancelSessionById(sessionId)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class UsageRepositoryImpl(
    context: Context? = null,
    private val database: AntiBrainrotDatabase,
    private val timeProvider: TimeProvider = SystemTimeProvider(),
    nativeUsageProvider: NativeUsageProvider? = null
) : UsageRepository {

    private val nativeUsage: NativeUsageProvider = nativeUsageProvider
        ?: if (context != null) AndroidNativeUsageProvider(context)
        else object : NativeUsageProvider {
            override fun isAvailable(): Boolean = false
            override fun queryUsageSeconds(startOfDayMillis: Long, endOfDayMillis: Long): Map<PlatformId, Long> = emptyMap()
        }

    // Dynamic Flow tracking the start of day across midnight transitions
    private val dateBoundaryFlow: Flow<Long> = flow {
        var lastStartOfDay = timeProvider.getStartOfDayMillis()
        emit(lastStartOfDay)
        while (true) {
            delay(15_000L)
            val currentStartOfDay = timeProvider.getStartOfDayMillis()
            if (currentStartOfDay != lastStartOfDay) {
                lastStartOfDay = currentStartOfDay
                emit(currentStartOfDay)
            }
        }
    }

    // Periodic refresh trigger so Android UsageStats updates reactively while dashboard stays open
    private val refreshTickerFlow: Flow<Long> = flow {
        while (true) {
            emit(timeProvider.currentTimeMillis())
            delay(15_000L)
        }
    }

    override fun getDailyUsageFlow(): Flow<List<DailyUsage>> {
        return dateBoundaryFlow.flatMapLatest { startOfDay ->
            val usageSessionsFlow = database.usageSessionDao().getUsageSessionsSince(startOfDay)
            val configsFlow = database.platformConfigDao().getAllConfigs()
            val blockedAttemptsFlow = database.blockedAttemptDao().getAttemptsSince(startOfDay)

            combine(usageSessionsFlow, configsFlow, blockedAttemptsFlow, refreshTickerFlow) { sessions, configs, blocked, _ ->
                val configMap = configs.associate { it.platformId to it.dailyLimitMinutes }
                val blockedMap = blocked.groupBy { it.platformId }.mapValues { it.value.size }
                val localDurationMap = sessions.groupBy { it.platformId }
                    .mapValues { entry -> entry.value.sumOf { it.durationSeconds } }

                val now = timeProvider.currentTimeMillis()
                val nativeAppUsageMap = nativeUsage.queryUsageSeconds(startOfDay, now)

                PlatformId.values().map { platformId ->
                    val localSeconds = localDurationMap[platformId.id] ?: 0L
                    val nativeSeconds = nativeAppUsageMap[platformId] ?: 0L
                    val totalSeconds = localSeconds + nativeSeconds
                    val limit = configMap[platformId.id] ?: 45
                    val blockedCount = blockedMap[platformId.id] ?: 0

                    DailyUsage(
                        platformId = platformId,
                        usageSeconds = totalSeconds,
                        dailyLimitMinutes = limit,
                        blockedCount = blockedCount,
                        browserUsageSeconds = localSeconds,
                        nativeAppUsageSeconds = nativeSeconds
                    )
                }
            }
        }
    }

    override fun getPlatformUsageToday(platformId: PlatformId): Flow<Long> {
        // Derive platform usage from the unified getDailyUsageFlow for single-source consistency
        return getDailyUsageFlow().map { dailyUsageList ->
            dailyUsageList.firstOrNull { it.platformId == platformId }?.usageSeconds ?: 0L
        }
    }

    override fun getBlockedAttemptsToday(): Flow<Int> {
        return dateBoundaryFlow.flatMapLatest { startOfDay ->
            database.blockedAttemptDao().getAttemptCountSince(startOfDay)
        }
    }

    override fun getBlockedAttemptsList(): Flow<List<BlockedAttempt>> {
        return dateBoundaryFlow.flatMapLatest { startOfDay ->
            database.blockedAttemptDao().getAttemptsSince(startOfDay).map { list ->
                list.map { it.toDomain() }
            }
        }
    }

    override suspend fun recordUsageSession(
        platformId: PlatformId,
        startTime: Long,
        durationSeconds: Long
    ) {
        if (durationSeconds > 0) {
            database.usageSessionDao().insertSession(
                UsageSessionEntity(
                    platformId = platformId.id,
                    startTime = startTime,
                    durationSeconds = durationSeconds
                )
            )
        }
    }

    override suspend fun recordBlockedAttempt(platformId: PlatformId, reason: String) {
        database.blockedAttemptDao().insertAttempt(
            BlockedAttemptEntity(
                platformId = platformId.id,
                timestamp = timeProvider.currentTimeMillis(),
                reason = reason
            )
        )
    }

    override suspend fun clearUsageStatistics() {
        database.usageSessionDao().clearAll()
        database.blockedAttemptDao().clearAll()
        database.focusSessionDao().clearAll()
        // Authentication cookies are intentionally NOT touched here, preserving persistent logins.
    }
}
