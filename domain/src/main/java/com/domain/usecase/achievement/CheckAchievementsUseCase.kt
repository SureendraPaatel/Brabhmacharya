package com.domain.usecase.achievement

import com.domain.model.AchievementCategory
import com.domain.repository.AchievementRepository
import com.domain.repository.GoalRepository
import com.domain.repository.JournalRepository
import com.domain.repository.StreakRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

/**
 * Checks which achievements should now be unlocked based on the current user state
 * and unlocks them. Call this after any significant user action (check-in, journal
 * save, goal completion).
 *
 * Returns the list of newly-unlocked achievement IDs so callers can show feedback.
 */
class CheckAchievementsUseCase @Inject constructor(
    private val achievementRepository: AchievementRepository,
    private val streakRepository: StreakRepository,
    private val goalRepository: GoalRepository,
    private val journalRepository: JournalRepository
) {
    suspend operator fun invoke(): List<String> {
        achievementRepository.seedAchievementsIfEmpty()

        val allAchievements = achievementRepository.getAllAchievements().firstOrNull() ?: return emptyList()
        val locked = allAchievements.filter { !it.unlocked }
        if (locked.isEmpty()) return emptyList()

        val stats = streakRepository.getStatistics()
        val currentStreak = stats.currentStreak
        val growthPct = stats.growthPercentage.toInt()
        val totalCheckins = stats.totalSuccessfulDays

        val journalCount = journalRepository.getJournalCount()
        val completedGoals = goalRepository.getCompletedGoalCount()
        val totalGoals = goalRepository.getTotalGoalCount()

        val newlyUnlocked = mutableListOf<String>()

        for (achievement in locked) {
            val shouldUnlock = when (achievement.category) {
                AchievementCategory.STREAK -> currentStreak >= achievement.requirement
                AchievementCategory.GROWTH -> growthPct >= achievement.requirement
                AchievementCategory.JOURNAL -> journalCount >= achievement.requirement
                AchievementCategory.GOAL -> when {
                    achievement.id.startsWith("goal_complete") -> completedGoals >= achievement.requirement
                    achievement.id.startsWith("goal_create") -> totalGoals >= achievement.requirement
                    else -> false
                }
                AchievementCategory.SPECIAL -> when {
                    achievement.id.startsWith("special_checkin_total") -> totalCheckins >= achievement.requirement
                    achievement.id == "special_comeback" -> {
                        stats.longestStreak > 0 && currentStreak > 0 && stats.totalDays > stats.totalSuccessfulDays
                    }
                    else -> false
                }
            }
            if (shouldUnlock) {
                achievementRepository.unlockAchievement(achievement.id)
                newlyUnlocked.add(achievement.id)
            }
        }

        return newlyUnlocked
    }
}
