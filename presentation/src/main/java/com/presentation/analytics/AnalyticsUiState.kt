package com.presentation.analytics

import com.domain.model.StreakStatistics

sealed class AnalyticsUiState {
    data object Loading : AnalyticsUiState()
    data class Success(val statistics: StreakStatistics) : AnalyticsUiState()
    data class Error(val message: String) : AnalyticsUiState()
}
