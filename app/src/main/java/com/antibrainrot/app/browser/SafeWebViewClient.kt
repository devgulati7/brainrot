package com.antibrainrot.app.browser

import android.graphics.Bitmap
import android.net.http.SslError
import android.util.Log
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.antibrainrot.app.domain.model.FilterRule
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.filtering.FilterEngine
import com.antibrainrot.app.filtering.FilterResult

interface BrowserCallbacks {
    fun onLoadingChanged(isLoading: Boolean, progress: Int)
    fun onTitleChanged(title: String)
    fun onUrlChanged(url: String)
    fun onRouteBlocked(feedName: String, fallbackUrl: String)
    fun onUnapprovedDomainNavigation(url: String)
    fun onErrorReceived(errorCode: Int, description: String, failingUrl: String)
    fun onSslErrorReceived(errorDescription: String)
    fun onFilteringApplied(hiddenCount: Int, isDegraded: Boolean = false)
    fun onPageInteractive()
}

class SafeWebViewClient(
    private val platformId: PlatformId,
    private val filterEngine: FilterEngine,
    private val getRules: () -> List<FilterRule>,
    private val isFilteringEnabled: () -> Boolean,
    private val callbacks: BrowserCallbacks,
    private val allowedDirectUrl: String? = null
) : WebViewClient() {

    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
        val url = request?.url?.toString() ?: return false
        return handleNavigation(view, url)
    }

    @Deprecated("Deprecated in Java")
    override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
        if (url == null) return false
        return handleNavigation(view, url)
    }

    private fun handleNavigation(view: WebView?, url: String): Boolean {
        val evaluation = filterEngine.evaluateNavigation(
            platformId = platformId,
            url = url,
            filteringEnabled = isFilteringEnabled(),
            allowedDirectUrl = allowedDirectUrl
        )

        when (evaluation) {
            is FilterResult.Allowed -> {
                callbacks.onUrlChanged(url)
                return false // Allow WebView to load
            }
            is FilterResult.BlockedRoute -> {
                callbacks.onRouteBlocked(evaluation.feedName, evaluation.fallbackUrl)
                return true // Intercept navigation
            }
            is FilterResult.UnapprovedDomain -> {
                callbacks.onUnapprovedDomainNavigation(url)
                return true // Stop navigation to unapproved domain
            }
            is FilterResult.ExternalIntent -> {
                // Prevent auto-launch of native Instagram/YouTube/FB apps via intent:// links
                return true
            }
        }
    }

    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
        super.onPageStarted(view, url, favicon)
        if (url != null) {
            val evaluation = filterEngine.evaluateNavigation(
                platformId = platformId,
                url = url,
                filteringEnabled = isFilteringEnabled(),
                allowedDirectUrl = allowedDirectUrl
            )
            when (evaluation) {
                is FilterResult.BlockedRoute -> {
                    view?.stopLoading()
                    callbacks.onRouteBlocked(evaluation.feedName, evaluation.fallbackUrl)
                    return
                }
                is FilterResult.UnapprovedDomain -> {
                    view?.stopLoading()
                    callbacks.onUnapprovedDomainNavigation(url)
                    return
                }
                else -> { /* Proceed */ }
            }
        }
        callbacks.onLoadingChanged(true, 10)
        url?.let { callbacks.onUrlChanged(it) }

        // Inject initial CSS hiding rules as early as possible (DOM construction phase)
        if (view != null && isFilteringEnabled()) {
            val script = filterEngine.getScriptForPlatform(platformId, getRules())
            view.evaluateJavascript(script, null)
        }
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)
        callbacks.onLoadingChanged(false, 100)
        url?.let { callbacks.onUrlChanged(it) }
        callbacks.onPageInteractive()

        // Inject full MutationObserver & dynamic script
        if (view != null && isFilteringEnabled()) {
            val script = filterEngine.getScriptForPlatform(platformId, getRules())
            view.evaluateJavascript(script) { evalResult ->
                if (evalResult == null) {
                    Log.d("AntiBrainrotCallback", "SafeWebViewClient.onPageFinished: evalResult is null; calling callbacks.onFilteringApplied(0, isDegraded = true)")
                    callbacks.onFilteringApplied(0, isDegraded = true)
                } else {
                    view.evaluateJavascript("window.__antiBrainrotDiagnostics ? window.__antiBrainrotDiagnostics() : null") { diagJson ->
                        val isDegraded = diagJson.isNullOrBlank() || diagJson == "null"
                        view.evaluateJavascript("window.__antiBrainrotHiddenCount || 0") { countStr ->
                            Log.d("AntiBrainrotCallback", "SafeWebViewClient.onPageFinished: raw window.__antiBrainrotHiddenCount returned: $countStr")
                            val count = countStr?.replace("\"", "")?.toIntOrNull() ?: 0
                            Log.d("AntiBrainrotCallback", "SafeWebViewClient.onPageFinished: calling callbacks.onFilteringApplied(count=$count, isDegraded=$isDegraded)")
                            callbacks.onFilteringApplied(count, isDegraded = isDegraded)
                        }
                    }
                }
            }
        }

        CookieManagerHelper.flush()
    }

    override fun onReceivedError(
        view: WebView?,
        request: WebResourceRequest?,
        error: WebResourceError?
    ) {
        super.onReceivedError(view, request, error)
        if (request?.isForMainFrame == true) {
            callbacks.onLoadingChanged(false, 0)
            val description = error?.description?.toString() ?: "Network connection failed"
            val failingUrl = request.url?.toString() ?: ""
            callbacks.onErrorReceived(error?.errorCode ?: -1, description, failingUrl)
        }
    }

    override fun onReceivedSslError(
        view: WebView?,
        handler: SslErrorHandler?,
        error: SslError?
    ) {
        // Strict security: NEVER call handler.proceed() on SSL errors
        handler?.cancel()
        callbacks.onLoadingChanged(false, 0)
        val errorMsg = when (error?.primaryError) {
            SslError.SSL_UNTRUSTED -> "Untrusted Certificate Authority"
            SslError.SSL_EXPIRED -> "SSL Certificate Expired"
            SslError.SSL_IDMISMATCH -> "Hostname Mismatch"
            SslError.SSL_NOTYETVALID -> "Certificate Not Yet Valid"
            else -> "SSL Certificate Error"
        }
        callbacks.onSslErrorReceived(errorMsg)
    }
}
