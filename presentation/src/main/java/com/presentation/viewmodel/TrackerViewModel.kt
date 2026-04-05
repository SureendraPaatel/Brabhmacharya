package com.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.common.Result
import com.common.UiState
import com.domain.model.StreakStatistics
import com.domain.usecase.streak.CheckInTodayUseCase
import com.domain.usecase.streak.GetHasCheckedInTodayUseCase
import com.domain.usecase.streak.GetStreakStatisticsUseCase
import com.domain.usecase.streak.GetStreaksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class TrackerViewModel @Inject constructor(
    private val getStreakStatisticsUseCase: GetStreakStatisticsUseCase,
    private val getHasCheckedInTodayUseCase: GetHasCheckedInTodayUseCase,
    private val checkInTodayUseCase: CheckInTodayUseCase,
    private val getStreaksUseCase: GetStreaksUseCase
) : ViewModel() {

    private val _statsState = MutableStateFlow<UiState<StreakStatistics>>(UiState.Loading)
    val statsState: StateFlow<UiState<StreakStatistics>> = _statsState.asStateFlow()

    private val _hasCheckedInToday = MutableStateFlow(false)
    val hasCheckedInToday: StateFlow<Boolean> = _hasCheckedInToday.asStateFlow()

    private val _checkInResult = MutableStateFlow<UiState<Long>>(UiState.Idle)
    val checkInResult: StateFlow<UiState<Long>> = _checkInResult.asStateFlow()

    private val _streaksForCurrentMonth = MutableStateFlow<Set<Int>>(emptySet())
    val streaksForCurrentMonth: StateFlow<Set<Int>> = _streaksForCurrentMonth.asStateFlow()

    init {
        loadData()
        loadMonthStreaks(Calendar.getInstance())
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

    fun loadMonthStreaks(calendar: Calendar) {
        viewModelScope.launch {
            val start = (calendar.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val end = (calendar.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }.timeInMillis
            getStreaksUseCase().collect { streaks ->
                val successDays = streaks
                    .filter { it.successful && it.date in start..end }
                    .map { streak ->
                        Calendar.getInstance().apply { timeInMillis = streak.date }
                            .get(Calendar.DAY_OF_MONTH)
                    }
                    .toSet()
                _streaksForCurrentMonth.value = successDays
            }
        }
    }

    fun checkIn(successful: Boolean, notes: String?, mood: Int?) {
        viewModelScope.launch {
            _checkInResult.value = UiState.Loading
            when (val result = checkInTodayUseCase(successful, notes, mood)) {
                is Result.Success -> {
                    _checkInResult.value = UiState.Success(result.data)
                    loadData()
                    loadMonthStreaks(Calendar.getInstance())
                }
                is Result.Error -> _checkInResult.value = UiState.Error(
                    result.exception.message ?: "Check-in failed",
                    result.exception
                )
                else -> Unit
            }
        }
    }
}
