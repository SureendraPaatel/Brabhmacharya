package com.data.repository

import com.common.DispatcherProvider
import com.common.now
import com.data.mapper.AchievementMapper
import com.database.dao.AchievementDao
import com.domain.model.Achievement
import com.domain.model.Achievements
import com.domain.repository.AchievementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AchievementRepositoryImpl @Inject constructor(
    private val achievementDao: AchievementDao,
    private val dispatchers: DispatcherProvider
) : AchievementRepository {

    override fun getAllAchievements(): Flow<List<Achievement>> =
        achievementDao.getAllAchievementsFlow().map { AchievementMapper.toDomainList(it) }

    override fun getUnlockedAchievements(): Flow<List<Achievement>> =
        achievementDao.getUnlockedAchievements().map { AchievementMapper.toDomainList(it) }

    override suspend fun seedAchievementsIfEmpty() = withContext(dispatchers.io) {
        if (achievementDao.getTotalCount() == 0) {
            val entities = Achievements.all.map { AchievementMapper.toEntity(it) }
            achievementDao.insertAll(entities)
        }
    }

    override suspend fun unlockAchievement(id: String) = withContext(dispatchers.io) {
        achievementDao.unlockAchievement(id, now())
    }

    override suspend fun getUnlockedCount(): Int = withContext(dispatchers.io) {
        achievementDao.getUnlockedCount()
    }
}
