package com.antibrainrot.app.browser

import android.webkit.CookieManager
import com.antibrainrot.app.domain.diagnostics.AppDiagnostics
import com.antibrainrot.app.domain.diagnostics.DiagnosticEvent

object CookieManagerHelper {

    fun initCookieManager() {
        val manager = CookieManager.getInstance()
        manager.setAcceptCookie(true)
    }

    fun flush() {
        try {
            CookieManager.getInstance().flush()
        } catch (e: Exception) {
            AppDiagnostics.instance.record(
                DiagnosticEvent.CookieFlushFailed(e.message ?: "Unknown flush error")
            )
        }
    }

    fun hasCookiesFor(url: String): Boolean {
        return try {
            val cookies = CookieManager.getInstance().getCookie(url)
            !cookies.isNullOrBlank()
        } catch (e: Exception) {
            false
        }
    }
}
