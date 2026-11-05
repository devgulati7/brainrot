package com.antibrainrot.app.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.antibrainrot.app.domain.model.FilterRule
import com.antibrainrot.app.domain.model.FocusSession
import com.antibrainrot.app.domain.model.FocusSessionStatus
import com.antibrainrot.app.domain.model.PlatformConfig
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.model.RuleType
import com.antibrainrot.app.domain.model.UsageSession
import com.antibrainrot.app.domain.model.BlockedAttempt

@Entity(tableName = "platform_configs")
data class PlatformConfigEntity(
    @PrimaryKey val platformId: String,
    val enabled: Boolean,
    val filteringEnabled: Boolean,
    val dailyLimitMinutes: Int,
    val lastBlockedTimestamp: Long = 0L
) {
    fun toDomain(): PlatformConfig = PlatformConfig(
        platformId = PlatformId.fromId(platformId) ?: PlatformId.YOUTUBE,
        enabled = enabled,
        filteringEnabled = filteringEnabled,
        dailyLimitMinutes = dailyLimitMinutes,
        lastBlockedTimestamp = lastBlockedTimestamp
    )

    companion object {
        fun fromDomain(model: PlatformConfig): PlatformConfigEntity = PlatformConfigEntity(
            platformId = model.platformId.id,
            enabled = model.enabled,
            filteringEnabled = model.filteringEnabled,
            dailyLimitMinutes = model.dailyLimitMinutes,
            lastBlockedTimestamp = model.lastBlockedTimestamp
        )
    }
}

@Entity(tableName = "filter_rules")
data class FilterRuleEntity(
    @PrimaryKey val ruleId: String,
    val platformId: String,
    val ruleType: String,
    val ruleValue: String,
    val enabled: Boolean,
    val version: Int,
    val description: String
) {
    fun toDomain(): FilterRule = FilterRule(
        ruleId = ruleId,
        platformId = PlatformId.fromId(platformId) ?: PlatformId.YOUTUBE,
        ruleType = try { RuleType.valueOf(ruleType) } catch (e: Exception) { RuleType.DOM_SELECTOR },
        ruleValue = ruleValue,
        enabled = enabled,
        version = version,
        description = description
    )

    companion object {
        fun fromDomain(model: FilterRule): FilterRuleEntity = FilterRuleEntity(
            ruleId = model.ruleId,
            platformId = model.platformId.id,
            ruleType = model.ruleType.name,
            ruleValue = model.ruleValue,
            enabled = model.enabled,
            version = model.version,
            description = model.description
        )
    }
}

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTime: Long,
    val endTime: Long,
    val status: String
) {
    fun toDomain(): FocusSession = FocusSession(
        id = id,
        startTime = startTime,
        endTime = endTime,
        status = try { FocusSessionStatus.valueOf(status) } catch (e: Exception) { FocusSessionStatus.COMPLETED }
    )

    companion object {
        fun fromDomain(model: FocusSession): FocusSessionEntity = FocusSessionEntity(
            id = model.id,
            startTime = model.startTime,
            endTime = model.endTime,
            status = model.status.name
        )
    }
}

@Entity(tableName = "usage_sessions")
data class UsageSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val platformId: String,
    val startTime: Long,
    val durationSeconds: Long,
    val isBrowserSession: Boolean = true
) {
    fun toDomain(): UsageSession = UsageSession(
        id = id,
        platformId = PlatformId.fromId(platformId) ?: PlatformId.YOUTUBE,
        startTime = startTime,
        durationSeconds = durationSeconds,
        isBrowserSession = isBrowserSession
    )

    companion object {
        fun fromDomain(model: UsageSession): UsageSessionEntity = UsageSessionEntity(
            id = model.id,
            platformId = model.platformId.id,
            startTime = model.startTime,
            durationSeconds = model.durationSeconds,
            isBrowserSession = model.isBrowserSession
        )
    }
}

@Entity(tableName = "blocked_attempts")
data class BlockedAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val platformId: String,
    val timestamp: Long,
    val reason: String
) {
    fun toDomain(): BlockedAttempt = BlockedAttempt(
        id = id,
        platformId = PlatformId.fromId(platformId) ?: PlatformId.YOUTUBE,
        timestamp = timestamp,
        reason = reason
    )

    companion object {
        fun fromDomain(model: BlockedAttempt): BlockedAttemptEntity = BlockedAttemptEntity(
            id = model.id,
            platformId = model.platformId.id,
            timestamp = model.timestamp,
            reason = model.reason
        )
    }
}
