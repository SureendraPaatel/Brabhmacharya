package com.presentation.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.domain.model.Journal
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
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JournalViewModel @Inject constructor(
    private val getJournals: GetJournalsUseCase,
    private val createJournal: CreateJournalUseCase,
    private val updateJournal: UpdateJournalUseCase,
    private val deleteJournal: DeleteJournalUseCase,
    private val searchJournals: SearchJournalsUseCase
) : ViewModel() {
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    val journals: StateFlow<List<Journal>> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isBlank()) {
                getJournals()
            } else {
                searchJournals(query)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
    
    fun createEntry(title: String, content: String, mood: Int? = null) {
        viewModelScope.launch {
            createJournal(title, content, mood)
        }
    }
    
    fun deleteEntry(journal: Journal) {
        viewModelScope.launch {
            deleteJournal(journal)
        }
    }
}