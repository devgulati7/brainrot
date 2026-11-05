package com.antibrainrot.app.domain.diagnostics

import android.util.Log
import com.antibrainrot.app.domain.model.PlatformId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentLinkedQueue

sealed class DiagnosticEvent {
    abstract val timestamp: Long

    data class PermissionMissing(
        val permissionName: String,
        override val timestamp: Long = System.currentTimeMillis()
    ) : DiagnosticEvent()

    data class NativeUsageUnavailable(
        val reason: String,
        override val timestamp: Long = System.currentTimeMillis()
    ) : DiagnosticEvent()

    data class FilterScriptEvaluated(
        val platformId: PlatformId,
        val hiddenCount: Int,
        override val timestamp: Long = System.currentTimeMillis()
    ) : DiagnosticEvent()

    data class RuleZeroMatches(
        val platformId: PlatformId,
        val ruleId: String,
        override val timestamp: Long = System.currentTimeMillis()
    ) : DiagnosticEvent()

    data class CookieFlushFailed(
        val reason: String,
        override val timestamp: Long = System.currentTimeMillis()
    ) : DiagnosticEvent()

    data class UnsafeNavigationBlocked(
        val scheme: String,
        val host: String,
        override val timestamp: Long = System.currentTimeMillis()
    ) : DiagnosticEvent()
}

class AppDiagnostics(
    private val maxEvents: Int = 100
) {
    companion object {
        private const val TAG = "AntiBrainrotDiag"
        val instance = AppDiagnostics()
    }

    private val eventQueue = ConcurrentLinkedQueue<DiagnosticEvent>()
    private val _eventsFlow = MutableStateFlow<List<DiagnosticEvent>>(emptyList())
    val eventsFlow: StateFlow<List<DiagnosticEvent>> = _eventsFlow.asStateFlow()

    fun record(event: DiagnosticEvent) {
        eventQueue.offer(event)
        while (eventQueue.size > maxEvents) {
            eventQueue.poll()
        }
        _eventsFlow.value = eventQueue.toList()

        when (event) {
            is DiagnosticEvent.PermissionMissing -> Log.w(TAG, "Permission missing: ${event.permissionName}")
            is DiagnosticEvent.NativeUsageUnavailable -> Log.d(TAG, "Native usage unavailable: ${event.reason}")
            is DiagnosticEvent.FilterScriptEvaluated -> Log.d(TAG, "Filter applied on ${event.platformId.id}: hidden ${event.hiddenCount} elements")
            is DiagnosticEvent.RuleZeroMatches -> Log.d(TAG, "Rule ${event.ruleId} matched 0 elements on ${event.platformId.id}")
            is DiagnosticEvent.CookieFlushFailed -> Log.w(TAG, "Cookie flush failed: ${event.reason}")
            is DiagnosticEvent.UnsafeNavigationBlocked -> Log.w(TAG, "Unsafe navigation blocked: scheme=${event.scheme}, host=${event.host}")
        }
    }

    fun getRecentEvents(): List<DiagnosticEvent> = eventQueue.toList()

    fun clear() {
        eventQueue.clear()
        _eventsFlow.value = emptyList()
    }
}
