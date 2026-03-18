package com.data.mapper

import com.database.entity.MilestoneEntity
import com.domain.model.Milestone

object MilestoneMapper {
    
    fun toDomain(entity: MilestoneEntity): Milestone {
        return Milestone(
            id = entity.id,
            days = entity.days,
            achievedDate = entity.achievedDate,
            title = entity.title,
            description = entity.description,
            createdAt = entity.createdAt
        )
    }
    
    fun toEntity(domain: Milestone): MilestoneEntity {
        return MilestoneEntity(
            id = domain.id,
            days = domain.days,
            achievedDate = domain.achievedDate,
            title = domain.title,
            description = domain.description,
            createdAt = domain.createdAt
        )
    }
    
    fun toDomainList(entities: List<MilestoneEntity>): List<Milestone> {
        return entities.map { toDomain(it) }
    }
}
