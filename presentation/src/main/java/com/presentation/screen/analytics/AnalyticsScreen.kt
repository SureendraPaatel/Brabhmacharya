package com.presentation.screen.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.common.UiState
import com.presentation.viewmodel.AnalyticsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val statsState by viewModel.statsState.collectAsStateWithLifecycle()
    val milestonesState by viewModel.milestonesState.collectAsStateWithLifecycle()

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
                    is UiState.Loading -> CircularProgressIndicator()
                    else -> Unit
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
                                            Column {
                                                Text(milestone.title, style = MaterialTheme.typography.titleSmall)
                                                milestone.description?.let {
                                                    Text(
                                                        it,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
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
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
