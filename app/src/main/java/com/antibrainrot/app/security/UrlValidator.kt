package com.antibrainrot.app.security

import com.antibrainrot.app.domain.diagnostics.AppDiagnostics
import com.antibrainrot.app.domain.diagnostics.DiagnosticEvent
import java.net.URI

object UrlValidator {

    private val SAFE_SCHEMES = setOf("http", "https")
    private val STANDARD_PORTS = setOf(-1, 80, 443)

    private val APP_LAUNCH_SCHEMES = setOf(
        "intent",
        "market",
        "vnd.youtube",
        "instagram",
        "fb",
        "fb-messenger",
        "snapchat",
        "app",
        "android-app",
        "tel",
        "sms",
        "mailto",
        "javascript",
        "data",
        "file",
        "content"
    )

    fun isSafeWebUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val scheme = extractScheme(url) ?: return false
        if (scheme !in SAFE_SCHEMES) return false

        // Phishing & credential injection audit: userinfo in HTTP/HTTPS authority (user:pass@host) is unsafe
        val hasUserInfo = try {
            val uri = URI(url)
            uri.rawUserInfo != null
        } catch (e: Exception) {
            val authorityMatch = Regex("^https?://([^/?#]+)", RegexOption.IGNORE_CASE).find(url)
            val authority = authorityMatch?.groupValues?.get(1) ?: ""
            authority.contains("@")
        }

        if (hasUserInfo) {
            AppDiagnostics.instance.record(
                DiagnosticEvent.UnsafeNavigationBlocked(scheme, "URL contains credentials or user-info")
            )
            return false
        }

        val host = extractHost(url) ?: return false
        if (host.isBlank() || host.contains(" ") || host.contains("\\")) {
            return false
        }

        // Port audit: prevent navigation to unexpected non-standard internal ports
        val port = extractPort(url)
        if (port !in STANDARD_PORTS) {
            AppDiagnostics.instance.record(
                DiagnosticEvent.UnsafeNavigationBlocked(scheme, "$host:$port (non-standard port)")
            )
            return false
        }

        return true
    }

    fun isAppLaunchScheme(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val scheme = extractScheme(url) ?: return false
        return scheme in APP_LAUNCH_SCHEMES
    }

    fun isIntentOrMarketUrl(url: String?): Boolean {
        return isAppLaunchScheme(url)
    }

    fun extractScheme(url: String?): String? {
        if (url.isNullOrBlank()) return null
        val colonIdx = url.indexOf(':')
        if (colonIdx > 0) {
            val scheme = url.substring(0, colonIdx).lowercase().trim()
            if (scheme.all { it.isLetterOrDigit() || it == '+' || it == '-' || it == '.' }) {
                return scheme
            }
        }
        return null
    }

    fun extractHost(url: String?): String? {
        if (url.isNullOrBlank()) return null
        return try {
            val uri = URI(url)
            val host = uri.host?.lowercase()?.trim()
            if (!host.isNullOrBlank()) {
                host
            } else {
                extractHostRegex(url)
            }
        } catch (e: Exception) {
            extractHostRegex(url)
        }
    }

    fun extractPort(url: String?): Int {
        if (url.isNullOrBlank()) return -1
        return try {
            val uri = URI(url)
            uri.port
        } catch (e: Exception) {
            // Regex fallback for port
            val match = Regex("^https?://[^/?#@]+:(\\d+)", RegexOption.IGNORE_CASE).find(url)
            match?.groupValues?.get(1)?.toIntOrNull() ?: -1
        }
    }

    private fun extractHostRegex(url: String): String? {
        // Strip scheme first
        val withoutScheme = url.replaceFirst(Regex("^https?://", RegexOption.IGNORE_CASE), "")
        // If userinfo exists (e.g. user@host), strip userinfo
        val afterUserInfo = if (withoutScheme.contains("@") && withoutScheme.indexOf("@") < withoutScheme.indexOfAny(charArrayOf('/', '?', '#')).let { if (it == -1) withoutScheme.length else it }) {
            withoutScheme.substring(withoutScheme.indexOf("@") + 1)
        } else {
            withoutScheme
        }
        // Extract authority up to path, query, fragment, or port
        val match = Regex("^([^/?#:]+)", RegexOption.IGNORE_CASE).find(afterUserInfo)
        val candidate = match?.groupValues?.get(1)?.lowercase()?.trim()
        return if (!candidate.isNullOrBlank() && !candidate.contains("@") && !candidate.contains(" ")) candidate else null
    }

    fun isHostApproved(host: String?, approvedHosts: List<String>): Boolean {
        if (host.isNullOrBlank()) return false
        val cleanHost = host.lowercase().trim()
        return approvedHosts.any { approved ->
            val cleanApproved = approved.lowercase().trim()
            cleanHost == cleanApproved || cleanHost.endsWith(".$cleanApproved")
        }
    }
}
