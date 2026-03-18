package com.domain.usecase.streak

import com.common.DispatcherProvider
import com.domain.model.StreakStatistics
import com.domain.repository.StreakRepository
import com.common.Result
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetStreakStatisticsUseCase @Inject constructor(
    private val repository: StreakRepository,
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(): Result<StreakStatistics> = withContext(dispatchers.io) {
        try {
            val statistics = repository.getStatistics()
            Result.Success(statistics)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}