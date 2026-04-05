package com.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.common.DispatcherProvider
import com.common.now
import com.common.startOfDay
import com.common.todayStart
import com.data.mapper.StreakMapper
import com.database.dao.StreakDao
import com.database.entity.StreakEntity
import com.domain.model.Milestone
import com.domain.model.Streak
import com.domain.model.StreakStatistics
import com.domain.repository.StreakRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

@Singleton
class StreakRepositoryImpl @Inject constructor(
    private val streakDao: StreakDao,
    private val dispatchers: DispatcherProvider
) : StreakRepository {
    
    override fun getAllStreaks(): Flow<List<Streak>> {
        return streakDao.getAllStreaksFlow()
            .map { entities -> StreakMapper.toDomainList(entities) }
    }
    
    override fun getAllStreaksPaged(): Flow<PagingData<Streak>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = { streakDao.getAllStreaksPaged() }
        ).flow.map { pagingData ->
            pagingData.map { entity -> StreakMapper.toDomain(entity) }
        }
    }
    
    override fun getStreaksByDateRange(startDate: Long, endDate: Long): Flow<List<Streak>> {
        return streakDao.getStreaksBetweenDates(startDate, endDate)
            .map { entities -> StreakMapper.toDomainList(entities) }
    }
    
    override suspend fun getStreakByDate(date: Long): Streak? = withContext(dispatchers.io) {
        streakDao.getStreakByDate(date.startOfDay())?.let { StreakMapper.toDomain(it) }
    }
    
    override suspend fun getStreakById(id: Long): Streak? = withContext(dispatchers.io) {
        streakDao.getStreakById(id)?.let { StreakMapper.toDomain(it) }
    }
    
    override suspend fun getStatistics(): StreakStatistics = withContext(dispatchers.io) {
        // FIX: .collect{} on a Room Flow NEVER returns (the flow never completes).
        // Use .firstOrNull() to take exactly one emission and continue.
        val streaks: List<StreakEntity> = streakDao.getAllStreaksFlow()
            .firstOrNull()
            ?.sortedByDescending { it.date }
            ?: emptyList()

        val totalSuccessfulDays = streakDao.getTotalSuccessfulDays()
        val currentStreak = calculateCurrentStreak(streaks)
        val longestStreak = calculateLongestStreak(streaks)
        val totalDays = streaks.size
        val successRate = if (totalDays > 0) totalSuccessfulDays.toFloat() / totalDays else 0f
        val averageMood = streakDao.getAverageMood(0L)
        val lastCheckIn = streaks.firstOrNull()?.date
        
        val nextMilestone = Milestone.MILESTONES.firstOrNull { it > currentStreak }
        val daysUntilMilestone = nextMilestone?.let { it - currentStreak }
        
        StreakStatistics(
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            totalSuccessfulDays = totalSuccessfulDays,
            totalDays = totalDays,
            successRate = successRate,
            averageMood = averageMood,
            lastCheckIn = lastCheckIn,
            nextMilestone = nextMilestone,
            daysUntilMilestone = daysUntilMilestone
        )
    }
    
    override suspend fun getCurrentStreakCount(): Int = withContext(dispatchers.io) {
        // ✅ Fixed: Use firstOrNull() instead of blocking collect()
        val streaks = streakDao.getAllStreaksFlow()
            .firstOrNull()
            ?.filter { it.successful }
            ?.sortedByDescending { it.date }
            ?: emptyList()
        calculateCurrentStreak(streaks)
    }
    
    override suspend fun insertStreak(streak: Streak): Long = withContext(dispatchers.io) {
        streakDao.insertStreak(StreakMapper.toEntity(streak))
    }
    
    override suspend fun updateStreak(streak: Streak) = withContext(dispatchers.io) {
        streakDao.updateStreak(StreakMapper.toEntity(streak))
    }
    
    override suspend fun deleteStreak(streak: Streak) = withContext(dispatchers.io) {
        streakDao.deleteStreak(StreakMapper.toEntity(streak))
    }
    
    override suspend fun checkInToday(successful: Boolean, notes: String?, mood: Int?): Long = 
        withContext(dispatchers.io) {
            val today = todayStart()
            val existingStreak = streakDao.getStreakByDate(today)
            
            if (existingStreak != null) {
                val updated = existingStreak.copy(
                    successful = successful,
                    notes = notes,
                    mood = mood,
                    updatedAt = now()
                )
                streakDao.updateStreak(updated)
                existingStreak.id
            } else {
                val newStreak = StreakEntity(
                    date = today,
                    successful = successful,
                    notes = notes,
                    mood = mood,
                    createdAt = now(),
                    updatedAt = now()
                )
                streakDao.insertStreak(newStreak)
            }
        }
    
    override suspend fun hasCheckedInToday(): Boolean = withContext(dispatchers.io) {
        streakDao.getStreakByDate(todayStart()) != null
    }
    
    private fun calculateCurrentStreak(streaks: List<StreakEntity>): Int {
        if (streaks.isEmpty()) return 0
        
        var streak = 0
        var previousDate: Long? = null
        
        for (entry in streaks.filter { it.successful }) {
            if (previousDate == null) {
                streak = 1
                previousDate = entry.date
            } else {
                val daysDiff = ((previousDate - entry.date) / (24 * 60 * 60 * 1000)).toInt()
                if (daysDiff == 1) {
                    streak++
                    previousDate = entry.date
                } else {
                    break
                }
            }
        }
        
        return streak
    }
    
    private fun calculateLongestStreak(streaks: List<StreakEntity>): Int {
        if (streaks.isEmpty()) return 0
        
        var currentStreak = 0
        var longestStreak = 0
        var previousDate: Long? = null
        
        for (entry in streaks.sortedBy { it.date }.filter { it.successful }) {
            if (previousDate == null) {
                currentStreak = 1
            } else {
                val daysDiff = ((entry.date - previousDate) / (24 * 60 * 60 * 1000)).toInt()
                if (daysDiff == 1) {
                    currentStreak++
                } else {
                    currentStreak = 1
                }
            }
            longestStreak = max(longestStreak, currentStreak)
            previousDate = entry.date
        }
        
        return longestStreak
    }
}