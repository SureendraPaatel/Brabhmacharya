package com.domain.usecase.goal

import com.common.DispatcherProvider
import com.common.Result
import com.domain.repository.GoalRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ArchiveGoalUseCase @Inject constructor(
    private val repository: GoalRepository,
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(goalId: Long): Result<Unit> = withContext(dispatchers.io) {
        try {
            repository.archiveGoal(goalId)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
