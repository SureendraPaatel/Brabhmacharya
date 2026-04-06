package com.database.dao

import androidx.room.*
import com.database.entity.ChallengeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM daily_challenges WHERE expires_at > :now ORDER BY challenge_type")
    fun getTodaysChallenges(now: Long): Flow<List<ChallengeEntity>>

    @Query("SELECT * FROM daily_challenges WHERE id = :id")
    suspend fun getChallengeById(id: String): ChallengeEntity?

    @Query("SELECT COUNT(*) FROM daily_challenges WHERE expires_at > :dayStart")
    suspend fun getTodaysChallengeCount(dayStart: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(challenges: List<ChallengeEntity>)

    @Query("UPDATE daily_challenges SET completed = 1, completed_at = :completedAt WHERE id = :id")
    suspend fun markCompleted(id: String, completedAt: Long)

    @Query("DELETE FROM daily_challenges WHERE expires_at < :before")
    suspend fun deleteExpired(before: Long)
}
