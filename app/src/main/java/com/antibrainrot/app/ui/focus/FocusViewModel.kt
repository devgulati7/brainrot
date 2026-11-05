package com.antibrainrot.app.ui.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antibrainrot.app.data.preferences.UserPreferences
import com.antibrainrot.app.data.preferences.UserPreferencesDataStore
import com.antibrainrot.app.domain.model.FocusSession
import com.antibrainrot.app.domain.repository.FocusRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FocusUiState(
    val isFocusActive: Boolean = false,
    val selectedDurationMinutes: Int = 30,
    val remainingMillis: Long = 0L,
    val currentSession: FocusSession? = null
)

class FocusViewModel(
    private val focusRepository: FocusRepository,
    private val preferencesRepository: UserPreferencesDataStore
) : ViewModel() {

    private val _timerRemainingMillis = MutableStateFlow(0L)

    val uiState: StateFlow<FocusUiState> = combine(
        preferencesRepository.userPreferencesFlow,
        focusRepository.getLatestSessionFlow(),
        _timerRemainingMillis
    ) { prefs, session, _ ->
        val isCurrentlyActive = session?.isCurrentlyActive == true && prefs.isFocusModeActive
        FocusUiState(
            isFocusActive = isCurrentlyActive,
            selectedDurationMinutes = prefs.focusSessionDurationMinutes,
            remainingMillis = if (isCurrentlyActive) (session?.remainingMillis ?: 0L) else 0L,
            currentSession = if (isCurrentlyActive) session else null
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FocusUiState()
    )

    init {
        // Reconcile any expired sessions on startup / resume
        viewModelScope.launch {
            focusRepository.reconcileExpiredSessions()
        }

        // Ticker loop for remaining countdown
        viewModelScope.launch {
            while (true) {
                delay(1000)
                val activeSession = focusRepository.getActiveSession()
                if (activeSession != null) {
                    _timerRemainingMillis.value = activeSession.remainingMillis
                    if (activeSession.remainingMillis <= 0) {
                        preferencesRepository.setFocusMode(false, 0L)
                    }
                } else {
                    _timerRemainingMillis.value = 0L
                }
            }
        }
    }

    fun setDuration(minutes: Int) {
        viewModelScope.launch {
            preferencesRepository.setFocusDuration(minutes)
        }
    }

    fun startSession() {
        viewModelScope.launch {
            val duration = uiState.value.selectedDurationMinutes
            val session = focusRepository.startFocusSession(duration)
            preferencesRepository.setFocusMode(true, session.endTime)
            _timerRemainingMillis.value = session.remainingMillis
        }
    }

    fun stopSession() {
        viewModelScope.launch {
            val session = uiState.value.currentSession
            if (session != null) {
                focusRepository.endFocusSession(session.id)
            }
            preferencesRepository.setFocusMode(false, 0L)
            _timerRemainingMillis.value = 0L
        }
    }
}
