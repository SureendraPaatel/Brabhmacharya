package com.domain.repository

import com.domain.model.Milestone
import kotlinx.coroutines.flow.Flow

interface MilestoneRepository {
    fun getAllMilestones(): Flow<List<Milestone>>
    suspend fun getMilestoneByDays(days: Int): Milestone?
    suspend fun getHighestMilestone(): Int?
    suspend fun insertMilestone(milestone: Milestone): Long
    suspend fun checkAndCreateMilestone(currentStreak: Int): Milestone?
}