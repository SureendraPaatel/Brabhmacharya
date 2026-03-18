package com.security.di
import android.content.Context
import com.brahmacharya.core.security.applock.AppLockManager
import com.brahmacharya.core.security.biometric.BiometricAuthManager
import com.brahmacharya.core.security.encryption.EncryptedPreferencesManager
import com.brahmacharya.core.security.screen.ScreenSecurityManager
import com.security.applock.AppLockManager
import com.security.biometric.BiometricAuthManager
import com.security.encryption.EncryptedPreferencesManager
import com.security.screen.ScreenSecurityManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {
    
    @Provides
    @Singleton
    fun provideBiometricAuthManager(
        @ApplicationContext context: Context
    ): BiometricAuthManager {
        return BiometricAuthManager(context)
    }
    
    @Provides
    @Singleton
    fun provideEncryptedPreferencesManager(
        @ApplicationContext context: Context
    ): EncryptedPreferencesManager {
        return EncryptedPreferencesManager(context)
    }
    
    @Provides
    @Singleton
    fun provideAppLockManager(
        encryptedPreferences: EncryptedPreferencesManager
    ): AppLockManager {
        return AppLockManager(encryptedPreferences)
    }
    
    @Provides
    @Singleton
    fun provideScreenSecurityManager(): ScreenSecurityManager {
        return ScreenSecurityManager()
    }
}