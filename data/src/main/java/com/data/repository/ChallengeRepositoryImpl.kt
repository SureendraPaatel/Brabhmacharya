package com.data.repository

import com.common.DispatcherProvider
import com.data.mapper.ChallengeMapper
import com.database.dao.ChallengeDao
import com.domain.model.Challenge
import com.domain.repository.ChallengeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChallengeRepositoryImpl @Inject constructor(
    private val challengeDao: ChallengeDao,
    private val dispatchers: DispatcherProvider
) : ChallengeRepository {

    override fun getTodaysChallenges(): Flow<List<Challenge>> {
        return challengeDao.getTodaysChallenges(System.currentTimeMillis())
            .map { it.map(ChallengeMapper::toDomain) }
    }

    override suspend fun getTodaysChallengeCount(): Int = withContext(dispatchers.io) {
        val dayStart = System.currentTimeMillis() - (System.currentTimeMillis() % 86400000L)
        challengeDao.getTodaysChallengeCount(dayStart)
    }

    override suspend fun insertChallenges(challenges: List<Challenge>) = withContext(dispatchers.io) {
        challengeDao.insertAll(challenges.map(ChallengeMapper::toEntity))
    }

    override suspend fun completeChallenge(id: String) = withContext(dispatchers.io) {
        challengeDao.markCompleted(id, System.currentTimeMillis())
    }

    override suspend fun deleteExpiredChallenges() = withContext(dispatchers.io) {
        challengeDao.deleteExpired(System.currentTimeMillis())
    }
}
