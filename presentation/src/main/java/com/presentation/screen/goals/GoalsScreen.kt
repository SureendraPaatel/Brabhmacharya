package com.presentation.screen.goals

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.common.UiState
import com.domain.model.Goal
import com.domain.model.GoalCategory
import com.domain.model.GoalTemplate
import com.domain.model.GoalTemplates
import com.presentation.viewmodel.GoalsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(
    viewModel: GoalsViewModel = hiltViewModel()
) {
    val goalsState by viewModel.goalsState.collectAsStateWithLifecycle()
    val pausedGoalsState by viewModel.pausedGoalsState.collectAsStateWithLifecycle()
    val archivedGoalsState by viewModel.archivedGoalsState.collectAsStateWithLifecycle()
    val completedGoalsState by viewModel.completedGoalsState.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showTemplatesDialog by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<GoalCategory?>(null) }
    var prefillTemplate by remember { mutableStateOf<GoalTemplate?>(null) }

    val tabs = listOf("Active", "Paused", "Completed", "Archived")

    if (showCreateDialog) {
        CreateGoalDialog(
            prefill = prefillTemplate,
            onDismiss = {
                showCreateDialog = false
                prefillTemplate = null
            },
            onConfirm = { title, description, targetDays, category ->
                viewModel.createGoal(title, description, targetDays, category)
                showCreateDialog = false
                prefillTemplate = null
            }
        )
    }

    if (showTemplatesDialog) {
        GoalTemplatesDialog(
            onDismiss = { showTemplatesDialog = false },
            onSelectTemplate = { template ->
                prefillTemplate = template
                showTemplatesDialog = false
                showCreateDialog = true
            }
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("🎯 Goals") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, "Add Goal")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            when (selectedTab) {
                0 -> ActiveGoalsTab(
                    goalsState = goalsState,
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it },
                    onIncrementProgress = { viewModel.incrementProgress(it) },
                    onCompleteGoal = { viewModel.completeGoal(it) },
                    onPauseGoal = { viewModel.pauseGoal(it) },
                    onArchiveGoal = { viewModel.archiveGoal(it) },
                    onShowTemplates = { showTemplatesDialog = true }
                )
                1 -> PausedGoalsTab(
                    goalsState = pausedGoalsState,
                    onResumeGoal = { viewModel.resumeGoal(it) },
                    onArchiveGoal = { viewModel.archiveGoal(it) }
                )
                2 -> CompletedGoalsTab(goalsState = completedGoalsState)
                3 -> ArchivedGoalsTab(
                    goalsState = archivedGoalsState,
                    onRestoreGoal = { viewModel.resumeGoal(it) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActiveGoalsTab(
    goalsState: UiState<List<Goal>>,
    selectedCategory: GoalCategory?,
    onCategorySelected: (GoalCategory?) -> Unit,
    onIncrementProgress: (Long) -> Unit,
    onCompleteGoal: (Long) -> Unit,
    onPauseGoal: (Long) -> Unit,
    onArchiveGoal: (Long) -> Unit,
    onShowTemplates: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onCategorySelected(null) },
                label = { Text("All") }
            )
            GoalCategory.values().forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { onCategorySelected(if (selectedCategory == category) null else category) },
                    label = { Text("${category.emoji} ${category.displayName}") }
                )
            }
        }

        when (val state = goalsState) {
            is UiState.Success -> {
                val filteredGoals = if (selectedCategory != null) {
                    state.data.filter { it.category == selectedCategory }
                } else state.data

                if (filteredGoals.isEmpty()) {
                    EmptyGoalsPlaceholder(
                        message = if (selectedCategory != null) "No ${selectedCategory.displayName} goals" else "No active goals",
                        onShowTemplates = onShowTemplates
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            OutlinedButton(
                                onClick = onShowTemplates,
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("📋 Create from Template") }
                        }
                        items(filteredGoals, key = { it.id }) { goal ->
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { value ->
                                    if (value == SwipeToDismissBoxValue.EndToStart) {
                                        onArchiveGoal(goal.id)
                                        true
                                    } else false
                                }
                            )
                            SwipeToDismissBox(
                                state = dismissState,
                                backgroundContent = {
                                    val color by animateColorAsState(
                                        if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) Color(0xFFFF5252)
                                        else Color.Transparent,
                                        label = "swipeBg"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(color)
                                            .padding(horizontal = 16.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Text("🗄️ Archive", color = Color.White)
                                    }
                                },
                                enableDismissFromStartToEnd = false
                            ) {
                                ActiveGoalCard(
                                    goal = goal,
                                    onIncrementProgress = { onIncrementProgress(goal.id) },
                                    onCompleteGoal = { onCompleteGoal(goal.id) },
                                    onPauseGoal = { onPauseGoal(goal.id) }
                                )
                            }
                        }
                    }
                }
            }
            is UiState.Loading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { Text("Loading...") }
            else -> Unit
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PausedGoalsTab(
    goalsState: UiState<List<Goal>>,
    onResumeGoal: (Long) -> Unit,
    onArchiveGoal: (Long) -> Unit
) {
    when (val state = goalsState) {
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No paused goals", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.data, key = { it.id }) { goal ->
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { value ->
                                if (value == SwipeToDismissBoxValue.StartToEnd) {
                                    onResumeGoal(goal.id)
                                    true
                                } else false
                            }
                        )
                        SwipeToDismissBox(
                            state = dismissState,
                            backgroundContent = {
                                val color by animateColorAsState(
                                    if (dismissState.targetValue == SwipeToDismissBoxValue.StartToEnd) Color(0xFF4CAF50)
                                    else Color.Transparent,
                                    label = "swipeBg"
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(color)
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text("▶️ Resume", color = Color.White)
                                }
                            },
                            enableDismissFromEndToStart = false
                        ) {
                            PausedGoalCard(
                                goal = goal,
                                onResumeGoal = { onResumeGoal(goal.id) },
                                onArchiveGoal = { onArchiveGoal(goal.id) }
                            )
                        }
                    }
                }
            }
        }
        is UiState.Loading -> Box(
            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
        ) { Text("Loading...") }
        else -> Unit
    }
}

