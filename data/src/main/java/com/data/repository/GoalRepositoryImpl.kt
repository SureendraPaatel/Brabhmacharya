package com.data.repository

import com.common.DispatcherProvider
import com.common.now
import com.database.dao.GoalDao
import com.data.mapper.GoalMapper
import com.domain.model.Goal
import com.domain.repository.GoalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoalRepositoryImpl @Inject constructor(
    private val goalDao: GoalDao,
    private val dispatchers: DispatcherProvider
) : GoalRepository {
    
    override fun getAllGoals(): Flow<List<Goal>> {
        return goalDao.getAllGoalsFlow()
            .map { entities -> GoalMapper.toDomainList(entities) }
    }
    
    override fun getActiveGoals(): Flow<List<Goal>> {
        return goalDao.getActiveGoals()
            .map { entities -> GoalMapper.toDomainList(entities) }
    }
    
    override fun getCompletedGoals(): Flow<List<Goal>> {
        return goalDao.getCompletedGoals()
            .map { entities -> GoalMapper.toDomainList(entities) }
    }
    
    override suspend fun getGoalById(id: Long): Goal? = withContext(dispatchers.io) {
        goalDao.getGoalById(id)?.let { GoalMapper.toDomain(it) }
    }
    
    override suspend fun getActiveGoalCount(): Int = withContext(dispatchers.io) {
        goalDao.getActiveGoalCount()
    }
    
    override suspend fun getCompletedGoalCount(): Int = withContext(dispatchers.io) {
        goalDao.getCompletedGoalCount()
    }
    
    override suspend fun insertGoal(goal: Goal): Long = withContext(dispatchers.io) {
        goalDao.insertGoal(GoalMapper.toEntity(goal))
    }
    
    override suspend fun updateGoal(goal: Goal) = withContext(dispatchers.io) {
        goalDao.updateGoal(GoalMapper.toEntity(goal))
    }
    
    override suspend fun deleteGoal(goal: Goal) = withContext(dispatchers.io) {
        goalDao.deleteGoal(GoalMapper.toEntity(goal))
    }
    
    override suspend fun updateProgress(goalId: Long, progress: Int) = withContext(dispatchers.io) {
        val goal = goalDao.getGoalById(goalId)
        goal?.let {
            val updated = it.copy(
                currentProgress = progress,
                updatedAt = now()
            )
            goalDao.updateGoal(updated)
        }
        return@withContext
    }
    
    override suspend fun completeGoal(goalId: Long) = withContext(dispatchers.io) {
        val goal = goalDao.getGoalById(goalId)
        goal?.let {
            val updated = it.copy(
                completed = true,
                completedDate = now(),
                currentProgress = it.targetDays,
                updatedAt = now()
            )
            goalDao.updateGoal(updated)
        }
        return@withContext
    }
    
    override suspend fun incrementProgress(goalId: Long) = withContext(dispatchers.io) {
        val goal = goalDao.getGoalById(goalId)
        goal?.let {
            val newProgress = (it.currentProgress + 1).coerceAtMost(it.targetDays)
            val updated = it.copy(
                currentProgress = newProgress,
                completed = newProgress >= it.targetDays,
                completedDate = if (newProgress >= it.targetDays) now() else it.completedDate,
                updatedAt = now()
            )
            goalDao.updateGoal(updated)
        }
        return@withContext
    }
}