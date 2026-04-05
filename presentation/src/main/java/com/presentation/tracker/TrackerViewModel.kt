package com.presentation.tracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.common.Result
import com.domain.usecase.streak.CheckInTodayUseCase
import com.domain.usecase.streak.GetHasCheckedInTodayUseCase
import com.domain.usecase.streak.GetStreakStatisticsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TrackerViewModel @Inject constructor(
    private val getStreakStatistics: GetStreakStatisticsUseCase,
    private val checkInToday: CheckInTodayUseCase,
    private val getHasCheckedInToday: GetHasCheckedInTodayUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<TrackerUiState>(TrackerUiState.Loading)
    val uiState: StateFlow<TrackerUiState> = _uiState.asStateFlow()

    private val _checkInEvent = MutableSharedFlow<CheckInEvent>()
    val checkInEvent: SharedFlow<CheckInEvent> = _checkInEvent.asSharedFlow()

    private var loadJob: Job? = null

    init {
        loadData()
    }

    private fun loadData() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = TrackerUiState.Loading

            when (val result = getStreakStatistics()) {
                is Result.Success -> {
                    val hasCheckedIn = getHasCheckedInToday()
                    _uiState.value = TrackerUiState.Success(
                        statistics = result.data,
                        hasCheckedInToday = hasCheckedIn
                    )
                }
                is Result.Error -> {
                    _uiState.value = TrackerUiState.Error(
                        result.message ?: "Failed to load statistics"
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun checkIn(successful: Boolean, notes: String? = null, mood: Int? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            when (val result = checkInToday(successful, notes, mood)) {
                is Result.Success -> {
                    _checkInEvent.emit(CheckInEvent.Success)
                    loadData()
                }
                is Result.Error -> {
                    _checkInEvent.emit(CheckInEvent.Error(result.message ?: "Failed to check in"))
                }
                is Result.Loading -> {}
            }
        }
    }
}

