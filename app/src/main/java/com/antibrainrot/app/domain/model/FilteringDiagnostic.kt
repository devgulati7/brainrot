package com.antibrainrot.app.domain.model

enum class FilteringStatus {
    ACTIVE,
    DEGRADED,
    DISABLED,
    ERROR
}

data class FilteringDiagnostic(
    val platformId: PlatformId,
    val status: FilteringStatus,
    val isRouteBlocked: Boolean = false,
    val elementsHiddenCount: Int = 0,
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
