package com.presentation.screen.journal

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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.common.UiState
import com.common.toDateString
import com.domain.model.Journal
import com.domain.model.Mood
import com.presentation.viewmodel.JournalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalListScreen(
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToCreate: () -> Unit,
    viewModel: JournalViewModel = hiltViewModel()
) {
    val journalsState by viewModel.journalsState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val allTags by viewModel.allTags.collectAsStateWithLifecycle()
    var isSearching by remember { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(false) }
    var selectedMoodFilter by remember { mutableStateOf<Mood?>(null) }
    var selectedTagFilter by remember { mutableStateOf<String?>(null) }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var showDateRangePicker by remember { mutableStateOf(false) }
    var dateRangeStart by remember { mutableStateOf<Long?>(null) }
    var dateRangeEnd by remember { mutableStateOf<Long?>(null) }
    val dateRangePickerState = rememberDateRangePickerState()

    if (showDateRangePicker) {
        DatePickerDialog(
            onDismissRequest = { showDateRangePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateRangeStart = dateRangePickerState.selectedStartDateMillis
                    dateRangeEnd = dateRangePickerState.selectedEndDateMillis?.plus(END_OF_DAY_OFFSET_MS)
                    showDateRangePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDateRangePicker = false }) { Text("Cancel") }
            }
        ) {
            DateRangePicker(state = dateRangePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { if (!isSearching) Text("📝 Journal") },
                actions = {
                    if (isSearching) {
                        TextField(
                            value = searchQuery,
                            onValueChange = viewModel::onSearchQueryChanged,
                            placeholder = { Text("Search journals...") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        TextButton(onClick = {
                            isSearching = false
                            viewModel.onSearchQueryChanged("")
                        }) { Text("Cancel") }
                    } else {
                        IconButton(onClick = { isSearching = true }) {
                            Icon(Icons.Default.Search, "Search")
                        }
                        IconButton(onClick = { showFilters = !showFilters }) {
                            Icon(
                                Icons.Default.FilterList,
                                contentDescription = "Filters",
                                tint = if (selectedMoodFilter != null || showFavoritesOnly || dateRangeStart != null || selectedTagFilter != null)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToCreate) {
                Icon(Icons.Default.Add, "Add Journal")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (showFilters) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Filters", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = showFavoritesOnly,
                            onClick = { showFavoritesOnly = !showFavoritesOnly },
                            label = { Text("❤️ Favorites") }
                        )
                        FilterChip(
                            selected = selectedMoodFilter == null,
                            onClick = { selectedMoodFilter = null },
                            label = { Text("All Moods") }
                        )
                        Mood.values().forEach { mood ->
                            FilterChip(
                                selected = selectedMoodFilter == mood,
                                onClick = {
                                    selectedMoodFilter = if (selectedMoodFilter == mood) null else mood
                                },
                                label = { Text("${mood.emoji} ${mood.label}") }
                            )
                        }
                        FilterChip(
                            selected = dateRangeStart != null,
                            onClick = { showDateRangePicker = true },
                            label = {
                                Text(
                                    if (dateRangeStart != null) "📅 ${dateRangeStart!!.toDateString()}–${dateRangeEnd?.toDateString() ?: ""}"
                                    else "📅 Date Range"
                                )
                            }
                        )
                        if (dateRangeStart != null) {
                            FilterChip(
                                selected = false,
                                onClick = { dateRangeStart = null; dateRangeEnd = null },
                                label = { Text("Clear Date ✕") }
                            )
                        }
                    }
                    if (allTags.isNotEmpty()) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Tags:",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                            FilterChip(
                                selected = selectedTagFilter == null,
                                onClick = { selectedTagFilter = null },
                                label = { Text("All") }
                            )
                            allTags.forEach { tag ->
                                FilterChip(
                                    selected = selectedTagFilter == tag,
                                    onClick = { selectedTagFilter = if (selectedTagFilter == tag) null else tag },
                                    label = { Text("#$tag") }
                                )
                            }
                        }
                    }
                }
            }

            when (val state = journalsState) {
                is UiState.Loading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
                is UiState.Success -> {
                    val filtered = state.data.let { journals ->
                        var result = journals
                        if (showFavoritesOnly) result = result.filter { it.isFavorite }
                        if (selectedMoodFilter != null) result = result.filter { it.mood == selectedMoodFilter }
                        if (selectedTagFilter != null) result = result.filter { selectedTagFilter in it.tags }
                        if (dateRangeStart != null) result = result.filter { it.date >= dateRangeStart!! }
                        if (dateRangeEnd != null) result = result.filter { it.date <= dateRangeEnd!! }
                        result
                    }

                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("📝", style = MaterialTheme.typography.displayMedium)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    if (state.data.isEmpty()) "No journal entries yet" else "No entries match your filters",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    if (state.data.isEmpty()) "Tap + to add your first entry" else "Try adjusting your filters",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filtered, key = { it.id }) { journal ->
                                JournalCard(
                                    journal = journal,
                                    onCardClick = { onNavigateToDetail(journal.id) },
                                    onFavoriteToggle = { viewModel.toggleFavorite(journal.id) }
                                )
                            }
                        }
                    }
                }
                is UiState.Error -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Error: ${state.message}")
                }
                else -> Unit
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JournalCard(
    journal: Journal,
    onCardClick: () -> Unit,
    onFavoriteToggle: () -> Unit
) {
    Card(onClick = onCardClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(journal.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text(
                        journal.date.toDateString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    journal.mood?.let { Text(it.emoji, style = MaterialTheme.typography.titleMedium) }
                    IconButton(onClick = onFavoriteToggle) {
                        Icon(
                            if (journal.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (journal.isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                journal.content,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                overflow = TextOverflow.Ellipsis
            )
            if (journal.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    journal.tags.take(3).forEach { tag ->
                        SuggestionChip(
                            onClick = {},
                            label = { Text("#$tag", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }
    }
}

private const val END_OF_DAY_OFFSET_MS = 86_399_999L
