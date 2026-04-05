package com.presentation.tracker

import com.domain.model.StreakStatistics

sealed class TrackerUiState {
    data object Loading : TrackerUiState()
    data class Success(
        val statistics: StreakStatistics,
        val hasCheckedInToday: Boolean
    ) : TrackerUiState()
    data class Error(val message: String) : TrackerUiState()
}

sealed class CheckInEvent {
    data object Success : CheckInEvent()
    data class Error(val message: String) : CheckInEvent()
}
