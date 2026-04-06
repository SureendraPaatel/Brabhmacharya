package com.database.dao

import androidx.room.*
import com.database.entity.GoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
    
    @Query("SELECT * FROM goals ORDER BY created_at DESC")
    fun getAllGoalsFlow(): Flow<List<GoalEntity>>
    
    @Query("SELECT * FROM goals WHERE id = :id")
    suspend fun getGoalById(id: Long): GoalEntity?
    
    @Query("SELECT * FROM goals WHERE completed = 0 AND status = 'ACTIVE' ORDER BY target_date ASC")
    fun getActiveGoals(): Flow<List<GoalEntity>>
    
    @Query("SELECT * FROM goals WHERE completed = 1 ORDER BY completed_date DESC")
    fun getCompletedGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE status = 'PAUSED' ORDER BY paused_date DESC")
    fun getPausedGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE status = 'ARCHIVED' ORDER BY archived_date DESC")
    fun getArchivedGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE status IN ('ACTIVE', 'PAUSED') AND completed = 0 ORDER BY created_at DESC")
    fun getInProgressGoals(): Flow<List<GoalEntity>>
    
    @Query("SELECT COUNT(*) FROM goals WHERE completed = 0 AND status = 'ACTIVE'")
    suspend fun getActiveGoalCount(): Int
    
    @Query("SELECT COUNT(*) FROM goals WHERE completed = 1")
    suspend fun getCompletedGoalCount(): Int

    @Query("SELECT COUNT(*) FROM goals")
    suspend fun getTotalGoalCount(): Int
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity): Long
    
    @Update
    suspend fun updateGoal(goal: GoalEntity)
    
    @Delete
    suspend fun deleteGoal(goal: GoalEntity)
    
    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun deleteGoalById(id: Long)
    
    @Query("DELETE FROM goals")
    suspend fun deleteAllGoals()
}