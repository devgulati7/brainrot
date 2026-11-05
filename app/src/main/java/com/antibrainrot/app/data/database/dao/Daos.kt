package com.antibrainrot.app.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.antibrainrot.app.data.database.entity.BlockedAttemptEntity
import com.antibrainrot.app.data.database.entity.FilterRuleEntity
import com.antibrainrot.app.data.database.entity.FocusSessionEntity
import com.antibrainrot.app.data.database.entity.PlatformConfigEntity
import com.antibrainrot.app.data.database.entity.UsageSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlatformConfigDao {
    @Query("SELECT * FROM platform_configs")
    fun getAllConfigs(): Flow<List<PlatformConfigEntity>>

    @Query("SELECT * FROM platform_configs WHERE platformId = :platformId")
    suspend fun getConfig(platformId: String): PlatformConfigEntity?

    @Query("SELECT * FROM platform_configs WHERE platformId = :platformId")
    fun getConfigFlow(platformId: String): Flow<PlatformConfigEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(config: PlatformConfigEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(configs: List<PlatformConfigEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(configs: List<PlatformConfigEntity>): List<Long>
}

@Dao
interface FilterRuleDao {
    @Query("SELECT * FROM filter_rules WHERE platformId = :platformId AND enabled = 1")
    fun getActiveRulesForPlatform(platformId: String): Flow<List<FilterRuleEntity>>

    @Query("SELECT * FROM filter_rules")
    fun getAllRules(): Flow<List<FilterRuleEntity>>

    @Query("SELECT * FROM filter_rules WHERE ruleId = :ruleId")
    suspend fun getRuleById(ruleId: String): FilterRuleEntity?

    @Query("SELECT ruleId FROM filter_rules")
    suspend fun getAllRuleIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRules(rules: List<FilterRuleEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRulesIgnore(rules: List<FilterRuleEntity>): List<Long>

    @Update
    suspend fun updateRule(rule: FilterRuleEntity)
}

@Dao
interface FocusSessionDao {
    @Query("SELECT * FROM focus_sessions ORDER BY startTime DESC LIMIT 1")
    fun getLatestSessionFlow(): Flow<FocusSessionEntity?>

    @Query("SELECT * FROM focus_sessions WHERE status = 'ACTIVE' ORDER BY startTime DESC LIMIT 1")
    suspend fun getActiveSession(): FocusSessionEntity?

    @Query("SELECT * FROM focus_sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: Long): FocusSessionEntity?

    @Query("UPDATE focus_sessions SET status = 'CANCELLED' WHERE id = :sessionId AND status = 'ACTIVE'")
    suspend fun cancelSessionById(sessionId: Long): Int

    @Query("UPDATE focus_sessions SET status = 'CANCELLED' WHERE status = 'ACTIVE'")
    suspend fun cancelAllActiveSessions(): Int

    @Query("UPDATE focus_sessions SET status = 'COMPLETED' WHERE status = 'ACTIVE' AND endTime <= :currentTime")
    suspend fun markExpiredSessionsCompleted(currentTime: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: FocusSessionEntity): Long

    @Update
    suspend fun updateSession(session: FocusSessionEntity)

    @Query("SELECT * FROM focus_sessions WHERE startTime >= :sinceTimestamp ORDER BY startTime DESC")
    fun getSessionsSince(sinceTimestamp: Long): Flow<List<FocusSessionEntity>>

    @Query("DELETE FROM focus_sessions")
    suspend fun clearAll()
}

@Dao
interface UsageSessionDao {
    @Query("SELECT * FROM usage_sessions WHERE startTime >= :sinceTimestamp")
    fun getUsageSessionsSince(sinceTimestamp: Long): Flow<List<UsageSessionEntity>>

    @Query("SELECT * FROM usage_sessions WHERE platformId = :platformId AND startTime >= :sinceTimestamp")
    fun getPlatformUsageSince(platformId: String, sinceTimestamp: Long): Flow<List<UsageSessionEntity>>

    @Insert
    suspend fun insertSession(session: UsageSessionEntity): Long

    @Query("DELETE FROM usage_sessions")
    suspend fun clearAll()
}

@Dao
interface BlockedAttemptDao {
    @Query("SELECT * FROM blocked_attempts WHERE timestamp >= :sinceTimestamp ORDER BY timestamp DESC")
    fun getAttemptsSince(sinceTimestamp: Long): Flow<List<BlockedAttemptEntity>>

    @Query("SELECT COUNT(*) FROM blocked_attempts WHERE timestamp >= :sinceTimestamp")
    fun getAttemptCountSince(sinceTimestamp: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM blocked_attempts WHERE platformId = :platformId AND timestamp >= :sinceTimestamp")
    fun getPlatformAttemptCountSince(platformId: String, sinceTimestamp: Long): Flow<Int>

    @Insert
    suspend fun insertAttempt(attempt: BlockedAttemptEntity): Long

    @Query("DELETE FROM blocked_attempts")
    suspend fun clearAll()
}
