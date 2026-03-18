package com.database.di
import android.content.Context
import com.brahmacharya.core.database.dao.*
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
    
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return AppDatabase.getInstance(context)
    }
    
    @Provides
    @Singleton
    fun provideStreakDao(database: AppDatabase): StreakDao {
        return database.streakDao()
    }
    
    @Provides
    @Singleton
    fun provideJournalDao(database: AppDatabase): JournalDao {
        return database.journalDao()
    }

    @Provides
    @Singleton
    fun provideGoalDao(database: AppDatabase): GoalDao {
        return database.goalDao()
    }
    
    @Provides
    @Singleton
    fun provideMilestoneDao(database: AppDatabase): MilestoneDao {
        return database.milestoneDao()
    }
}