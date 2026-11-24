package com.antibrainrot.app.ui.browser

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antibrainrot.app.data.preferences.UserPreferencesDataStore
import com.antibrainrot.app.domain.diagnostics.AppDiagnostics
import com.antibrainrot.app.domain.diagnostics.DiagnosticEvent
import com.antibrainrot.app.domain.model.FilterRule
import com.antibrainrot.app.domain.model.FilteringDiagnostic
import com.antibrainrot.app.domain.model.FilteringStatus
import com.antibrainrot.app.domain.model.PlatformConfig
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.model.PlatformMeta
import com.antibrainrot.app.domain.repository.FilterRuleRepository
import com.antibrainrot.app.domain.repository.PlatformRepository
import com.antibrainrot.app.domain.repository.UsageRepository
import com.antibrainrot.app.security.UrlValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class BrowserUiState(
    val platformId: PlatformId,
    val meta: PlatformMeta,
    val currentUrl: String,
    val pageTitle: String = "",
    val isLoading: Boolean = true,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isFilteringEnabled: Boolean = true,
    val filterStatus: FilteringDiagnostic = FilteringDiagnostic(platformId = PlatformId.YOUTUBE, status = FilteringStatus.ACTIVE),
    val blockedRouteInfo: Pair<String, String>? = null, // feedName to fallbackUrl
    val errorMessage: String? = null,
    val unapprovedDomainUrl: String? = null
)

