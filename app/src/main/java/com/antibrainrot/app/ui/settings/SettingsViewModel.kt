package com.antibrainrot.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antibrainrot.app.data.preferences.UserPreferences
import com.antibrainrot.app.data.preferences.UserPreferencesDataStore
import com.antibrainrot.app.domain.model.PlatformConfig
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.repository.PlatformRepository
import com.antibrainrot.app.domain.repository.UsageRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val configs: Map<PlatformId, PlatformConfig> = emptyMap(),
    val preferences: UserPreferences = UserPreferences()
)

class SettingsViewModel(
    private val platformRepository: PlatformRepository,
    private val preferencesRepository: UserPreferencesDataStore,
    private val usageRepository: UsageRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        platformRepository.getAllConfigs(),
        preferencesRepository.userPreferencesFlow
    ) { configs, prefs ->
        SettingsUiState(
            configs = configs.associateBy { it.platformId },
            preferences = prefs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun togglePlatformFiltering(platformId: PlatformId, enabled: Boolean) {
        viewModelScope.launch {
            platformRepository.setFilteringEnabled(platformId, enabled)
        }
    }

    fun updatePlatformDailyLimit(platformId: PlatformId, limitMinutes: Int) {
        viewModelScope.launch {
            platformRepository.setDailyLimit(platformId, limitMinutes)
        }
    }

    fun toggleGlobalAppBlocking(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAppBlockingEnabled(enabled)
        }
    }

    fun toggleGlobalFiltering(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setGlobalFilteringEnabled(enabled)
        }
    }

    fun setFocusDuration(minutes: Int) {
        viewModelScope.launch {
            preferencesRepository.setFocusDuration(minutes)
        }
    }

    fun clearLocalStatistics() {
        viewModelScope.launch {
            usageRepository.clearUsageStatistics()
        }
    }
}
