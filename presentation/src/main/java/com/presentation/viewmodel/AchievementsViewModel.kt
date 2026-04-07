package com.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.common.UiState
import com.domain.model.Achievement
import com.domain.repository.AchievementRepository
import com.domain.usecase.achievement.CheckAchievementsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AchievementsViewModel @Inject constructor(
    private val achievementRepository: AchievementRepository,
    private val checkAchievementsUseCase: CheckAchievementsUseCase
) : ViewModel() {

    private val _achievementsState = MutableStateFlow<UiState<List<Achievement>>>(UiState.Loading)
    val achievementsState: StateFlow<UiState<List<Achievement>>> = _achievementsState.asStateFlow()

    private val _newlyUnlocked = MutableStateFlow<List<String>>(emptyList())
    val newlyUnlocked: StateFlow<List<String>> = _newlyUnlocked.asStateFlow()

    init {
        observeAchievements()
        checkForNewUnlocks()
    }

    private fun observeAchievements() {
        viewModelScope.launch {
            achievementRepository.getAllAchievements().collect { list ->
                _achievementsState.value = UiState.Success(list)
            }
        }
    }

    private fun checkForNewUnlocks() {
        viewModelScope.launch {
            val unlocked = checkAchievementsUseCase()
            if (unlocked.isNotEmpty()) {
                _newlyUnlocked.value = unlocked
            }
        }
    }

    fun consumeNewlyUnlocked() {
        _newlyUnlocked.value = emptyList()
    }
}
