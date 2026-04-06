package com.domain.usecase.goal

import com.common.Result
import com.common.DispatcherProvider
import com.datastore.PreferencesRepository
import com.domain.repository.GoalRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UpdateGoalProgressUseCase @Inject constructor(
    private val repository: GoalRepository,
    private val dispatchers: DispatcherProvider,
    private val preferencesRepository: PreferencesRepository
) {
    suspend operator fun invoke(goalId: Long, increment: Boolean = true): Result<Unit> = 
        withContext(dispatchers.io) {
            try {
                if (increment) {
                    repository.incrementProgress(goalId)
                    preferencesRepository.addXP(15)
                }
                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
}