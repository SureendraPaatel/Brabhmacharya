package com.domain.usecase.challenge

import com.common.DispatcherProvider
import com.common.Result
import com.domain.model.Challenge
import com.domain.repository.ChallengeRepository
import kotlinx.coroutines.withContext
import java.util.Calendar
import javax.inject.Inject

class GenerateDailyChallengesUseCase @Inject constructor(
    private val challengeRepository: ChallengeRepository,
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(): Result<Unit> = withContext(dispatchers.io) {
        try {
            val count = challengeRepository.getTodaysChallengeCount()
            if (count >= 3) return@withContext Result.Success(Unit)

            challengeRepository.deleteExpiredChallenges()

            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }
            val endOfDay = cal.timeInMillis
            val today = System.currentTimeMillis().toString().take(8)

            val challenges = listOf(
                Challenge(
                    id = "checkin_$today",
                    title = "Check in before noon",
                    description = "Complete your daily check-in before 12 PM",
                    xpReward = 15,
                    expiresAt = endOfDay,
                    challengeType = "checkin"
                ),
                Challenge(
                    id = "journal_$today",
                    title = "Write a journal entry",
                    description = "Reflect on your day in a journal entry",
                    xpReward = 10,
                    expiresAt = endOfDay,
                    challengeType = "journal"
                ),
                Challenge(
                    id = "goal_$today",
                    title = "Make progress on a goal",
                    description = "Increment progress on at least one active goal",
                    xpReward = 20,
                    expiresAt = endOfDay,
                    challengeType = "goal"
                ),
                Challenge(
                    id = "streak_$today",
                    title = "Maintain your streak",
                    description = "Keep your current streak alive today",
                    xpReward = 25,
                    expiresAt = endOfDay,
                    challengeType = "streak"
                )
            ).take(3)

            challengeRepository.insertChallenges(challenges)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
