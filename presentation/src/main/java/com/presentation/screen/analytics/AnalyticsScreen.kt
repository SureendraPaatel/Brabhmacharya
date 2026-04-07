package com.presentation.screen.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.common.UiState
import com.presentation.viewmodel.AnalyticsViewModel
import com.presentation.viewmodel.MoodDistribution
import com.presentation.viewmodel.StreakChartPoint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    onNavigateToMilestoneCelebration: (Int) -> Unit = {},
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val statsState by viewModel.statsState.collectAsStateWithLifecycle()
    val milestonesState by viewModel.milestonesState.collectAsStateWithLifecycle()
    val moodDistribution by viewModel.moodDistribution.collectAsStateWithLifecycle()
    val streakChartData by viewModel.streakChartData.collectAsStateWithLifecycle()
    val latestMilestone by viewModel.latestNewMilestone.collectAsStateWithLifecycle()
    val heatmapData by viewModel.heatmapData.collectAsStateWithLifecycle()

    LaunchedEffect(latestMilestone) {
        latestMilestone?.let { days ->
            onNavigateToMilestoneCelebration(days)
            viewModel.consumeMilestone()
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val successColor = Color(0xFF4CAF50)

    Scaffold(topBar = { TopAppBar(title = { Text("📊 Analytics") }) }) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                when (val state = statsState) {
                    is UiState.Success -> {
                        val stats = state.data
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("Statistics", style = MaterialTheme.typography.titleLarge)
                                HorizontalDivider()
                                StatRow("Current Streak", "${stats.currentStreak} days 🔥")
                                StatRow("Longest Streak", "${stats.longestStreak} days 🏆")
                                StatRow("Total Successful Days", "${stats.totalSuccessfulDays} days ✅")
                                StatRow("Total Check-ins", "${stats.totalDays}")
                                StatRow("Success Rate", "${(stats.successRate * 100).toInt()}%")
                                stats.averageMood?.let {
                                    StatRow("Average Mood", String.format("%.1f/5.0", it))
                                }
                                stats.nextMilestone?.let { milestone ->
                                    StatRow("Next Milestone", "$milestone days (${stats.daysUntilMilestone} more days)")
                                }
                            }
                        }
                    }
                    is UiState.Loading -> Text("Loading...")
                    else -> Unit
                }
            }

            // Growth Journey Card
            item {
                when (val state = statsState) {
                    is UiState.Success -> {
                        val stats = state.data
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("📈 Growth Journey", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Habit Strength: ${String.format("%.1f", stats.growthPercentage)}% — Growing 1% daily",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    "Every day you practice compounds into lasting transformation.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    else -> Unit
                }
            }

            // Year Activity Heatmap
            if (heatmapData.isNotEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Year Activity", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            ActivityHeatmap(heatmapData = heatmapData, successColor = successColor)
                        }
                    }
                }
            }

            // Streak Activity Chart
            if (streakChartData.isNotEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Streak Activity (Last 30 days)", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(12.dp))
                            StreakBarChart(
                                data = streakChartData,
                                successColor = successColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                            )
                        }
                    }
                }
            }

            // Mood Distribution Chart
            if (moodDistribution.isNotEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Mood Distribution", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            moodDistribution.forEach { dist ->
                                MoodBar(distribution = dist, primaryColor = primaryColor)
                            }
                        }
                    }
                }
            }

            item {
                when (val state = milestonesState) {
                    is UiState.Success -> {
                        if (state.data.isNotEmpty()) {
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Achievements 🏅", style = MaterialTheme.typography.titleLarge)
                                    HorizontalDivider()
                                    state.data.forEach { milestone ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text("🏆", style = MaterialTheme.typography.titleMedium)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(milestone.title, style = MaterialTheme.typography.titleSmall)
                                                milestone.description?.let {
                                                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            TextButton(onClick = { onNavigateToMilestoneCelebration(milestone.days) }) {
                                                Text("🎉")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun ActivityHeatmap(
    heatmapData: Map<Long, Float>,
    successColor: Color,
    modifier: Modifier = Modifier
) {
    val inactiveColor = MaterialTheme.colorScheme.surfaceVariant
    val lowColor = successColor.copy(alpha = 0.3f)

    // Build a 53-week x 7-day grid representation
    val sortedDays = heatmapData.keys.sorted()
    val cells = sortedDays.map { day -> day to (heatmapData[day] ?: 0f) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(26),
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(cells.size) { index ->
            val intensity = cells[index].second
            val color = when {
                intensity >= 1.0f -> successColor
                intensity > 0f -> lowColor
                else -> inactiveColor
            }
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}

@Composable
private fun StreakBarChart(
    data: List<StreakChartPoint>,
    successColor: Color,
    modifier: Modifier = Modifier
) {
    val inactiveColor = MaterialTheme.colorScheme.surfaceVariant
    Canvas(modifier = modifier) {
        if (data.isEmpty()) return@Canvas
        val barWidth = (size.width / data.size) * 0.7f
        val spacing = (size.width / data.size) * 0.3f
        data.forEachIndexed { index, point ->
            val x = index * (barWidth + spacing) + spacing / 2f
            val barHeight = if (point.value > 0) size.height else size.height * INACTIVE_BAR_HEIGHT_RATIO
            val y = size.height - barHeight
            drawRect(
                color = if (point.value > 0) successColor else inactiveColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight)
            )
        }
    }
}

private const val INACTIVE_BAR_HEIGHT_RATIO = 0.15f

@Composable
private fun MoodBar(distribution: MoodDistribution, primaryColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "${distribution.mood.emoji} ${distribution.mood.label}",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.width(100.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(12.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(distribution.percentage)
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(primaryColor)
            )
        }
        Text(
            "${distribution.count}",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.width(24.dp),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
