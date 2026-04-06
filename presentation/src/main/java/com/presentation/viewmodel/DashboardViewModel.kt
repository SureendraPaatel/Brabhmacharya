package com.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.common.Result
import com.common.UiState
import com.datastore.PreferencesRepository
import com.datastore.model.UserPreferences
import com.domain.model.Challenge
import com.domain.model.StreakStatistics
import com.domain.repository.ChallengeRepository
import com.domain.usecase.streak.GetHasCheckedInTodayUseCase
import com.domain.usecase.streak.GetStreakStatisticsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getStreakStatisticsUseCase: GetStreakStatisticsUseCase,
    private val getHasCheckedInTodayUseCase: GetHasCheckedInTodayUseCase,
    private val preferencesRepository: PreferencesRepository,
    private val challengeRepository: ChallengeRepository
) : ViewModel() {

    private val _statsState = MutableStateFlow<UiState<StreakStatistics>>(UiState.Loading)
    val statsState: StateFlow<UiState<StreakStatistics>> = _statsState.asStateFlow()

    private val _hasCheckedInToday = MutableStateFlow(false)
    val hasCheckedInToday: StateFlow<Boolean> = _hasCheckedInToday.asStateFlow()

    val userPreferences: StateFlow<UserPreferences?> = preferencesRepository.userPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val todaysChallenges: StateFlow<List<Challenge>> = challengeRepository.getTodaysChallenges()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _statsState.value = UiState.Loading
            when (val result = getStreakStatisticsUseCase()) {
                is Result.Success -> {
                    _statsState.value = UiState.Success(result.data)
                    _hasCheckedInToday.value = getHasCheckedInTodayUseCase()
                }
                is Result.Error -> _statsState.value = UiState.Error(
                    result.exception.message ?: "Unknown error",
                    result.exception
                )
                else -> Unit
            }
        }
    }
}
