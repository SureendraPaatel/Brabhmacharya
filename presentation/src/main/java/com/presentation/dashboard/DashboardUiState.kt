package com.presentation.dashboard

import com.domain.model.Goal
import com.domain.model.Journal
import com.domain.model.StreakStatistics

sealed class DashboardUiState {
    data object Loading : DashboardUiState()
    data class Success(
        val statistics: StreakStatistics,
        val hasCheckedInToday: Boolean,
        val activeGoals: List<Goal>,
        val recentJournals: List<Journal>
    ) : DashboardUiState()
    data class Error(val message: String) : DashboardUiState()
}