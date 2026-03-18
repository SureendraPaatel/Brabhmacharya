package com.domain.usecase.journal

import com.domain.model.Journal
import com.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchJournalsUseCase @Inject constructor(
    private val repository: JournalRepository
) {
    operator fun invoke(query: String): Flow<List<Journal>> {
        return repository.searchJournals(query)
    }
}