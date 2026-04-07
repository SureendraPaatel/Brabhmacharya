package com.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.common.Result
import com.common.UiState
import com.domain.model.Milestone
import com.domain.model.Mood
import com.domain.model.Streak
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
import java.util.Calendar
import javax.inject.Inject

data class MoodDistribution(val mood: Mood, val count: Int, val percentage: Float)
data class StreakChartPoint(val dayLabel: String, val value: Int)

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val getStreakStatisticsUseCase: GetStreakStatisticsUseCase,
    private val getStreaksUseCase: GetStreaksUseCase,
    private val milestoneRepository: MilestoneRepository,
    private val streakRepository: StreakRepository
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

    private val _heatmapData = MutableStateFlow<Map<Long, Float>>(emptyMap())
    val heatmapData: StateFlow<Map<Long, Float>> = _heatmapData.asStateFlow()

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
                val latest = milestones.maxByOrNull { it.achievedDate }
                _latestNewMilestone.value = latest?.days
            }
        }
        viewModelScope.launch {
            getStreaksUseCase().collect { streaks ->
                buildMoodDistribution(streaks.mapNotNull { it.mood })
                buildStreakChart(streaks.sortedBy { it.date })
                buildHeatmap(streaks)
            }
        }
        viewModelScope.launch {
            loadYearHeatmap()
        }
    }

    private suspend fun loadYearHeatmap() {
        val cal = Calendar.getInstance()
        val yearEnd = cal.timeInMillis
        cal.set(Calendar.DAY_OF_YEAR, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val yearStart = cal.timeInMillis
        streakRepository.getStreaksByDateRange(yearStart, yearEnd).collect { streaks ->
            buildHeatmap(streaks)
        }
    }

    private fun buildHeatmap(streaks: List<Streak>) {
        val map = mutableMapOf<Long, Float>()
        streaks.forEach { streak ->
            val dayStart = streak.date
            map[dayStart] = if (streak.successful) 1.0f else 0.3f
        }
        _heatmapData.value = map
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

    private fun buildStreakChart(streaks: List<Streak>) {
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
