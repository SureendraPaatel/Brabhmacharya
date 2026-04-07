package com.domain.repository

import com.domain.model.Achievement
import kotlinx.coroutines.flow.Flow

interface AchievementRepository {
    fun getAllAchievements(): Flow<List<Achievement>>
    fun getUnlockedAchievements(): Flow<List<Achievement>>
    suspend fun seedAchievementsIfEmpty()
    suspend fun unlockAchievement(id: String)
    suspend fun getUnlockedCount(): Int
}
