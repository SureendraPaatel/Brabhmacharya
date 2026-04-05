package com.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.common.Result
import com.common.UiState
import com.domain.model.Milestone
import com.domain.model.Mood
import com.domain.model.StreakStatistics
import com.domain.repository.MilestoneRepository
import com.domain.repository.StreakRepository
import com.domain.usecase.streak.GetStreakStatisticsUseCase
import com.domain.usecase.streak.GetStreaksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MoodDistribution(val mood: Mood, val count: Int, val percentage: Float)
data class StreakChartPoint(val dayLabel: String, val value: Int)

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val getStreakStatisticsUseCase: GetStreakStatisticsUseCase,
    private val getStreaksUseCase: GetStreaksUseCase,
    private val milestoneRepository: MilestoneRepository
) : ViewModel() {

    private val _statsState = MutableStateFlow<UiState<StreakStatistics>>(UiState.Loading)
    val statsState: StateFlow<UiState<StreakStatistics>> = _statsState.asStateFlow()

    private val _milestonesState = MutableStateFlow<UiState<List<Milestone>>>(UiState.Loading)
    val milestonesState: StateFlow<UiState<List<Milestone>>> = _milestonesState.asStateFlow()

    private val _moodDistribution = MutableStateFlow<List<MoodDistribution>>(emptyList())
    val moodDistribution: StateFlow<List<MoodDistribution>> = _moodDistribution.asStateFlow()

    private val _streakChartData = MutableStateFlow<List<StreakChartPoint>>(emptyList())
    val streakChartData: StateFlow<List<StreakChartPoint>> = _streakChartData.asStateFlow()

    private val _latestNewMilestone = MutableStateFlow<Int?>(null)
    val latestNewMilestone: StateFlow<Int?> = _latestNewMilestone.asStateFlow()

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
                // Surface the most recently earned milestone for celebration
                val latest = milestones.maxByOrNull { it.achievedDate }
                _latestNewMilestone.value = latest?.days
            }
        }
        viewModelScope.launch {
            getStreaksUseCase().collect { streaks ->
                buildMoodDistribution(streaks.mapNotNull { it.mood })
                buildStreakChart(streaks.sortedBy { it.date })
            }
        }
    }

    private fun buildMoodDistribution(moods: List<Mood>) {
        if (moods.isEmpty()) {
            _moodDistribution.value = emptyList()
            return
        }
        val counts = moods.groupingBy { it }.eachCount()
        val total = moods.size.toFloat()
        _moodDistribution.value = Mood.values().mapNotNull { mood ->
            val count = counts[mood] ?: return@mapNotNull null
            MoodDistribution(mood, count, count / total)
        }
    }

    private fun buildStreakChart(streaks: List<com.domain.model.Streak>) {
        val last30 = streaks.takeLast(30)
        _streakChartData.value = last30.mapIndexed { index, streak ->
            StreakChartPoint(
                dayLabel = "${index + 1}",
                value = if (streak.successful) 1 else 0
            )
        }
    }

    fun consumeMilestone() {
        _latestNewMilestone.value = null
    }
}
