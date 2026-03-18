package com.domain.model
data class Resource(
    val id: String,
    val title: String,
    val content: String,
    val category: ResourceCategory,
    val readTimeMinutes: Int = 5,
    val tags: List<String> = emptyList(),
    val icon: String = "📖"
)

enum class ResourceCategory(val displayName: String, val emoji: String) {
    GETTING_STARTED("Getting Started", "🚀"),
    DAILY_PRACTICE("Daily Practice", "📅"),
    UNDERSTANDING_STREAKS("Understanding Streaks", "🔥"),
    GOAL_SETTING("Goal Setting", "🎯"),
    MEDITATION("Meditation", "🧘"),
    FAQ("FAQ", "❓"),
    BENEFITS("Benefits", "💡")
}