package com.data.mapper
import com.database.entity.JournalEntity
import com.domain.model.Journal
import com.domain.model.Mood

object JournalMapper {
    
    fun toDomain(entity: JournalEntity): Journal {
        return Journal(
            id = entity.id,
            title = entity.title,
            content = entity.content,
            date = entity.date,
            mood = entity.mood?.let { Mood.fromValue(it) },
            tags = entity.tags?.split(",")?.map { it.trim() } ?: emptyList(),
            isFavorite = entity.isFavorite,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }
    
    fun toEntity(domain: Journal): JournalEntity {
        return JournalEntity(
            id = domain.id,
            title = domain.title,
            content = domain.content,
            date = domain.date,
            mood = domain.mood?.value,
            tags = domain.tags.joinToString(","),
            isFavorite = domain.isFavorite,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt
        )
    }
    
    fun toDomainList(entities: List<JournalEntity>): List<Journal> {
        return entities.map { toDomain(it) }
    }
}