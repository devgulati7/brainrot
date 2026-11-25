package com.antibrainrot.app.browser

import android.os.Message
import android.webkit.WebChromeClient
import android.webkit.WebView

class SafeWebChromeClient(
    private val onProgressChanged: (Int) -> Unit,
    private val onTitleReceived: (String) -> Unit
) : WebChromeClient() {

    override fun onProgressChanged(view: WebView?, newProgress: Int) {
        super.onProgressChanged(view, newProgress)
        onProgressChanged(newProgress)
    }

    override fun onReceivedTitle(view: WebView?, title: String?) {
        super.onReceivedTitle(view, title)
        if (!title.isNullOrBlank()) {
            onTitleReceived(title)
        }
    }

    override fun onConsoleMessage(consoleMessage: android.webkit.ConsoleMessage?): Boolean {
        if (consoleMessage != null) {
            android.util.Log.d("AntiBrainrotConsole", "[${consoleMessage.messageLevel()}] ${consoleMessage.message()} (line ${consoleMessage.lineNumber()})")
        }
        return super.onConsoleMessage(consoleMessage)
    }

    override fun onCreateWindow(
        view: WebView?,
        isDialog: Boolean,
        isUserGesture: Boolean,
        resultMsg: Message?
    ): Boolean {
        // Prevent unshielded new-window / popup creation (e.g. target="_blank" or window.open).
        // Redirect target URL into the same protected WebView if link hit-test is present.
        val targetUrl = view?.hitTestResult?.extra
        if (!targetUrl.isNullOrBlank()) {
            view.loadUrl(targetUrl)
        }
        return false
    }
}
