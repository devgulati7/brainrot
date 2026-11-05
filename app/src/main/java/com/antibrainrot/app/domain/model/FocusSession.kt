package com.antibrainrot.app.domain.model

enum class FocusSessionStatus {
    ACTIVE,
    COMPLETED,
    CANCELLED
}

data class FocusSession(
    val id: Long = 0,
    val startTime: Long,
    val endTime: Long,
    val status: FocusSessionStatus = FocusSessionStatus.ACTIVE
) {
    val isCurrentlyActive: Boolean
        get() = status == FocusSessionStatus.ACTIVE && System.currentTimeMillis() < endTime

    val remainingMillis: Long
        get() = if (isCurrentlyActive) (endTime - System.currentTimeMillis()).coerceAtLeast(0L) else 0L
}
