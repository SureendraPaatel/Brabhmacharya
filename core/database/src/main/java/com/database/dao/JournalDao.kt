package com.database.dao
import androidx.paging.PagingSource
import androidx.room.*
import com.database.entity.JournalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalDao {
    
    @Query("SELECT * FROM journal_entries ORDER BY date DESC")
    fun getAllJournalsFlow(): Flow<List<JournalEntity>>
    
    @Query("SELECT * FROM journal_entries ORDER BY date DESC")
    fun getAllJournalsPaged(): PagingSource<Int, JournalEntity>
    
    @Query("SELECT * FROM journal_entries WHERE id = :id")
    suspend fun getJournalById(id: Long): JournalEntity?
    
    @Query("SELECT * FROM journal_entries WHERE date = :date ORDER BY created_at DESC")
    fun getJournalsByDate(date: Long): Flow<List<JournalEntity>>
    
    @Query("""
        SELECT * FROM journal_entries 
        WHERE date BETWEEN :startDate AND :endDate 
        ORDER BY date DESC
    """)
    fun getJournalsBetweenDates(startDate: Long, endDate: Long): Flow<List<JournalEntity>>
    
    @Query("""
        SELECT * FROM journal_entries 
        WHERE is_favorite = 1 
        ORDER BY date DESC
    """)
    fun getFavoriteJournals(): Flow<List<JournalEntity>>
    
    @Query("""
        SELECT * FROM journal_entries 
        WHERE title LIKE '%' || :query || '%' 
        OR content LIKE '%' || :query || '%' 
        ORDER BY date DESC
    """)
    fun searchJournals(query: String): Flow<List<JournalEntity>>
    
    @Query("SELECT COUNT(*) FROM journal_entries")
    suspend fun getJournalCount(): Int
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournal(journal: JournalEntity): Long
    
    @Update
    suspend fun updateJournal(journal: JournalEntity)
    
    @Delete
    suspend fun deleteJournal(journal: JournalEntity)
    
    @Query("DELETE FROM journal_entries WHERE id = :id")
    suspend fun deleteJournalById(id: Long)
    
    @Query("DELETE FROM journal_entries")
    suspend fun deleteAllJournals()
}
