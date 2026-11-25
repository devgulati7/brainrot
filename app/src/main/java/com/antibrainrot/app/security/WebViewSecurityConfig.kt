package com.antibrainrot.app.security

import android.annotation.SuppressLint
import android.content.pm.ApplicationInfo
import android.os.Build
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView

import com.antibrainrot.app.domain.model.PlatformId

object WebViewSecurityConfig {

    @SuppressLint("SetJavaScriptEnabled")
    fun applySafeSettings(webView: WebView, platformId: PlatformId? = null) {
        val settings = webView.settings

        // JavaScript is required for SPA navigation and DOM filtering
        settings.javaScriptEnabled = true

        // Gated to debuggable builds only: release builds must have WebView debugging disabled
        val isDebuggable = (webView.context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        WebView.setWebContentsDebuggingEnabled(isDebuggable)

        // Disable file access to prevent local file exfiltration
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.allowFileAccessFromFileURLs = false
        settings.allowUniversalAccessFromFileURLs = false

        // Disallow windows opening without explicit user intent
        settings.javaScriptCanOpenWindowsAutomatically = false
        settings.setSupportMultipleWindows(false)

        // Prevent mixed content (HTTP resources on HTTPS sites)
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW

        // Safe storage for web apps
        settings.domStorageEnabled = true
        settings.databaseEnabled = true

        // Zoom controls
        settings.setSupportZoom(true)
        settings.builtInZoomControls = true
        settings.displayZoomControls = false

        // Viewport and responsive mobile layouts
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true

        // User Agent: Ensure modern mobile browser user-agent
        if (settings.userAgentString != null && !settings.userAgentString.contains("Mobile")) {
            settings.userAgentString = settings.userAgentString + " Mobile"
        }

        // Cookie Policy:
        // First-party cookies are always enabled for persistent user logins.
        // Third-party cookies are disabled by default to prevent cross-site advertising tracking,
        // and are only enabled when federated cross-domain authentication requires them (e.g. YouTube with Google Accounts).
        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        val requiresThirdParty = platformId == PlatformId.YOUTUBE
        cookieManager.setAcceptThirdPartyCookies(webView, requiresThirdParty)
    }
}
