package com.database.dao

import androidx.room.*
import com.database.entity.MilestoneEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MilestoneDao {
    
    @Query("SELECT * FROM milestones ORDER BY achieved_date DESC")
    fun getAllMilestonesFlow(): Flow<List<MilestoneEntity>>
    
    @Query("SELECT * FROM milestones WHERE days = :days LIMIT 1")
    suspend fun getMilestoneByDays(days: Int): MilestoneEntity?
    
    @Query("SELECT MAX(days) FROM milestones")
    suspend fun getHighestMilestone(): Int?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestone(milestone: MilestoneEntity): Long
    
    @Delete
    suspend fun deleteMilestone(milestone: MilestoneEntity)
    
    @Query("DELETE FROM milestones")
    suspend fun deleteAllMilestones()
}