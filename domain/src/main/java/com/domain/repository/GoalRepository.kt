package com.domain.repository

import com.domain.model.Goal
import kotlinx.coroutines.flow.Flow

interface GoalRepository {
    fun getAllGoals(): Flow<List<Goal>>
    fun getActiveGoals(): Flow<List<Goal>>
    fun getCompletedGoals(): Flow<List<Goal>>
    fun getPausedGoals(): Flow<List<Goal>>
    fun getArchivedGoals(): Flow<List<Goal>>
    suspend fun getGoalById(id: Long): Goal?
    suspend fun getActiveGoalCount(): Int
    suspend fun getCompletedGoalCount(): Int
    suspend fun getTotalGoalCount(): Int
    suspend fun insertGoal(goal: Goal): Long
    suspend fun updateGoal(goal: Goal)
    suspend fun deleteGoal(goal: Goal)
    suspend fun updateProgress(goalId: Long, progress: Int)
    suspend fun completeGoal(goalId: Long)
    suspend fun incrementProgress(goalId: Long)
    suspend fun pauseGoal(goalId: Long)
    suspend fun resumeGoal(goalId: Long)
    suspend fun archiveGoal(goalId: Long)
}