package com.antibrainrot.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "antibrainrot_preferences")

data class UserPreferences(
    val isFirstRun: Boolean = true,
    val isGlobalFilteringEnabled: Boolean = true,
    val isAppBlockingEnabled: Boolean = true,
    val isFocusModeActive: Boolean = false,
    val focusSessionDurationMinutes: Int = 30,
    val permissionOnboardingCompleted: Boolean = false,
    val currentFocusEndTime: Long = 0L,
    val protectionEnabledTimestamp: Long = 0L
)

class UserPreferencesDataStore(private val context: Context) {

    private object PreferencesKeys {
        val FIRST_RUN = booleanPreferencesKey("is_first_run")
        val GLOBAL_FILTERING = booleanPreferencesKey("global_filtering_enabled")
        val APP_BLOCKING = booleanPreferencesKey("app_blocking_enabled")
        val FOCUS_MODE_ACTIVE = booleanPreferencesKey("focus_mode_active")
        val FOCUS_DURATION_MINUTES = intPreferencesKey("focus_duration_minutes")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val FOCUS_END_TIME = longPreferencesKey("focus_end_time")
        val PROTECTION_ENABLED_TIME = longPreferencesKey("protection_enabled_time")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { preferences ->
        UserPreferences(
            isFirstRun = preferences[PreferencesKeys.FIRST_RUN] ?: true,
            isGlobalFilteringEnabled = preferences[PreferencesKeys.GLOBAL_FILTERING] ?: true,
            isAppBlockingEnabled = preferences[PreferencesKeys.APP_BLOCKING] ?: true,
            isFocusModeActive = preferences[PreferencesKeys.FOCUS_MODE_ACTIVE] ?: false,
            focusSessionDurationMinutes = preferences[PreferencesKeys.FOCUS_DURATION_MINUTES] ?: 30,
            permissionOnboardingCompleted = preferences[PreferencesKeys.ONBOARDING_COMPLETED] ?: false,
            currentFocusEndTime = preferences[PreferencesKeys.FOCUS_END_TIME] ?: 0L,
            protectionEnabledTimestamp = preferences[PreferencesKeys.PROTECTION_ENABLED_TIME] ?: 0L
        )
    }

    suspend fun setFirstRunCompleted() {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.FIRST_RUN] = false
        }
    }

    suspend fun setGlobalFilteringEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.GLOBAL_FILTERING] = enabled
        }
    }

    suspend fun setAppBlockingEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.APP_BLOCKING] = enabled
            if (enabled) {
                if ((preferences[PreferencesKeys.PROTECTION_ENABLED_TIME] ?: 0L) == 0L) {
                    preferences[PreferencesKeys.PROTECTION_ENABLED_TIME] = System.currentTimeMillis()
                }
            } else {
                preferences[PreferencesKeys.PROTECTION_ENABLED_TIME] = 0L
            }
        }
    }

    suspend fun setFocusMode(active: Boolean, endTime: Long = 0L) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.FOCUS_MODE_ACTIVE] = active
            preferences[PreferencesKeys.FOCUS_END_TIME] = endTime
        }
    }

    suspend fun setFocusDuration(minutes: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.FOCUS_DURATION_MINUTES] = minutes
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ONBOARDING_COMPLETED] = completed
        }
    }
}
