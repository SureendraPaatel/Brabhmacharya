package com.domain.model

import kotlin.math.pow

data class StreakStatistics(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val totalSuccessfulDays: Int = 0,
    val totalDays: Int = 0,
    val successRate: Float = 0f,
    val averageMood: Float? = null,
    val lastCheckIn: Long? = null,
    val nextMilestone: Int? = null,
    val daysUntilMilestone: Int? = null
) {
    /** Compound 1% daily growth formula: (1.01)^days × 100 */
    val growthPercentage: Double
        get() = if (currentStreak > 0) (1.01).pow(currentStreak) * 100.0 else 100.0
}