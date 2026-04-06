package com.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Index on `completed` enables getActiveGoals() and getCompletedGoals()
 * to avoid full table scans. The goals table grows with every user goal,
 * so this index pays off continuously.
 *
 * Index on `status` enables fast filtering for the lifecycle-aware queries
 * (PAUSED, ARCHIVED).
 */
@Entity(
    tableName = "goals",
    indices = [
        Index(value = ["completed"]),
        Index(value = ["status"])
    ]
)
data class GoalEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String? = null,

    @ColumnInfo(name = "target_days")
    val targetDays: Int,

    @ColumnInfo(name = "current_progress")
    val currentProgress: Int = 0,

    @ColumnInfo(name = "start_date")
    val startDate: Long,

    @ColumnInfo(name = "target_date")
    val targetDate: Long? = null,

    @ColumnInfo(name = "completed")
    val completed: Boolean = false,

    @ColumnInfo(name = "completed_date")
    val completedDate: Long? = null,

    @ColumnInfo(name = "category")
    val category: String? = null,

    @ColumnInfo(name = "reminder_enabled")
    val reminderEnabled: Boolean = false,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = 0,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = 0,

    // ── Lifecycle state (added in DB v3) ─────────────────────────────────────
    @ColumnInfo(name = "status")
    val status: String = "ACTIVE",

    @ColumnInfo(name = "paused_date")
    val pausedDate: Long? = null,

    @ColumnInfo(name = "resumed_date")
    val resumedDate: Long? = null,

    @ColumnInfo(name = "archived_date")
    val archivedDate: Long? = null,

    @ColumnInfo(name = "pause_count")
    val pauseCount: Int = 0,

    @ColumnInfo(name = "total_active_days")
    val totalActiveDays: Int = 0
)