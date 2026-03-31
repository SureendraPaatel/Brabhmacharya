package com.data.repository
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.data.mapper.JournalMapper
import com.domain.model.Journal
import com.common.DispatcherProvider
import com.database.dao.JournalDao
import com.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JournalRepositoryImpl @Inject constructor(
    private val journalDao: JournalDao,
    private val dispatchers: DispatcherProvider
) : JournalRepository {
    
    override fun getAllJournals(): Flow<List<Journal>> {
        return journalDao.getAllJournalsFlow()
            .map { entities -> JournalMapper.toDomainList(entities) }
    }
    
    override fun getAllJournalsPaged(): Flow<PagingData<Journal>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = { journalDao.getAllJournalsPaged() }
        ).flow.map { pagingData ->
            pagingData.map { entity -> JournalMapper.toDomain(entity) }
        }
    }
    
    override fun getJournalsByDate(date: Long): Flow<List<Journal>> {
        return journalDao.getJournalsByDate(date)
            .map { entities -> JournalMapper.toDomainList(entities) }
    }
    
    override fun getJournalsByDateRange(startDate: Long, endDate: Long): Flow<List<Journal>> {
        return journalDao.getJournalsBetweenDates(startDate, endDate)
            .map { entities -> JournalMapper.toDomainList(entities) }
    }
    
    override fun getFavoriteJournals(): Flow<List<Journal>> {
        return journalDao.getFavoriteJournals()
            .map { entities -> JournalMapper.toDomainList(entities) }
    }
    
    override fun searchJournals(query: String): Flow<List<Journal>> {
        return journalDao.searchJournals(query)
            .map { entities -> JournalMapper.toDomainList(entities) }
    }
    
    override suspend fun getJournalById(id: Long): Journal? = withContext(dispatchers.io) {
        journalDao.getJournalById(id)?.let { JournalMapper.toDomain(it) }
    }
    
    override suspend fun getJournalCount(): Int = withContext(dispatchers.io) {
        journalDao.getJournalCount()
    }
    
    override suspend fun insertJournal(journal: Journal): Long = withContext(dispatchers.io) {
        journalDao.insertJournal(JournalMapper.toEntity(journal))
    }
    
    override suspend fun updateJournal(journal: Journal) = withContext(dispatchers.io) {
        journalDao.updateJournal(JournalMapper.toEntity(journal))
    }
    
    override suspend fun deleteJournal(journal: Journal) = withContext(dispatchers.io) {
        journalDao.deleteJournal(JournalMapper.toEntity(journal))
    }
    
    override suspend fun toggleFavorite(journalId: Long) = withContext(dispatchers.io) {
        val journal = journalDao.getJournalById(journalId)
        journal?.let {
            journalDao.updateJournal(it.copy(isFavorite = !it.isFavorite))
        }
        return@withContext
    }
}