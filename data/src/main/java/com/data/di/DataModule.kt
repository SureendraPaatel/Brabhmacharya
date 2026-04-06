package com.data.di

import com.data.repository.AchievementRepositoryImpl
import com.data.repository.ChallengeRepositoryImpl
import com.data.repository.GoalRepositoryImpl
import com.data.repository.JournalRepositoryImpl
import com.data.repository.MilestoneRepositoryImpl
import com.data.repository.QuoteRepositoryImpl
import com.data.repository.ResourceRepositoryImpl
import com.data.repository.StreakRepositoryImpl
import com.domain.repository.AchievementRepository
import com.domain.repository.ChallengeRepository
import com.domain.repository.GoalRepository
import com.domain.repository.JournalRepository
import com.domain.repository.MilestoneRepository
import com.domain.repository.QuoteRepository
import com.domain.repository.ResourceRepository
import com.domain.repository.StreakRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    
    @Binds
    @Singleton
    abstract fun bindStreakRepository(
        impl: StreakRepositoryImpl
    ): StreakRepository
    
    @Binds
    @Singleton
    abstract fun bindGoalRepository(
        impl: GoalRepositoryImpl
    ): GoalRepository
    
    @Binds
    @Singleton
    abstract fun bindJournalRepository(
        impl: JournalRepositoryImpl
    ): JournalRepository
    
    @Binds
    @Singleton
    abstract fun bindResourceRepository(
        impl: ResourceRepositoryImpl
    ): ResourceRepository

    @Binds
    @Singleton
    abstract fun bindMilestoneRepository(
        impl: MilestoneRepositoryImpl
    ): MilestoneRepository

    @Binds
    @Singleton
    abstract fun bindAchievementRepository(
        impl: AchievementRepositoryImpl
    ): AchievementRepository

    @Binds
    @Singleton
    abstract fun bindQuoteRepository(
        impl: QuoteRepositoryImpl
    ): QuoteRepository

    @Binds
    @Singleton
    abstract fun bindChallengeRepository(
        impl: ChallengeRepositoryImpl
    ): ChallengeRepository
}
