package com.domain.repository

import com.domain.model.Challenge
import kotlinx.coroutines.flow.Flow

interface ChallengeRepository {
    fun getTodaysChallenges(): Flow<List<Challenge>>
    suspend fun getTodaysChallengeCount(): Int
    suspend fun insertChallenges(challenges: List<Challenge>)
    suspend fun completeChallenge(id: String)
    suspend fun deleteExpiredChallenges()
}
