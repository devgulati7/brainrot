package com.antibrainrot.app.filtering

import com.antibrainrot.app.domain.model.FilterRule
import com.antibrainrot.app.domain.model.FilteringDiagnostic
import com.antibrainrot.app.domain.model.FilteringStatus
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.model.PlatformMeta

sealed class FilterResult {
    object Allowed : FilterResult()
    data class BlockedRoute(val url: String, val feedName: String, val fallbackUrl: String) : FilterResult()
    data class UnapprovedDomain(val url: String) : FilterResult()
    data class ExternalIntent(val url: String) : FilterResult()
}

interface PlatformAdapter {
    val platformId: PlatformId
    val meta: PlatformMeta
    fun isApprovedHost(host: String): Boolean
    fun isBlockedRoute(url: String): Boolean
    fun getInjectionScript(rules: List<FilterRule>): String
    fun getFallbackUrl(): String
    fun getFilteringStatus(hasScriptInjected: Boolean, hiddenElements: Int): FilteringDiagnostic
}