class BrowserViewModel(
    val platformId: PlatformId,
    initialUrl: String? = null,
    private val platformRepository: PlatformRepository,
    private val filterRuleRepository: FilterRuleRepository,
    private val usageRepository: UsageRepository,
    private val preferencesRepository: UserPreferencesDataStore? = null
) : ViewModel() {

    val meta: PlatformMeta = PlatformMeta.forId(platformId)
    val initialRequestedUrl: String? = initialUrl

    private val _uiState = MutableStateFlow(
        BrowserUiState(
            platformId = platformId,
            meta = meta,
            currentUrl = if (!initialUrl.isNullOrBlank()) initialUrl else meta.startUrl,
            filterStatus = FilteringDiagnostic(platformId = platformId, status = FilteringStatus.ACTIVE)
        )
    )
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    private var isSessionActive: Boolean = false
    private var activeStartTime: Long = 0L
    var rules: List<FilterRule> = emptyList()
        private set

    init {
        viewModelScope.launch {
            filterRuleRepository.getActiveRules(platformId).collect { activeRules ->
                rules = activeRules
            }
        }

        // Combine Global Filtering toggle and per-platform filtering toggle
        if (preferencesRepository != null) {
            viewModelScope.launch {
                combine(
                    preferencesRepository.userPreferencesFlow,
                    platformRepository.getConfigFlow(platformId)
                ) { prefs, config ->
                    val globalEnabled = prefs.isGlobalFilteringEnabled
                    val platformEnabled = config?.filteringEnabled ?: true
                    globalEnabled && platformEnabled
                }.collect { effectiveFiltering ->
                    _uiState.value = _uiState.value.copy(isFilteringEnabled = effectiveFiltering)
                }
            }
        } else {
            viewModelScope.launch {
                platformRepository.getConfigFlow(platformId).collect { config ->
                    val platformEnabled = config?.filteringEnabled ?: true
                    _uiState.value = _uiState.value.copy(isFilteringEnabled = platformEnabled)
                }
            }
        }
    }

    fun onLoadingChanged(isLoading: Boolean, progress: Int) {
        _uiState.value = _uiState.value.copy(
            isLoading = isLoading,
            progress = progress,
            errorMessage = if (isLoading) null else _uiState.value.errorMessage
        )
    }

    fun onTitleChanged(title: String) {
        _uiState.value = _uiState.value.copy(pageTitle = title)
    }

    fun onUrlChanged(url: String, canBack: Boolean = false, canForward: Boolean = false) {
        _uiState.value = _uiState.value.copy(
            currentUrl = url,
            canGoBack = canBack,
            canGoForward = canForward
        )
    }

    fun onRouteBlocked(feedName: String, fallbackUrl: String) {
        viewModelScope.launch {
            usageRepository.recordBlockedAttempt(platformId, "Short-form feed URL: $feedName")
        }
        _uiState.value = _uiState.value.copy(
            blockedRouteInfo = feedName to fallbackUrl,
            isLoading = false
        )
    }

    fun onUnapprovedDomainNavigation(url: String) {
        // Safe external handoff: only offer external-browser dialog for safe http/https URLs
        if (UrlValidator.isSafeWebUrl(url)) {
            _uiState.value = _uiState.value.copy(
                unapprovedDomainUrl = url,
                isLoading = false
            )
        } else {
            // App launch scheme or malformed URL: record local diagnostic and drop safely
            AppDiagnostics.instance.record(
                DiagnosticEvent.UnsafeNavigationBlocked(
                    scheme = UrlValidator.extractScheme(url) ?: "unknown",
                    host = UrlValidator.extractHost(url) ?: "unknown"
                )
            )
            _uiState.value = _uiState.value.copy(
                isLoading = false
            )
        }
    }

    fun onErrorReceived(errorCode: Int, description: String, failingUrl: String) {
        onSessionPaused() // Pause usage tracking when page errors out
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            errorMessage = "$description (Error $errorCode)"
        )
    }

    fun onSslErrorReceived(description: String) {
        onSessionPaused()
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            errorMessage = "Security Error: $description. Connection prevented for your security."
        )
    }

    fun onFilteringApplied(count: Int, isDegraded: Boolean = false) {
        Log.d("AntiBrainrotCallback", "BrowserViewModel.onFilteringApplied called with count=$count, isDegraded=$isDegraded")
        AppDiagnostics.instance.record(DiagnosticEvent.FilterScriptEvaluated(platformId, count))
        if (count == 0) {
            AppDiagnostics.instance.record(DiagnosticEvent.RuleZeroMatches(platformId, "dom_rules"))
        }

        val status = if (isDegraded) FilteringStatus.DEGRADED else FilteringStatus.ACTIVE
        val message = if (isDegraded) {
            "Filtering script degraded or interrupted by page"
        } else {
            "Filtered $count distraction elements"
        }

        _uiState.value = _uiState.value.copy(
            filterStatus = FilteringDiagnostic(
                platformId = platformId,
                status = status,
                elementsHiddenCount = count,
                message = message
            )
        )
        Log.d("AntiBrainrotCallback", "BrowserViewModel UI state updated: elementsHiddenCount=${_uiState.value.filterStatus.elementsHiddenCount}, status=${_uiState.value.filterStatus.status}")
    }

    fun dismissBlockedRoute() {
        _uiState.value = _uiState.value.copy(blockedRouteInfo = null)
    }

    fun dismissUnapprovedDomain() {
        _uiState.value = _uiState.value.copy(unapprovedDomainUrl = null)
    }

    /**
     * Called when a page finishes loading and becomes interactive for the user.
     * Prevents counting time spent in cold startup before content is viewable.
     */
    fun onPageInteractive() {
        if (!isSessionActive && _uiState.value.errorMessage == null) {
            isSessionActive = true
            activeStartTime = System.currentTimeMillis()
        }
    }

    /**
     * Resumes the active session when the app/screen returns to foreground.
     */
    fun onSessionResumed() {
        if (!isSessionActive && !_uiState.value.isLoading && _uiState.value.errorMessage == null) {
            isSessionActive = true
            activeStartTime = System.currentTimeMillis()
        }
    }

    /**
     * Pauses and records the active session when backgrounded or navigated away.
     * Idempotent: safe to call from multiple lifecycle points without double-counting.
     */
    fun onSessionPaused() {
        if (!isSessionActive || activeStartTime == 0L) return
        val now = System.currentTimeMillis()
        val durationSeconds = (now - activeStartTime) / 1000L
        isSessionActive = false
        val recordedStart = activeStartTime
        activeStartTime = 0L

        if (durationSeconds > 0) {
            viewModelScope.launch {
                usageRepository.recordUsageSession(platformId, recordedStart, durationSeconds)
            }
        }
    }

    fun recordSessionEnd() {
        onSessionPaused()
    }

    override fun onCleared() {
        super.onCleared()
        onSessionPaused()
    }
}
