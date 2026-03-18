package com.data.repository

import com.common.DispatcherProvider
import com.common.now
import com.database.dao.MilestoneDao
import com.data.mapper.MilestoneMapper
import com.domain.model.Milestone
import com.domain.repository.MilestoneRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MilestoneRepositoryImpl @Inject constructor(
    private val milestoneDao: MilestoneDao,
    private val dispatchers: DispatcherProvider
) : MilestoneRepository {
    
    override fun getAllMilestones(): Flow<List<Milestone>> {
        return milestoneDao.getAllMilestonesFlow()
            .map { entities -> MilestoneMapper.toDomainList(entities) }
    }
    
    override suspend fun getMilestoneByDays(days: Int): Milestone? = withContext(dispatchers.io) {
        milestoneDao.getMilestoneByDays(days)?.let { MilestoneMapper.toDomain(it) }
    }
    
    override suspend fun getHighestMilestone(): Int? = withContext(dispatchers.io) {
        milestoneDao.getHighestMilestone()
    }
    
    override suspend fun insertMilestone(milestone: Milestone): Long = withContext(dispatchers.io) {
        milestoneDao.insertMilestone(MilestoneMapper.toEntity(milestone))
    }
    
    override suspend fun checkAndCreateMilestone(currentStreak: Int): Milestone? = 
        withContext(dispatchers.io) {
            if (currentStreak in Milestone.MILESTONES) {
                val existing = milestoneDao.getMilestoneByDays(currentStreak)
                if (existing == null) {
                    val milestone = Milestone(
                        days = currentStreak,
                        achievedDate = now(),
                        title = Milestone.getTitleForDays(currentStreak),
                        description = Milestone.getDescriptionForDays(currentStreak)
                    )
                    milestoneDao.insertMilestone(MilestoneMapper.toEntity(milestone))
                    milestone
                } else {
                    null
                }
            } else {
                null
            }
        }
}
