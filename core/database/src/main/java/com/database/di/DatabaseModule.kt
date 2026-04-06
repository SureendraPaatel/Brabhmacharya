package com.database.di
import android.content.Context
import com.database.dao.AchievementDao
import com.database.dao.GoalDao
import com.database.dao.JournalDao
import com.database.dao.MilestoneDao
import com.database.dao.StreakDao
import com.database.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * Provides AppDatabase singleton.
     * Note: Database initialization is deferred until first access through lazy initialization
     * at the Room level to improve app startup time.
     */
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return AppDatabase.build(context, byteArrayOf())
    }

    // ...existing code...
    @Provides
    @Singleton
    fun provideStreakDao(db: AppDatabase): StreakDao = db.streakDao()

    @Provides
    @Singleton
    fun provideJournalDao(db: AppDatabase): JournalDao = db.journalDao()

    @Provides
    @Singleton
    fun provideGoalDao(db: AppDatabase): GoalDao = db.goalDao()

    @Provides
    @Singleton
    fun provideMilestoneDao(db: AppDatabase): MilestoneDao = db.milestoneDao()

    @Provides
    @Singleton
    fun provideAchievementDao(db: AppDatabase): AchievementDao = db.achievementDao()
}