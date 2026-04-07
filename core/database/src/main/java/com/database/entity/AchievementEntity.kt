package com.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "requirement")
    val requirement: Int,

    @ColumnInfo(name = "rarity")
    val rarity: String,

    @ColumnInfo(name = "unlocked")
    val unlocked: Boolean = false,

    @ColumnInfo(name = "unlocked_date")
    val unlockedDate: Long? = null,

    @ColumnInfo(name = "icon_emoji")
    val iconEmoji: String = "🏆"
)
