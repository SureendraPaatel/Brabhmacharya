package com.data.mapper

import com.database.entity.GoalEntity
import com.domain.model.Goal
import com.domain.model.GoalCategory
import com.domain.model.GoalStatus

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
            updatedAt = entity.updatedAt,
            status = try { GoalStatus.valueOf(entity.status) } catch (_: IllegalArgumentException) { GoalStatus.ACTIVE },
            pausedDate = entity.pausedDate,
            resumedDate = entity.resumedDate,
            archivedDate = entity.archivedDate,
            pauseCount = entity.pauseCount,
            totalActiveDays = entity.totalActiveDays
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
            updatedAt = domain.updatedAt,
            status = domain.status.name,
            pausedDate = domain.pausedDate,
            resumedDate = domain.resumedDate,
            archivedDate = domain.archivedDate,
            pauseCount = domain.pauseCount,
            totalActiveDays = domain.totalActiveDays
        )
    }
    
    fun toDomainList(entities: List<GoalEntity>): List<Goal> {
        return entities.map { toDomain(it) }
    }
}