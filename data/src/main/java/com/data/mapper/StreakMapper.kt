package com.data.mapper

import com.database.entity.StreakEntity
import com.domain.model.Mood
import com.domain.model.Streak

object StreakMapper {
    
    fun toDomain(entity: StreakEntity): Streak {
        return Streak(
            id = entity.id,
            date = entity.date,
            successful = entity.successful,
            notes = entity.notes,
            mood = entity.mood?.let { Mood.fromValue(it) },
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }
    
    fun toEntity(domain: Streak): StreakEntity {
        return StreakEntity(
            id = domain.id,
            date = domain.date,
            successful = domain.successful,
            notes = domain.notes,
            mood = domain.mood?.value,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt
        )
    }
    
    fun toDomainList(entities: List<StreakEntity>): List<Streak> {
        return entities.map { toDomain(it) }
    }
}