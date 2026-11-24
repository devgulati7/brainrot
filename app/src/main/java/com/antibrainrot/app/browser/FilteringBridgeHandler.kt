package com.antibrainrot.app.browser

import android.util.Log
import org.json.JSONObject
import java.net.URI

/**
 * Handles incoming diagnostic messages from WebMessageListener.
 *
 * Security & Reliability Enforcement:
 * 1. Origin restriction: Messages are only accepted from exact authorized HTTPS origins.
 * 2. Frame isolation: Messages from subframes/iframes are rejected (isMainFrame must be true).
 * 3. Range & Type validation: Counts must be non-negative integers in [0..1000].
 * 4. Rate-limiting: Updates are throttled to a minimum interval (default 250ms) to prevent IPC flooding.
 */
class FilteringBridgeHandler(
    val allowedOrigins: Set<String>,
    private val minIntervalMs: Long = 250L,
    private val timeProvider: () -> Long = { System.currentTimeMillis() },
    private val onValidCountReceived: (Int) -> Unit,
    private val onBlockedRouteReceived: ((feedName: String, reason: String) -> Unit)? = null
) {
    private var lastProcessedTimestamp: Long = 0L

    companion object {
        const val MIN_COUNT = 0
        const val MAX_COUNT = 1000
        const val TAG = "AntiBrainrotBridge"
    }

    /**
     * Validates and processes a message received from web content.
     *
     * @param messageData The payload string from WebMessageCompat.data.
     * @param sourceOrigin The origin reported by WebMessageCompat (e.g. "https://www.instagram.com").
     * @param isMainFrame True if originating from the top-level window, false if from an iframe.
     * @return true if accepted and dispatched; false if rejected, invalid, or rate-limited.
     */
    fun handleMessage(
        messageData: String?,
        sourceOrigin: String?,
        isMainFrame: Boolean
    ): Boolean {
        // 1. Frame check: only top-level documents, never iframes/subframes
        if (!isMainFrame) {
            Log.w(TAG, "Rejected message: not from main frame (isMainFrame=false)")
            return false
        }

        // 2. Origin check: non-null, valid HTTPS, exact match against allowedOrigins
        if (sourceOrigin.isNullOrBlank()) {
            Log.w(TAG, "Rejected message: sourceOrigin is null or blank")
            return false
        }

        val normalized = normalizeOrigin(sourceOrigin)
        if (normalized == null || !allowedOrigins.contains(normalized)) {
            Log.w(TAG, "Rejected message: origin '$sourceOrigin' is not in allowed origins: $allowedOrigins")
            return false
        }

        // Check for blockedRoute event (e.g. next-reel swipe/advance)
        if (messageData != null && messageData.contains("blockedRoute")) {
            val feedName = try {
                JSONObject(messageData).optString("feedName", "Instagram Reels")
            } catch (e: Exception) {
                "Instagram Reels"
            }
            val reason = try {
                JSONObject(messageData).optString("reason", "next_reel")
            } catch (e: Exception) {
                "next_reel"
            }
            Log.w(TAG, "Accepted blocked route signal: $feedName ($reason) from $normalized")
            onBlockedRouteReceived?.invoke(feedName, reason)
            return true
        }

        // 3. Payload validation: integer in [0..1000]
        val count = parseCount(messageData)
        if (count == null) {
            Log.w(TAG, "Rejected message: invalid count payload '$messageData'")
            return false
        }

        if (count < MIN_COUNT || count > MAX_COUNT) {
            Log.w(TAG, "Rejected message: count $count out of range [$MIN_COUNT..$MAX_COUNT]")
            return false
        }

        // 4. Rate-limiting: prevent UI thread flooding
        val now = timeProvider()
        val elapsed = now - lastProcessedTimestamp
        if (lastProcessedTimestamp > 0 && elapsed < minIntervalMs) {
            Log.w(TAG, "Throttled message: received $elapsed ms after last update (min interval: ${minIntervalMs}ms)")
            return false
        }

        lastProcessedTimestamp = now
        Log.d(TAG, "Accepted valid filtering count: $count from $normalized (mainFrame=true)")
        onValidCountReceived(count)
        return true
    }

    fun normalizeOrigin(origin: String): String? {
        val trimmed = origin.trim().lowercase()
        if (!trimmed.startsWith("https://")) return null
        return try {
            val uri = URI(trimmed)
            val scheme = uri.scheme
            val host = uri.host
            val port = uri.port
            if (scheme != "https" || host.isNullOrBlank()) return null
            if (port != -1 && port != 443) {
                "https://$host:$port"
            } else {
                "https://$host"
            }
        } catch (e: Exception) {
            null
        }
    }

    fun parseCount(messageData: String?): Int? {
        if (messageData.isNullOrBlank()) return null
        val trimmed = messageData.trim()

        // Plain integer string, e.g. "4"
        trimmed.toIntOrNull()?.let { return it }

        // JSON payload, e.g. {"count": 4} or {"type": "hiddenCount", "count": 4}
        return try {
            val json = JSONObject(trimmed)
            if (!json.has("count")) return null
            val raw = json.get("count")
            when (raw) {
                is Int -> raw
                is Number -> {
                    // Check if integer (reject non-integers like 3.14)
                    if (raw.toDouble() == raw.toInt().toDouble()) raw.toInt() else null
                }
                is String -> raw.toIntOrNull()
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }
}
