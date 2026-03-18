package com.domain.usecase.goal

import com.common.DispatcherProvider
import com.domain.repository.GoalRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject
import com.common.Result

class CompleteGoalUseCase @Inject constructor(
    private val repository: GoalRepository,
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(goalId: Long): Result<Unit> = withContext(dispatchers.io) {
        try {
            repository.completeGoal(goalId)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}