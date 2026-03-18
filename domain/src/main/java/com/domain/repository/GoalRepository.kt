package com.domain.repository

import com.domain.model.Goal
import kotlinx.coroutines.flow.Flow

interface GoalRepository {
    fun getAllGoals(): Flow<List<Goal>>
    fun getActiveGoals(): Flow<List<Goal>>
    fun getCompletedGoals(): Flow<List<Goal>>
    suspend fun getGoalById(id: Long): Goal?
    suspend fun getActiveGoalCount(): Int
    suspend fun getCompletedGoalCount(): Int
    suspend fun insertGoal(goal: Goal): Long
    suspend fun updateGoal(goal: Goal)
    suspend fun deleteGoal(goal: Goal)
    suspend fun updateProgress(goalId: Long, progress: Int)
    suspend fun completeGoal(goalId: Long)
    suspend fun incrementProgress(goalId: Long)
}