@Composable
private fun CompletedGoalsTab(goalsState: UiState<List<Goal>>) {
    when (val state = goalsState) {
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No completed goals yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.data, key = { it.id }) { goal ->
                        CompletedGoalCard(goal = goal)
                    }
                }
            }
        }
        is UiState.Loading -> Box(
            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
        ) { Text("Loading...") }
        else -> Unit
    }
}

@Composable
private fun ArchivedGoalsTab(
    goalsState: UiState<List<Goal>>,
    onRestoreGoal: (Long) -> Unit
) {
    when (val state = goalsState) {
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No archived goals", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.data, key = { it.id }) { goal ->
                        ArchivedGoalCard(goal = goal, onRestoreGoal = { onRestoreGoal(goal.id) })
                    }
                }
            }
        }
        is UiState.Loading -> Box(
            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
        ) { Text("Loading...") }
        else -> Unit
    }
}

@Composable
private fun EmptyGoalsPlaceholder(message: String, onShowTemplates: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("🎯", style = MaterialTheme.typography.displayMedium)
            Text(message, style = MaterialTheme.typography.titleMedium)
            Text("Tap + to create your first goal", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onShowTemplates) { Text("📋 Use a Template") }
        }
    }
}

@Composable
private fun ActiveGoalCard(
    goal: Goal,
    onIncrementProgress: () -> Unit,
    onCompleteGoal: () -> Unit,
    onPauseGoal: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${goal.category.emoji} ${goal.title}", style = MaterialTheme.typography.titleMedium)
            goal.description?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            }
            LinearProgressIndicator(progress = { goal.progressPercentage / 100f }, modifier = Modifier.fillMaxWidth())
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${goal.currentProgress}/${goal.targetDays} days", style = MaterialTheme.typography.labelMedium)
                Text("${goal.progressPercentage.toInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onPauseGoal, modifier = Modifier.weight(1f)) { Text("⏸ Pause") }
                OutlinedButton(onClick = onIncrementProgress, modifier = Modifier.weight(1f)) { Text("+1 Day") }
                if (goal.progressPercentage >= 100f) {
                    Button(onClick = onCompleteGoal, modifier = Modifier.weight(1f)) { Text("✅ Done") }
                }
            }
        }
    }
}

@Composable
private fun PausedGoalCard(goal: Goal, onResumeGoal: () -> Unit, onArchiveGoal: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${goal.category.emoji} ${goal.title}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Badge { Text("⏸") }
            }
            LinearProgressIndicator(progress = { goal.progressPercentage / 100f }, modifier = Modifier.fillMaxWidth())
            Text("${goal.currentProgress}/${goal.targetDays} days", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onResumeGoal, modifier = Modifier.weight(1f)) { Text("▶️ Resume") }
                OutlinedButton(onClick = onArchiveGoal, modifier = Modifier.weight(1f)) { Text("🗄️ Archive") }
            }
        }
    }
}

@Composable
private fun CompletedGoalCard(goal: Goal) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${goal.category.emoji} ${goal.title}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Badge { Text("✅") }
            }
            Text("${goal.targetDays} days completed", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
            goal.completedDate?.let {
                val date = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date(it))
                Text("Completed: $date", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
private fun ArchivedGoalCard(goal: Goal, onRestoreGoal: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${goal.category.emoji} ${goal.title}", style = MaterialTheme.typography.titleSmall)
                Text("${goal.currentProgress}/${goal.targetDays} days", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedButton(onClick = onRestoreGoal) { Text("Restore") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoalTemplatesDialog(
    onDismiss: () -> Unit,
    onSelectTemplate: (GoalTemplate) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Goal Templates") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GoalTemplates.all) { template ->
                    Card(onClick = { onSelectTemplate(template) }, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${template.category.emoji} ${template.title}", style = MaterialTheme.typography.titleSmall)
                            Text(template.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${template.targetDays} days • ${template.category.displayName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CreateGoalDialog(
    prefill: GoalTemplate? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, String?, Int, GoalCategory) -> Unit
) {
    var title by remember(prefill) { mutableStateOf(prefill?.title ?: "") }
    var description by remember(prefill) { mutableStateOf(prefill?.description ?: "") }
    var targetDays by remember(prefill) { mutableStateOf(prefill?.targetDays?.toString() ?: "30") }
    var selectedCategory by remember(prefill) { mutableStateOf(prefill?.category ?: GoalCategory.PERSONAL) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (prefill != null) "Create from Template" else "Create New Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { if (it.length <= 200) title = it }, label = { Text("Goal Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { if (it.length <= 500) description = it }, label = { Text("Description (optional)") }, modifier = Modifier.fillMaxWidth(), maxLines = 2)
                OutlinedTextField(value = targetDays, onValueChange = { targetDays = it.filter { c -> c.isDigit() } }, label = { Text("Target Days") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                HorizontalDivider()
                Text("Category", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    GoalCategory.values().forEach { category ->
                        FilterChip(selected = selectedCategory == category, onClick = { selectedCategory = category }, label = { Text("${category.emoji} ${category.displayName}") })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title.trim(), description.trim().ifBlank { null }, targetDays.toIntOrNull() ?: 30, selectedCategory) },
                enabled = title.isNotBlank() && (targetDays.toIntOrNull() ?: 0) > 0
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
