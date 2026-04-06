package com.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.common.Result
import com.common.UiState
import com.domain.model.Journal
import com.domain.model.Mood
import com.domain.usecase.journal.CreateJournalUseCase
import com.domain.usecase.journal.DeleteJournalUseCase
import com.domain.usecase.journal.GetJournalsUseCase
import com.domain.usecase.journal.SearchJournalsUseCase
import com.domain.usecase.journal.UpdateJournalUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JournalViewModel @Inject constructor(
    private val getJournalsUseCase: GetJournalsUseCase,
    private val searchJournalsUseCase: SearchJournalsUseCase,
    private val createJournalUseCase: CreateJournalUseCase,
    private val updateJournalUseCase: UpdateJournalUseCase,
    private val deleteJournalUseCase: DeleteJournalUseCase
) : ViewModel() {

    private val _journalsState = MutableStateFlow<UiState<List<Journal>>>(UiState.Loading)
    val journalsState: StateFlow<UiState<List<Journal>>> = _journalsState.asStateFlow()

    private val _selectedJournalState = MutableStateFlow<UiState<Journal>>(UiState.Idle)
    val selectedJournalState: StateFlow<UiState<Journal>> = _selectedJournalState.asStateFlow()

    private val _saveResult = MutableStateFlow<UiState<Long>>(UiState.Idle)
    val saveResult: StateFlow<UiState<Long>> = _saveResult.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    /** All unique tags collected across every journal — used for autocomplete and tag filtering. */
    val allTags: StateFlow<List<String>> = _journalsState
        .map { state ->
            (state as? UiState.Success)?.data
                ?.flatMap { it.tags }
                ?.distinct()
                ?.sorted()
                ?: emptyList()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var _currentJournal: Journal? = null

    init {
        observeJournals()
    }

    private fun observeJournals() {
        viewModelScope.launch {
            _searchQuery
                .debounce(300)
                .distinctUntilChanged()
                .flatMapLatest { query ->
                    if (query.isBlank()) getJournalsUseCase() else searchJournalsUseCase(query)
                }
                .collect { journals ->
                    _journalsState.value = UiState.Success(journals)
                }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun loadJournal(id: Long) {
        viewModelScope.launch {
            _selectedJournalState.value = UiState.Loading
            val journals = (_journalsState.value as? UiState.Success)?.data
            val journal = journals?.find { it.id == id }
            if (journal != null) {
                _currentJournal = journal
                _selectedJournalState.value = UiState.Success(journal)
            } else {
                _selectedJournalState.value = UiState.Error("Journal not found")
            }
        }
    }

    fun createJournal(title: String, content: String, mood: Int?, tags: List<String>) {
        viewModelScope.launch {
            _saveResult.value = UiState.Loading
            when (val result = createJournalUseCase(title, content, mood, tags)) {
                is Result.Success -> _saveResult.value = UiState.Success(result.data)
                is Result.Error -> _saveResult.value = UiState.Error(
                    result.exception.message ?: "Failed to create journal",
                    result.exception
                )
                else -> Unit
            }
        }
    }

    fun updateJournal(id: Long, title: String, content: String, mood: Int?, tags: List<String>) {
        viewModelScope.launch {
            _saveResult.value = UiState.Loading
            val existing = _currentJournal ?: return@launch
            val updated = existing.copy(
                title = title,
                content = content,
                tags = tags,
                mood = mood?.let { Mood.fromValue(it) },
                updatedAt = System.currentTimeMillis()
            )
            when (val result = updateJournalUseCase(updated)) {
                is Result.Success -> _saveResult.value = UiState.Success(id)
                is Result.Error -> _saveResult.value = UiState.Error(
                    result.exception.message ?: "Failed to update",
                    result.exception
                )
                else -> Unit
            }
        }
    }

    fun deleteJournal() {
        viewModelScope.launch {
            val journal = _currentJournal ?: return@launch
            deleteJournalUseCase(journal)
        }
    }

    fun toggleFavorite(id: Long) {
        viewModelScope.launch {
            val journals = (_journalsState.value as? UiState.Success)?.data ?: return@launch
            val journal = journals.find { it.id == id } ?: return@launch
            val updated = journal.copy(isFavorite = !journal.isFavorite)
            updateJournalUseCase(updated)
        }
    }
}
