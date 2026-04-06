package com.domain.model

data class Goal(
    val id: Long = 0,
    val title: String,
    val description: String? = null,
    val targetDays: Int,
    val currentProgress: Int = 0,
    val startDate: Long,
    val targetDate: Long? = null,
    val completed: Boolean = false,
    val completedDate: Long? = null,
    val category: GoalCategory = GoalCategory.PERSONAL,
    val reminderEnabled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    // Lifecycle state fields
    val status: GoalStatus = GoalStatus.ACTIVE,
    val pausedDate: Long? = null,
    val resumedDate: Long? = null,
    val archivedDate: Long? = null,
    val pauseCount: Int = 0,
    val totalActiveDays: Int = 0
) {
    val progressPercentage: Float
        get() = if (targetDays > 0) (currentProgress.toFloat() / targetDays * 100).coerceIn(0f, 100f) else 0f
    
    val remainingDays: Int
        get() = (targetDays - currentProgress).coerceAtLeast(0)
    
    val isOverdue: Boolean
        get() = targetDate?.let { it < System.currentTimeMillis() && !completed } ?: false
}

enum class GoalCategory(val displayName: String, val emoji: String) {
    PERSONAL("Personal Growth", "🌱"),
    SPIRITUAL("Spiritual", "🕉️"),
    HEALTH("Health & Fitness", "💪"),
    MENTAL("Mental Clarity", "🧠"),
    DISCIPLINE("Discipline", "⚡"),
    CUSTOM("Custom", "🎯")
}