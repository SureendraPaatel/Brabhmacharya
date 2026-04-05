package com.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.common.Result
import com.domain.usecase.goal.GetActiveGoalsUseCase
import com.domain.usecase.journal.GetJournalsUseCase
import com.domain.usecase.streak.GetHasCheckedInTodayUseCase
import com.domain.usecase.streak.GetStreakStatisticsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getStreakStatistics: GetStreakStatisticsUseCase,
    private val getHasCheckedInToday: GetHasCheckedInTodayUseCase,
    private val getActiveGoals: GetActiveGoalsUseCase,
    private val getJournals: GetJournalsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    /** Kept so refresh() can cancel a still-running load before starting a new one. */
    private var loadJob: Job? = null

    init {
        loadDashboardData()
    }

    /**
     * All database / repository work is dispatched to IO.
     * The combine() merges:
     *  - two one-shot suspend fns (wrapped in flow{}) for statistics & check-in status
     *  - two live Room Flows for goals and journals
     * Because the one-shot flows complete after their first emission, subsequent
     * emissions from the live flows re-use the last-known statistics value — which
     * is the correct behaviour for a dashboard (stats refresh only on explicit refresh()).
     */
    private fun loadDashboardData() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = DashboardUiState.Loading
            try {
                combine(
                    flow { emit(getStreakStatistics()) },
                    flow { emit(getHasCheckedInToday()) },
                    getActiveGoals().map { it.take(3) },
                    getJournals().map { it.take(3) }
                ) { statsResult, hasCheckedIn, goals, journals ->
                    when (statsResult) {
                        is Result.Success -> DashboardUiState.Success(
                            statistics = statsResult.data,
                            hasCheckedInToday = hasCheckedIn,
                            activeGoals = goals,
                            recentJournals = journals
                        )
                        is Result.Error -> DashboardUiState.Error(
                            statsResult.message ?: "Failed to load dashboard"
                        )
                        is Result.Loading -> DashboardUiState.Loading
                    }
                }.collect { state ->
                    _uiState.value = state
                }
            } catch (e: Exception) {
                _uiState.value = DashboardUiState.Error("Error loading dashboard: ${e.message}")
            }
        }
    }

    fun refresh() {
        loadDashboardData()
    }
}
