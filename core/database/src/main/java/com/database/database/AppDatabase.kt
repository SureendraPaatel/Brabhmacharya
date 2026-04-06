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
import com.database.dao.ChallengeDao
import com.database.dao.GoalDao
import com.database.dao.JournalDao
import com.database.dao.MilestoneDao
import com.database.dao.StreakDao
import com.database.entity.AchievementEntity
import com.database.entity.ChallengeEntity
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
        AchievementEntity::class,
        ChallengeEntity::class
    ],
    version = 4,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun streakDao(): StreakDao
    abstract fun journalDao(): JournalDao
    abstract fun goalDao(): GoalDao
    abstract fun milestoneDao(): MilestoneDao
    abstract fun achievementDao(): AchievementDao
    abstract fun challengeDao(): ChallengeDao

    companion object {

        /**
         * v1 → v2: Add performance indexes.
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
         * v2 → v3: Add lifecycle-state columns to goals, create achievements table.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE goals ADD COLUMN status TEXT NOT NULL DEFAULT 'ACTIVE'")
                db.execSQL("ALTER TABLE goals ADD COLUMN paused_date INTEGER")
                db.execSQL("ALTER TABLE goals ADD COLUMN resumed_date INTEGER")
                db.execSQL("ALTER TABLE goals ADD COLUMN archived_date INTEGER")
                db.execSQL("ALTER TABLE goals ADD COLUMN pause_count INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE goals ADD COLUMN total_active_days INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE goals SET status = 'COMPLETED' WHERE completed = 1")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_goals_status ON goals(status)")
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

        /**
         * v3 → v4: Create daily_challenges table.
         */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS daily_challenges (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        xp_reward INTEGER NOT NULL,
                        expires_at INTEGER NOT NULL,
                        completed INTEGER NOT NULL DEFAULT 0,
                        completed_at INTEGER,
                        challenge_type TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_daily_challenges_expires_at ON daily_challenges(expires_at)")
            }
        }

        fun build(context: Context, @Suppress("UNUSED_PARAMETER") passphrase: ByteArray): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "brahmacharya_database"
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build()
        }
    }
}
