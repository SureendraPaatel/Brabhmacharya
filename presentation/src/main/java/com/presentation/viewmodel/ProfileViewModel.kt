package com.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.datastore.PreferencesRepository
import com.datastore.model.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences?> = preferencesRepository.userPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun saveUserName(name: String) {
        viewModelScope.launch {
            preferencesRepository.setUserName(name.trim())
        }
    }

    fun saveMotivationStatement(statement: String) {
        viewModelScope.launch {
            preferencesRepository.setMotivationStatement(statement.trim())
        }
    }

    fun saveJourneyNotes(notes: String) {
        viewModelScope.launch {
            preferencesRepository.setJourneyNotes(notes.trim())
        }
    }
}
