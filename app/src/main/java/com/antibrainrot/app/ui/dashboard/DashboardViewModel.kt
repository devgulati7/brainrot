package com.antibrainrot.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService
import com.antibrainrot.app.data.preferences.UserPreferences
import com.antibrainrot.app.data.preferences.UserPreferencesDataStore
import com.antibrainrot.app.domain.model.FocusSession
import com.antibrainrot.app.domain.model.PlatformConfig
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.repository.DailyUsage
import com.antibrainrot.app.domain.repository.FocusRepository
import com.antibrainrot.app.domain.repository.PlatformRepository
import com.antibrainrot.app.domain.repository.UsageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val configs: Map<PlatformId, PlatformConfig> = emptyMap(),
    val dailyUsages: List<DailyUsage> = emptyList(),
    val totalUsageMinutesToday: Int = 0,
    val totalBlockedCountToday: Int = 0,
    val userPreferences: UserPreferences = UserPreferences(),
    val activeFocusSession: FocusSession? = null,
    val isFocusActive: Boolean = false,
    val remainingFocusMillis: Long = 0L,
    val isAccessibilityActive: Boolean = AntiBrainrotAccessibilityService.isServiceRunning,
    val isProtectionActive: Boolean = false,
    val coveredPlatforms: List<PlatformId> = listOf(
        PlatformId.YOUTUBE,
        PlatformId.INSTAGRAM,
        PlatformId.FACEBOOK,
        PlatformId.SNAPCHAT
    )
)

class DashboardViewModel(
    private val platformRepository: PlatformRepository,
    private val usageRepository: UsageRepository,
    private val focusRepository: FocusRepository,
    private val preferencesRepository: UserPreferencesDataStore
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        platformRepository.getAllConfigs(),
        usageRepository.getDailyUsageFlow(),
        preferencesRepository.userPreferencesFlow,
        focusRepository.getLatestSessionFlow(),
        AntiBrainrotAccessibilityService.isServiceRunningFlow
    ) { configs, usages, prefs, focusSession, a11yRunning ->
        val configMap = configs.associateBy { it.platformId }
        val totalMinutes = usages.sumOf { it.usageMinutes }
        val totalBlocked = usages.sumOf { it.blockedCount }

        val isFocusActive = focusSession?.isCurrentlyActive == true && prefs.isFocusModeActive
        val remainingMillis = if (isFocusActive) focusSession?.remainingMillis ?: 0L else 0L

        val isA11yRunning = a11yRunning || AntiBrainrotAccessibilityService.isServiceRunning
        val isProtectionOn = prefs.isAppBlockingEnabled && isA11yRunning

        DashboardUiState(
            configs = configMap,
            dailyUsages = usages,
            totalUsageMinutesToday = totalMinutes,
            totalBlockedCountToday = totalBlocked,
            userPreferences = prefs,
            activeFocusSession = if (isFocusActive) focusSession else null,
            isFocusActive = isFocusActive,
            remainingFocusMillis = remainingMillis,
            isAccessibilityActive = isA11yRunning,
            isProtectionActive = isProtectionOn,
            coveredPlatforms = listOf(
                PlatformId.YOUTUBE,
                PlatformId.INSTAGRAM,
                PlatformId.FACEBOOK,
                PlatformId.SNAPCHAT
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )

    fun refreshPermissions() {
        // Live state is reactively driven by AntiBrainrotAccessibilityService.isServiceRunningFlow
    }

    fun toggleAppBlocking(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAppBlockingEnabled(enabled)
        }
    }

    fun toggleFocusMode() {
        viewModelScope.launch {
            val currentState = uiState.value
            if (currentState.isFocusActive) {
                // Stop focus
                currentState.activeFocusSession?.let { focusRepository.endFocusSession(it.id) }
                preferencesRepository.setFocusMode(false, 0L)
            } else {
                // Start focus session
                val duration = currentState.userPreferences.focusSessionDurationMinutes
                val session = focusRepository.startFocusSession(duration)
                preferencesRepository.setFocusMode(true, session.endTime)
            }
        }
    }

    fun toggleGlobalFiltering() {
        viewModelScope.launch {
            val current = uiState.value.userPreferences.isGlobalFilteringEnabled
            preferencesRepository.setGlobalFilteringEnabled(!current)
        }
    }
}
