package com.data.mapper

import com.database.entity.GoalEntity
import com.domain.model.Goal
import com.domain.model.GoalCategory

object GoalMapper {
    
    fun toDomain(entity: GoalEntity): Goal {
        return Goal(
            id = entity.id,
            title = entity.title,
            description = entity.description,
            targetDays = entity.targetDays,
            currentProgress = entity.currentProgress,
            startDate = entity.startDate,
            targetDate = entity.targetDate,
            completed = entity.completed,
            completedDate = entity.completedDate,
            category = entity.category?.let { 
                try { GoalCategory.valueOf(it) }
                catch (e: IllegalArgumentException) { GoalCategory.PERSONAL }
            } ?: GoalCategory.PERSONAL,
            reminderEnabled = entity.reminderEnabled,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }
    
    fun toEntity(domain: Goal): GoalEntity {
        return GoalEntity(
            id = domain.id,
            title = domain.title,
            description = domain.description,
            targetDays = domain.targetDays,
            currentProgress = domain.currentProgress,
            startDate = domain.startDate,
            targetDate = domain.targetDate,
            completed = domain.completed,
            completedDate = domain.completedDate,
            category = domain.category.name,
            reminderEnabled = domain.reminderEnabled,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt
        )
    }
    
    fun toDomainList(entities: List<GoalEntity>): List<Goal> {
        return entities.map { toDomain(it) }
    }
}