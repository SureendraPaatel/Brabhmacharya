package com.domain.usecase.journal

import com.common.DispatcherProvider
import com.common.Result
import com.domain.model.Journal
import com.domain.repository.JournalRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UpdateJournalUseCase @Inject constructor(
    private val repository: JournalRepository,
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(journal: Journal): Result<Unit> = withContext(dispatchers.io) {
        try {
            repository.updateJournal(journal.copy(updatedAt = System.currentTimeMillis()))
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}