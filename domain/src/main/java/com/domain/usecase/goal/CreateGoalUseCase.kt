package com.domain.usecase.goal

import com.common.Result
import com.common.DispatcherProvider
import com.domain.model.Goal
import com.domain.model.GoalCategory
import com.domain.repository.GoalRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CreateGoalUseCase @Inject constructor(
    private val repository: GoalRepository,
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(
        title: String,
        description: String? = null,
        targetDays: Int,
        category: GoalCategory = GoalCategory.PERSONAL,
        reminderEnabled: Boolean = false
    ): Result<Long> = withContext(dispatchers.io) {
        try {
            if (title.isBlank()) {
                return@withContext Result.Error(Exception("Title cannot be empty"))
            }
            if (targetDays <= 0) {
                return@withContext Result.Error(Exception("Target days must be positive"))
            }
            
            val goal = Goal(
                title = title.trim(),
                description = description?.trim(),
                targetDays = targetDays,
                startDate = System.currentTimeMillis(),
                category = category,
                reminderEnabled = reminderEnabled
            )
            
            val id = repository.insertGoal(goal)
            Result.Success(id)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}