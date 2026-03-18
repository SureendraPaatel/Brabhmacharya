package com.domain.usecase.journal

import com.common.DispatcherProvider
import com.common.Result
import com.domain.model.Journal
import com.domain.model.Mood
import com.domain.repository.JournalRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CreateJournalUseCase @Inject constructor(
    private val repository: JournalRepository,
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(
        title: String,
        content: String,
        mood: Int? = null,
        tags: List<String> = emptyList()
    ): Result<Long> = withContext(dispatchers.io) {
        try {
            if (title.isBlank()) {
                return@withContext Result.Error(Exception("Title cannot be empty"))
            }
            if (content.isBlank()) {
                return@withContext Result.Error(Exception("Content cannot be empty"))
            }
            
            val journal = Journal(
                title = title.trim(),
                content = content.trim(),
                date = System.currentTimeMillis(),
                mood = mood?.let { Mood.fromValue(it) },
                tags = tags
            )
            
            val id = repository.insertJournal(journal)
            Result.Success(id)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}