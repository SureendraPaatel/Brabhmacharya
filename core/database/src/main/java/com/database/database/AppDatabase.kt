package com.database.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.database.converter.Converters
import com.database.dao.GoalDao
import com.database.dao.JournalDao
import com.database.dao.MilestoneDao
import com.database.dao.StreakDao
import com.database.entity.GoalEntity
import com.database.entity.JournalEntity
import com.database.entity.MilestoneEntity
import com.database.entity.StreakEntity

@Database(
    entities = [
        StreakEntity::class,
        JournalEntity::class,
        GoalEntity::class,
        MilestoneEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun streakDao(): StreakDao
    abstract fun journalDao(): JournalDao
    abstract fun goalDao(): GoalDao
    abstract fun milestoneDao(): MilestoneDao

    companion object {

        /**
         * v1 → v2: Add performance indexes.
         * - streak_entries.date  : unique index — getStreakByDate() was a full scan.
         * - goals.completed      : index for getActiveGoals() / getCompletedGoals() filters.
         * JournalEntity already had an index on `date` from v1 — nothing to add there.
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

        fun build(context: Context, @Suppress("UNUSED_PARAMETER") passphrase: ByteArray): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "brahmacharya_database"
            )
                .addMigrations(MIGRATION_1_2)
                .build()
        }
    }
}