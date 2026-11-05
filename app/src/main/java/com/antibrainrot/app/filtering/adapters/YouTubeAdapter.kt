package com.antibrainrot.app.filtering.adapters

import com.antibrainrot.app.domain.model.FilterRule
import com.antibrainrot.app.domain.model.FilteringDiagnostic
import com.antibrainrot.app.domain.model.FilteringStatus
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.model.PlatformMeta
import com.antibrainrot.app.domain.model.RuleType
import com.antibrainrot.app.filtering.PlatformAdapter
import com.antibrainrot.app.filtering.scripts.FilterScripts
import com.antibrainrot.app.security.UrlValidator

class YouTubeAdapter : PlatformAdapter {
    override val platformId: PlatformId = PlatformId.YOUTUBE
    override val meta: PlatformMeta = PlatformMeta.forId(platformId)

    override fun isApprovedHost(host: String): Boolean {
        return UrlValidator.isHostApproved(host, meta.approvedHosts)
    }

    override fun isBlockedRoute(url: String): Boolean {
        return meta.blockedRoutePatterns.any { it.matches(url) }
    }

    override fun getInjectionScript(rules: List<FilterRule>): String {
        val activeRules = rules.filter { it.enabled && it.platformId == platformId }
        val domSelectors = activeRules
            .filter { it.ruleType == RuleType.DOM_SELECTOR }
            .map { it.ruleValue }
        val routeRegexes = activeRules
            .filter { it.ruleType == RuleType.ROUTE_PATTERN }
            .map { it.ruleValue }
            .ifEmpty { meta.blockedRoutePatterns.map { it.pattern } }

        return FilterScripts.buildInjectionScript(platformId, domSelectors, routeRegexes)
    }

    override fun getFallbackUrl(): String = meta.startUrl

    override fun getFilteringStatus(hasScriptInjected: Boolean, hiddenElements: Int): FilteringDiagnostic {
        return FilteringDiagnostic(
            platformId = platformId,
            status = if (hasScriptInjected) FilteringStatus.ACTIVE else FilteringStatus.DEGRADED,
            elementsHiddenCount = hiddenElements,
            message = if (hasScriptInjected) {
                "Shorts shelves and tabs hidden ($hiddenElements filtered elements)"
            } else {
                "Filtering initializing or degraded"
            }
        )
    }
}
