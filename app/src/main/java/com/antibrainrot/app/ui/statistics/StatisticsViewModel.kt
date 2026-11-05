package com.antibrainrot.app.ui.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antibrainrot.app.domain.model.BlockedAttempt
import com.antibrainrot.app.domain.repository.DailyUsage
import com.antibrainrot.app.domain.repository.UsageRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StatisticsUiState(
    val dailyUsages: List<DailyUsage> = emptyList(),
    val totalBlockedAttempts: Int = 0,
    val recentBlockedList: List<BlockedAttempt> = emptyList(),
    val isClearedSuccess: Boolean = false
)

class StatisticsViewModel(
    private val usageRepository: UsageRepository
) : ViewModel() {

    val uiState: StateFlow<StatisticsUiState> = combine(
        usageRepository.getDailyUsageFlow(),
        usageRepository.getBlockedAttemptsToday(),
        usageRepository.getBlockedAttemptsList()
    ) { usages, blockedCount, blockedList ->
        StatisticsUiState(
            dailyUsages = usages,
            totalBlockedAttempts = blockedCount,
            recentBlockedList = blockedList.take(20)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatisticsUiState()
    )

    fun clearStatistics() {
        viewModelScope.launch {
            usageRepository.clearUsageStatistics()
        }
    }
}
