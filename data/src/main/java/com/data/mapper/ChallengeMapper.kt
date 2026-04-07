package com.data.mapper

import com.database.entity.ChallengeEntity
import com.domain.model.Challenge

object ChallengeMapper {
    fun toDomain(entity: ChallengeEntity) = Challenge(
        id = entity.id,
        title = entity.title,
        description = entity.description,
        xpReward = entity.xpReward,
        expiresAt = entity.expiresAt,
        completed = entity.completed,
        completedAt = entity.completedAt,
        challengeType = entity.challengeType
    )

    fun toEntity(domain: Challenge) = ChallengeEntity(
        id = domain.id,
        title = domain.title,
        description = domain.description,
        xpReward = domain.xpReward,
        expiresAt = domain.expiresAt,
        completed = domain.completed,
        completedAt = domain.completedAt,
        challengeType = domain.challengeType
    )
}
