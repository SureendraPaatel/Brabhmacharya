package com.domain.model

data class Streak(
    val id: Long = 0,
    val date: Long,
    val successful: Boolean,
    val notes: String? = null,
    val mood: Mood? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class Mood(val value: Int, val emoji: String, val label: String) {
    VERY_BAD(1, "😢", "Very Bad"),
    BAD(2, "😕", "Bad"),
    NEUTRAL(3, "😐", "Neutral"),
    GOOD(4, "🙂", "Good"),
    VERY_GOOD(5, "😊", "Very Good");

    companion object {
        fun fromValue(value: Int): Mood? = values().find { it.value == value }
    }
}