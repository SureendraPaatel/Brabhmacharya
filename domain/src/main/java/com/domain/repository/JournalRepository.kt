package com.domain.repository

import androidx.paging.PagingData
import com.domain.model.Journal
import kotlinx.coroutines.flow.Flow

interface JournalRepository {
    fun getAllJournals(): Flow<List<Journal>>
    fun getAllJournalsPaged(): Flow<PagingData<Journal>>
    fun getJournalsByDate(date: Long): Flow<List<Journal>>
    fun getJournalsByDateRange(startDate: Long, endDate: Long): Flow<List<Journal>>
    fun getFavoriteJournals(): Flow<List<Journal>>
    fun searchJournals(query: String): Flow<List<Journal>>
    suspend fun getJournalById(id: Long): Journal?
    suspend fun getJournalCount(): Int
    suspend fun insertJournal(journal: Journal): Long
    suspend fun updateJournal(journal: Journal)
    suspend fun deleteJournal(journal: Journal)
    suspend fun toggleFavorite(journalId: Long)
}