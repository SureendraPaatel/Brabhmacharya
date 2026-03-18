package com.domain.usecase.goal

import com.common.Result
import com.common.DispatcherProvider
import com.domain.repository.GoalRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UpdateGoalProgressUseCase @Inject constructor(
    private val repository: GoalRepository,
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(goalId: Long, increment: Boolean = true): Result<Unit> = 
        withContext(dispatchers.io) {
            try {
                if (increment) {
                    repository.incrementProgress(goalId)
                }
                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
}