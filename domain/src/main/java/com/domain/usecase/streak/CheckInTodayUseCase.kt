package com.domain.usecase.streak

import com.common.DispatcherProvider
import com.domain.repository.StreakRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject
import com.common.Result

class CheckInTodayUseCase @Inject constructor(
    private val repository: StreakRepository,
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(
        successful: Boolean,
        notes: String? = null,
        mood: Int? = null
    ): Result<Long> = withContext(dispatchers.io) {
        try {
            val id = repository.checkInToday(successful, notes, mood)
            Result.Success(id)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
