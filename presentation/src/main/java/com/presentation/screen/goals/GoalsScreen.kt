package com.presentation.screen.goals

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
import androidx.compose.material3.CircularProgressIndicator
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
    var showCreateDialog by remember { mutableStateOf(false) }
    var showTemplatesDialog by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<GoalCategory?>(null) }
    var prefillTemplate by remember { mutableStateOf<GoalTemplate?>(null) }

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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All") }
                )
                GoalCategory.values().forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = if (selectedCategory == category) null else category },
                        label = { Text("${category.emoji} ${category.displayName}") }
                    )
                }
            }

            when (val state = goalsState) {
                is UiState.Success -> {
                    val filteredGoals = if (selectedCategory != null) {
                        state.data.filter { it.category == selectedCategory }
                    } else {
                        state.data
                    }

                    if (filteredGoals.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("🎯", style = MaterialTheme.typography.displayMedium)
                                Text(
                                    if (selectedCategory != null) "No ${selectedCategory!!.displayName} goals"
                                    else "No goals yet",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text("Tap + to create your first goal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(onClick = { showTemplatesDialog = true }) {
                                    Text("📋 Use a Template")
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                OutlinedButton(
                                    onClick = { showTemplatesDialog = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("📋 Create from Template")
                                }
                            }
                            items(filteredGoals, key = { it.id }) { goal ->
                                GoalCard(
                                    goal = goal,
                                    onIncrementProgress = { viewModel.incrementProgress(goal.id) },
                                    onCompleteGoal = { viewModel.completeGoal(goal.id) }
                                )
                            }
                        }
                    }
                }
                is UiState.Loading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }
                else -> Unit
            }
        }
    }
}

@Composable
private fun GoalCard(
    goal: Goal,
    onIncrementProgress: () -> Unit,
    onCompleteGoal: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = if (goal.completed) CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ) else CardDefaults.cardColors()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${goal.category.emoji} ${goal.title}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    goal.description?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                }
                if (goal.completed) {
                    Badge { Text("✅") }
                }
            }
            LinearProgressIndicator(
                progress = { goal.progressPercentage / 100f },
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${goal.currentProgress}/${goal.targetDays} days", style = MaterialTheme.typography.labelMedium)
                Text(
                    "${goal.progressPercentage.toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (!goal.completed) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onIncrementProgress, modifier = Modifier.weight(1f)) {
                        Text("+1 Day")
                    }
                    if (goal.progressPercentage >= 100f) {
                        Button(onClick = onCompleteGoal, modifier = Modifier.weight(1f)) {
                            Text("Complete!")
                        }
                    }
                }
            }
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
                    Card(
                        onClick = { onSelectTemplate(template) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "${template.category.emoji} ${template.title}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                template.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "${template.targetDays} days • ${template.category.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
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
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 200) title = it },
                    label = { Text("Goal Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= 500) description = it },
                    label = { Text("Description (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
                OutlinedTextField(
                    value = targetDays,
                    onValueChange = { targetDays = it.filter { c -> c.isDigit() } },
                    label = { Text("Target Days") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider()
                Text("Category", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    GoalCategory.values().forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text("${category.emoji} ${category.displayName}") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        title.trim(),
                        description.trim().ifBlank { null },
                        targetDays.toIntOrNull() ?: 30,
                        selectedCategory
                    )
                },
                enabled = title.isNotBlank() && (targetDays.toIntOrNull() ?: 0) > 0
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
