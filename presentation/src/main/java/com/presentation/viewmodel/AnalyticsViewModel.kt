package com.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.common.Result
import com.common.UiState
import com.domain.model.Milestone
import com.domain.model.StreakStatistics
import com.domain.repository.MilestoneRepository
import com.domain.usecase.streak.GetStreakStatisticsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val getStreakStatisticsUseCase: GetStreakStatisticsUseCase,
    private val milestoneRepository: MilestoneRepository
) : ViewModel() {

    private val _statsState = MutableStateFlow<UiState<StreakStatistics>>(UiState.Loading)
    val statsState: StateFlow<UiState<StreakStatistics>> = _statsState.asStateFlow()

    private val _milestonesState = MutableStateFlow<UiState<List<Milestone>>>(UiState.Loading)
    val milestonesState: StateFlow<UiState<List<Milestone>>> = _milestonesState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            when (val result = getStreakStatisticsUseCase()) {
                is Result.Success -> _statsState.value = UiState.Success(result.data)
                is Result.Error -> _statsState.value = UiState.Error(
                    result.exception.message ?: "Error loading statistics",
                    result.exception
                )
                else -> Unit
            }
        }
        viewModelScope.launch {
            milestoneRepository.getAllMilestones().collect { milestones ->
                _milestonesState.value = UiState.Success(milestones)
            }
        }
    }
}
