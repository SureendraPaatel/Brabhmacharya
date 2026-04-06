package com.data.mapper

import com.database.entity.AchievementEntity
import com.domain.model.Achievement
import com.domain.model.AchievementCategory
import com.domain.model.AchievementRarity

object AchievementMapper {

    fun toDomain(entity: AchievementEntity): Achievement = Achievement(
        id = entity.id,
        category = safeCategory(entity.category),
        title = entity.title,
        description = entity.description,
        requirement = entity.requirement,
        rarity = safeRarity(entity.rarity),
        unlocked = entity.unlocked,
        unlockedDate = entity.unlockedDate,
        iconEmoji = entity.iconEmoji
    )

    fun toEntity(domain: Achievement): AchievementEntity = AchievementEntity(
        id = domain.id,
        category = domain.category.name,
        title = domain.title,
        description = domain.description,
        requirement = domain.requirement,
        rarity = domain.rarity.name,
        unlocked = domain.unlocked,
        unlockedDate = domain.unlockedDate,
        iconEmoji = domain.iconEmoji
    )

    fun toDomainList(entities: List<AchievementEntity>): List<Achievement> =
        entities.map { toDomain(it) }

    private fun safeCategory(name: String): AchievementCategory =
        try { AchievementCategory.valueOf(name) } catch (_: IllegalArgumentException) { AchievementCategory.SPECIAL }

    private fun safeRarity(name: String): AchievementRarity =
        try { AchievementRarity.valueOf(name) } catch (_: IllegalArgumentException) { AchievementRarity.COMMON }
}
