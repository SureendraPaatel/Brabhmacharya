package com.presentation.screen.dashboard

import androidx.compose.animation.animateContentSize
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.common.UiState
import com.domain.model.Challenge
import com.domain.model.DailyQuotes
import com.domain.model.Mood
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
    val userPreferences by viewModel.userPreferences.collectAsStateWithLifecycle()
    val todaysChallenges by viewModel.todaysChallenges.collectAsStateWithLifecycle()
    val dailyQuote = remember { DailyQuotes.getDailyQuote() }

    var showCheckInDialog by remember { mutableStateOf(false) }

    if (showCheckInDialog) {
        CheckInDialog(
            onDismiss = { showCheckInDialog = false },
            onCheckIn = { mood, notes ->
                viewModel.checkIn(true, notes.ifBlank { null }, mood?.value)
                showCheckInDialog = false
            }
        )
    }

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
                DailyQuoteCard(quote = dailyQuote.text, author = dailyQuote.author)
            }

            item {
                when (val state = statsState) {
                    is UiState.Success -> {
                        val stats = state.data
                        HabitStrengthCard(
                            growthPercentage = stats.growthPercentage,
                            currentStreak = stats.currentStreak,
                            totalXP = userPreferences?.totalXP ?: 0,
                            level = userPreferences?.level ?: 1
                        )
                    }
                    else -> Unit
                }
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
                    is UiState.Loading -> Text("Loading...")
                    else -> Unit
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Today's Check-in", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (hasCheckedInToday) {
                            Text("✅ You've checked in today!", color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(onClick = onNavigateToTracker, modifier = Modifier.fillMaxWidth()) {
                                Text("📅 View Tracker & Calendar")
                            }
                        } else {
                            Button(onClick = { showCheckInDialog = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("Check In Now")
                            }
                        }
                    }
                }
            }

            if (todaysChallenges.isNotEmpty()) {
                item {
                    DailyChallengesCard(challenges = todaysChallenges)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CheckInDialog(
    onDismiss: () -> Unit,
    onCheckIn: (Mood?, String) -> Unit
) {
    var selectedMood by remember { mutableStateOf<Mood?>(null) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Today's Check-in 🔥") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("How are you feeling today?", style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Mood.values().forEach { mood ->
                        FilterChip(
                            selected = selectedMood == mood,
                            onClick = { selectedMood = if (selectedMood == mood) null else mood },
                            label = { Text(mood.emoji) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(onClick = { onCheckIn(selectedMood, notes) }) {
                Text("✅ Mark Successful")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun HabitStrengthCard(
    growthPercentage: Double,
    currentStreak: Int,
    totalXP: Int,
    level: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("🏆 Habit Strength", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(
                "${String.format("%.1f", growthPercentage)}%",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            LinearProgressIndicator(
                progress = { (growthPercentage.toFloat() / 200f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Streak", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                    Text("🔥 $currentStreak days", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Level $level", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                    Text("⭐ $totalXP XP", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
    }
}

@Composable
private fun DailyChallengesCard(challenges: List<Challenge>) {
    var expanded by remember { mutableStateOf(true) }

    Card(modifier = Modifier.fillMaxWidth().animateContentSize()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("⚡ Today's Challenges", style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (expanded) "Collapse" else "Expand"
                    )
                }
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                challenges.forEach { challenge ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(checked = challenge.completed, onCheckedChange = null, enabled = false)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(challenge.title, style = MaterialTheme.typography.bodyMedium)
                            Text(challenge.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("+${challenge.xpReward} XP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyQuoteCard(quote: String, author: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("💬 Daily Wisdom", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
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
