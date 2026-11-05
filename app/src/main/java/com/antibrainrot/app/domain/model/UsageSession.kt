package com.antibrainrot.app.domain.model

data class UsageSession(
    val id: Long = 0,
    val platformId: PlatformId,
    val startTime: Long,
    val durationSeconds: Long,
    val isBrowserSession: Boolean = true
)

data class BlockedAttempt(
    val id: Long = 0,
    val platformId: PlatformId,
    val timestamp: Long = System.currentTimeMillis(),
    val reason: String = "Distraction app detected"
)
