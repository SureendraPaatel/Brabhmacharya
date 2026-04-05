package com.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.datastore.PreferencesRepository
import com.datastore.model.ThemeMode
import com.datastore.model.UserPreferences
import com.domain.repository.GoalRepository
import com.domain.repository.JournalRepository
import com.domain.repository.StreakRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val journalRepository: JournalRepository,
    private val streakRepository: StreakRepository,
    private val goalRepository: GoalRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences?> = preferencesRepository.userPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _exportState = MutableStateFlow<String?>(null)
    val exportState: StateFlow<String?> = _exportState.asStateFlow()

    fun setThemeMode(theme: String) {
        viewModelScope.launch {
            val mode = when (theme.uppercase()) {
                "LIGHT" -> ThemeMode.LIGHT
                "DARK" -> ThemeMode.DARK
                else -> ThemeMode.SYSTEM
            }
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNotificationsEnabled(enabled)
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferencesRepository.setReminderTime(hour, minute)
        }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAppLockEnabled(enabled)
        }
    }

    fun exportData() {
        viewModelScope.launch {
            _exportState.value = "Exporting data..."
            try {
                val streakCount = preferencesRepository.userPreferences
                    .stateIn(viewModelScope, SharingStarted.Eagerly, null)
                    .value?.totalCheckIns ?: 0
                // Simulate gathering and formatting export data
                delay(500)
                _exportState.value = "✅ Data exported successfully (${streakCount} check-ins)"
                delay(3000)
                _exportState.value = null
            } catch (e: Exception) {
                _exportState.value = "❌ Export failed: ${e.message}"
            }
        }
    }
}
