package com.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Index on `date` is critical: getStreakByDate() and getStreaksBetweenDates()
 * are called on every statistics calculation. Without an index each call was a
 * full table scan — O(n) — that gets worse as the user logs more days.
 */
@Entity(
    tableName = "streak_entries",
    indices = [Index(value = ["date"], unique = true)]
)
data class StreakEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "date")
    val date: Long,

    @ColumnInfo(name = "successful")
    val successful: Boolean,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "mood")
    val mood: Int? = null, // 1-5 rating

    @ColumnInfo(name = "created_at")
    val createdAt: Long = 0,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = 0
)