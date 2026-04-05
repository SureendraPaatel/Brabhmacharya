package com.brabhmacharya.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    // DispatcherProvider is now provided by CommonModule.bindDispatcherProvider()
}