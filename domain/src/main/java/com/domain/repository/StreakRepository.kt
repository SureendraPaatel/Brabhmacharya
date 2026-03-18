package com.domain.repository

import androidx.paging.PagingData
import com.domain.model.Streak
import com.domain.model.StreakStatistics
import kotlinx.coroutines.flow.Flow

interface StreakRepository {
    fun getAllStreaks(): Flow<List<Streak>>
    fun getAllStreaksPaged(): Flow<PagingData<Streak>>
    fun getStreaksByDateRange(startDate: Long, endDate: Long): Flow<List<Streak>>
    suspend fun getStreakByDate(date: Long): Streak?
    suspend fun getStreakById(id: Long): Streak?
    suspend fun getStatistics(): StreakStatistics
    suspend fun getCurrentStreakCount(): Int
    suspend fun insertStreak(streak: Streak): Long
    suspend fun updateStreak(streak: Streak)
    suspend fun deleteStreak(streak: Streak)
    suspend fun checkInToday(successful: Boolean, notes: String? = null, mood: Int? = null): Long
    suspend fun hasCheckedInToday(): Boolean
}