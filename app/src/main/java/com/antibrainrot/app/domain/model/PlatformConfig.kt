package com.antibrainrot.app.domain.model

data class PlatformConfig(
    val platformId: PlatformId,
    val enabled: Boolean = true,
    val filteringEnabled: Boolean = true,
    val dailyLimitMinutes: Int = 60,
    val lastBlockedTimestamp: Long = 0L
)
