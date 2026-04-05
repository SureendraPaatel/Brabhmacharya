package com.presentation.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.domain.usecase.streak.GetStreakStatisticsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.common.Result
import javax.inject.Inject

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val getStreakStatistics: GetStreakStatisticsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<AnalyticsUiState>(AnalyticsUiState.Loading)
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch(Dispatchers.IO) {
            when (val result = getStreakStatistics()) {
                is Result.Success -> {
                    _uiState.value = AnalyticsUiState.Success(result.data)
                }
                is Result.Error -> {
                    _uiState.value = AnalyticsUiState.Error(
                        result.message ?: "Failed to load analytics"
                    )
                }
                else -> {}
            }
        }
    }
}
