package com.database.dao
import androidx.paging.PagingSource
import androidx.room.*
import com.database.entity.StreakEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StreakDao {
    
    @Query("SELECT * FROM streak_entries ORDER BY date DESC")
    fun getAllStreaksFlow(): Flow<List<StreakEntity>>
    
    @Query("SELECT * FROM streak_entries ORDER BY date DESC")
    fun getAllStreaksPaged(): PagingSource<Int, StreakEntity>
    
    @Query("SELECT * FROM streak_entries WHERE date = :date LIMIT 1")
    suspend fun getStreakByDate(date: Long): StreakEntity?
    
    @Query("SELECT * FROM streak_entries WHERE id = :id")
    suspend fun getStreakById(id: Long): StreakEntity?
    
    @Query("""
        SELECT * FROM streak_entries 
        WHERE successful = 1 
        ORDER BY date DESC 
        LIMIT 1
    """)
    suspend fun getLastSuccessfulStreak(): StreakEntity?
    
    @Query("""
        SELECT COUNT(*) FROM streak_entries 
        WHERE successful = 1 
        AND date >= :startDate
    """)
    fun getCurrentStreakCount(startDate: Long): Flow<Int>
    
    @Query("SELECT COUNT(*) FROM streak_entries WHERE successful = 1")
    suspend fun getTotalSuccessfulDays(): Int
    
    @Query("""
        SELECT * FROM streak_entries 
        WHERE date BETWEEN :startDate AND :endDate 
        ORDER BY date DESC
    """)
    fun getStreaksBetweenDates(startDate: Long, endDate: Long): Flow<List<StreakEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStreak(streak: StreakEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStreaks(streaks: List<StreakEntity>)
    
    @Update
    suspend fun updateStreak(streak: StreakEntity)
    
    @Delete
    suspend fun deleteStreak(streak: StreakEntity)
    
    @Query("DELETE FROM streak_entries WHERE id = :id")
    suspend fun deleteStreakById(id: Long)
    
    @Query("DELETE FROM streak_entries")
    suspend fun deleteAllStreaks()
    
    @Query("""
        SELECT AVG(mood) FROM streak_entries 
        WHERE mood IS NOT NULL 
        AND date >= :startDate
    """)
    suspend fun getAverageMood(startDate: Long): Float?
}