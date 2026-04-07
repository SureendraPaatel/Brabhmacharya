package com.domain.model

data class Challenge(
    val id: String,
    val title: String,
    val description: String,
    val xpReward: Int,
    val expiresAt: Long,
    val completed: Boolean = false,
    val completedAt: Long? = null,
    val challengeType: String
)
