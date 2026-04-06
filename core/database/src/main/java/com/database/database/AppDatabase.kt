package com.database.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.database.converter.Converters
import com.database.dao.AchievementDao
import com.database.dao.GoalDao
import com.database.dao.JournalDao
import com.database.dao.MilestoneDao
import com.database.dao.StreakDao
import com.database.entity.AchievementEntity
import com.database.entity.GoalEntity
import com.database.entity.JournalEntity
import com.database.entity.MilestoneEntity
import com.database.entity.StreakEntity

@Database(
    entities = [
        StreakEntity::class,
        JournalEntity::class,
        GoalEntity::class,
        MilestoneEntity::class,
        AchievementEntity::class
    ],
    version = 3,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun streakDao(): StreakDao
    abstract fun journalDao(): JournalDao
    abstract fun goalDao(): GoalDao
    abstract fun milestoneDao(): MilestoneDao
    abstract fun achievementDao(): AchievementDao

    companion object {

        /**
         * v1 → v2: Add performance indexes.
         * - streak_entries.date  : unique index — getStreakByDate() was a full scan.
         * - goals.completed      : index for getActiveGoals() / getCompletedGoals() filters.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_streak_entries_date " +
                    "ON streak_entries(date)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_goals_completed " +
                    "ON goals(completed)"
                )
            }
        }

        /**
         * v2 → v3:
         * 1. Add lifecycle-state columns to `goals`.
         * 2. Create new `achievements` table.
         * 3. Add index on goals.status for fast lifecycle-state filtering.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add lifecycle columns to goals (with safe defaults for existing rows)
                db.execSQL("ALTER TABLE goals ADD COLUMN status TEXT NOT NULL DEFAULT 'ACTIVE'")
                db.execSQL("ALTER TABLE goals ADD COLUMN paused_date INTEGER")
                db.execSQL("ALTER TABLE goals ADD COLUMN resumed_date INTEGER")
                db.execSQL("ALTER TABLE goals ADD COLUMN archived_date INTEGER")
                db.execSQL("ALTER TABLE goals ADD COLUMN pause_count INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE goals ADD COLUMN total_active_days INTEGER NOT NULL DEFAULT 0")

                // Back-fill: rows that were already 'completed = 1' should be COMPLETED
                db.execSQL("UPDATE goals SET status = 'COMPLETED' WHERE completed = 1")

                // Add index on status
                db.execSQL("CREATE INDEX IF NOT EXISTS index_goals_status ON goals(status)")

                // Create achievements table
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS achievements (
                        id TEXT NOT NULL PRIMARY KEY,
                        category TEXT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        requirement INTEGER NOT NULL,
                        rarity TEXT NOT NULL,
                        unlocked INTEGER NOT NULL DEFAULT 0,
                        unlocked_date INTEGER,
                        icon_emoji TEXT NOT NULL DEFAULT '🏆'
                    )
                    """.trimIndent()
                )
            }
        }

        fun build(context: Context, @Suppress("UNUSED_PARAMETER") passphrase: ByteArray): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "brahmacharya_database"
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build()
        }
    }
}