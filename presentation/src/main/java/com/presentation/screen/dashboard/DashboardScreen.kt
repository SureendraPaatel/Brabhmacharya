package com.presentation.screen.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.common.UiState
import com.domain.model.DailyQuotes
import com.presentation.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToTracker: () -> Unit,
    onNavigateToJournal: () -> Unit,
    onNavigateToGoals: () -> Unit,
    onNavigateToResources: () -> Unit,
    onNavigateToSettings: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val statsState by viewModel.statsState.collectAsStateWithLifecycle()
    val hasCheckedInToday by viewModel.hasCheckedInToday.collectAsStateWithLifecycle()
    val dailyQuote = remember { DailyQuotes.getDailyQuote() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🕉️ Brahmacharya") },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                DailyQuoteCard(
                    quote = dailyQuote.text,
                    author = dailyQuote.author
                )
            }

            item {
                when (val state = statsState) {
                    is UiState.Success -> {
                        val stats = state.data
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Current Streak 🔥", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${stats.currentStreak} days",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Column {
                                        Text("Best", style = MaterialTheme.typography.labelMedium)
                                        Text("${stats.longestStreak}", style = MaterialTheme.typography.titleMedium)
                                    }
                                    Column {
                                        Text("Success", style = MaterialTheme.typography.labelMedium)
                                        Text("${(stats.successRate * 100).toInt()}%", style = MaterialTheme.typography.titleMedium)
                                    }
                                    Column {
                                        Text("Total Days", style = MaterialTheme.typography.labelMedium)
                                        Text("${stats.totalDays}", style = MaterialTheme.typography.titleMedium)
                                    }
                                }
                            }
                        }
                    }
                    is UiState.Loading -> CircularProgressIndicator()
                    else -> Unit
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Today's Check-in", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (hasCheckedInToday) {
                            Text("✅ You've already checked in today!", color = MaterialTheme.colorScheme.primary)
                        } else {
                            Button(onClick = onNavigateToTracker, modifier = Modifier.fillMaxWidth()) {
                                Text("Check In Now")
                            }
                        }
                    }
                }
            }

            item {
                Text("Quick Actions", style = MaterialTheme.typography.titleMedium)
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onNavigateToJournal, modifier = Modifier.weight(1f)) {
                        Text("📝 Journal")
                    }
                    OutlinedButton(onClick = onNavigateToGoals, modifier = Modifier.weight(1f)) {
                        Text("🎯 Goals")
                    }
                }
            }
            item {
                OutlinedButton(onClick = onNavigateToResources, modifier = Modifier.fillMaxWidth()) {
                    Text("📚 Learning Resources")
                }
            }
        }
    }
}

@Composable
private fun DailyQuoteCard(quote: String, author: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "💬 Daily Wisdom",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "\"$quote\"",
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "— $author",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
            )
        }
    }
}
