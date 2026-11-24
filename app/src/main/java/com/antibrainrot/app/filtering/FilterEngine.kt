package com.antibrainrot.app.filtering

import com.antibrainrot.app.domain.model.FilterRule
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.filtering.adapters.FacebookAdapter
import com.antibrainrot.app.filtering.adapters.InstagramAdapter
import com.antibrainrot.app.filtering.adapters.SnapchatAdapter
import com.antibrainrot.app.filtering.adapters.TikTokAdapter
import com.antibrainrot.app.filtering.adapters.YouTubeAdapter
import com.antibrainrot.app.security.UrlValidator

class FilterEngine {

    private val adapters: Map<PlatformId, PlatformAdapter> = mapOf(
        PlatformId.YOUTUBE to YouTubeAdapter(),
        PlatformId.INSTAGRAM to InstagramAdapter(),
        PlatformId.FACEBOOK to FacebookAdapter(),
        PlatformId.SNAPCHAT to SnapchatAdapter(),
        PlatformId.TIKTOK to TikTokAdapter()
    )

    fun getAdapter(platformId: PlatformId): PlatformAdapter {
        return adapters[platformId] ?: adapters.getValue(PlatformId.YOUTUBE)
    }

    fun evaluateNavigation(
        platformId: PlatformId,
        url: String,
        filteringEnabled: Boolean,
        allowedDirectUrl: String? = null
    ): FilterResult {
        val cleanUrl = url.trim()

        // If this exact single direct URL was explicitly allowed (e.g. shared direct reel)
        if (allowedDirectUrl != null) {
            val normClean = cleanUrl.trimEnd('/')
            val normAllowed = allowedDirectUrl.trim().trimEnd('/')
            if (normClean.equals(normAllowed, ignoreCase = true)) {
                return FilterResult.Allowed
            }
        }

        // Check for internal blocked redirect
        if (cleanUrl.startsWith("https://antibrainrot.local/blocked") || cleanUrl.contains("antibrainrot-blocked")) {
            val adapter = getAdapter(platformId)
            return FilterResult.BlockedRoute(
                url = cleanUrl,
                feedName = adapter.meta.shortFormFeedName,
                fallbackUrl = adapter.getFallbackUrl()
            )
        }

        // Check for custom application launch schemes (intent://, market://, apps)
        if (UrlValidator.isAppLaunchScheme(cleanUrl)) {
            return FilterResult.ExternalIntent(cleanUrl)
        }

        // Validate safe web URL structure (must be http/https, valid host, standard ports)
        if (!UrlValidator.isSafeWebUrl(cleanUrl)) {
            return FilterResult.ExternalIntent(cleanUrl)
        }

        val host = UrlValidator.extractHost(cleanUrl) ?: return FilterResult.UnapprovedDomain(cleanUrl)
        val adapter = getAdapter(platformId)

        // Domain validation against platform allowlist
        if (!adapter.isApprovedHost(host)) {
            return FilterResult.UnapprovedDomain(cleanUrl)
        }

        // Route validation if filtering enabled (checking raw and recursive percent-decoded forms)
        val variants = mutableListOf(cleanUrl)
        var current = cleanUrl
        for (i in 0 until 3) {
            val decoded = try {
                java.net.URLDecoder.decode(current, "UTF-8")
            } catch (e: Exception) {
                break
            }
            if (decoded == current) break
            variants.add(decoded)
            current = decoded
        }

        if (filteringEnabled && variants.any { adapter.isBlockedRoute(it) }) {
            return FilterResult.BlockedRoute(
                url = cleanUrl,
                feedName = adapter.meta.shortFormFeedName,
                fallbackUrl = adapter.getFallbackUrl()
            )
        }

        return FilterResult.Allowed
    }

    fun getScriptForPlatform(platformId: PlatformId, rules: List<FilterRule>): String {
        val adapter = getAdapter(platformId)
        return adapter.getInjectionScript(rules)
    }
}
