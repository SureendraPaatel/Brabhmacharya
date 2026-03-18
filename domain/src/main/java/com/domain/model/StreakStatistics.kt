package com.domain.model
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
)