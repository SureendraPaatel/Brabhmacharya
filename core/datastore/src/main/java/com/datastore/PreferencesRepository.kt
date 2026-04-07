package com.datastore

import com.datastore.model.ThemeMode
import com.datastore.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesRepository @Inject constructor(
    private val preferencesDataSource: PreferencesDataSource
) {
    
    val userPreferences: Flow<UserPreferences> = preferencesDataSource.userPreferencesFlow
    
    // Theme
    suspend fun setThemeMode(themeMode: ThemeMode) {
        preferencesDataSource.updateThemeMode(themeMode)
    }
    
    suspend fun setUseDynamicColors(useDynamic: Boolean) {
        preferencesDataSource.updateUseDynamicColors(useDynamic)
    }
    
    suspend fun getThemeMode(): ThemeMode {
        return preferencesDataSource.getThemeMode()
    }
    
    // Notifications
    suspend fun setNotificationsEnabled(enabled: Boolean) {
        preferencesDataSource.updateNotificationsEnabled(enabled)
    }
    
    suspend fun setReminderTime(hour: Int, minute: Int) {
        preferencesDataSource.updateReminderTime(hour, minute)
    }
    
    // Security
    suspend fun setAppLockEnabled(enabled: Boolean) {
        preferencesDataSource.updateAppLockEnabled(enabled)
    }
    
    suspend fun setBiometricEnabled(enabled: Boolean) {
        preferencesDataSource.updateBiometricEnabled(enabled)
    }
    
    suspend fun setAutoLockTimeout(minutes: Int) {
        preferencesDataSource.updateAutoLockTimeout(minutes)
    }
    
    suspend fun isAppLockEnabled(): Boolean {
        return preferencesDataSource.isAppLockEnabled()
    }
    
    // Onboarding
    suspend fun completeFirstLaunch() {
        preferencesDataSource.setFirstLaunchComplete()
    }
    
    suspend fun completeOnboarding() {
        preferencesDataSource.setOnboardingCompleted()
    }
    
    suspend fun isFirstLaunch(): Boolean {
        return preferencesDataSource.isFirstLaunch()
    }
    
    suspend fun isOnboardingCompleted(): Boolean {
        return preferencesDataSource.isOnboardingCompleted()
    }
    
    // Language
    suspend fun setLanguage(language: String) {
        preferencesDataSource.updateLanguage(language)
    }
    
    // Statistics
    suspend fun updateLastBackupTime(timestamp: Long) {
        preferencesDataSource.updateLastBackupTime(timestamp)
    }
    
    suspend fun incrementCheckIns() {
        preferencesDataSource.incrementTotalCheckIns()
    }
    
    suspend fun updateLongestStreak(streak: Int) {
        preferencesDataSource.updateLongestStreak(streak)
    }
    
    // Reset
    suspend fun clearAllPreferences() {
        preferencesDataSource.clearAllPreferences()
    }

    // Profile
    suspend fun setUserName(name: String) {
        preferencesDataSource.updateUserName(name)
    }

    suspend fun setMotivationStatement(statement: String) {
        preferencesDataSource.updateMotivationStatement(statement)
    }

    suspend fun setJourneyNotes(notes: String) {
        preferencesDataSource.updateJourneyNotes(notes)
    }

    suspend fun addXP(amount: Int) {
        preferencesDataSource.addXP(amount)
    }

    suspend fun getTotalXP(): Int {
        return preferencesDataSource.getTotalXP()
    }

    suspend fun setDarkModeSchedule(enabled: Boolean, startHour: Int, endHour: Int) {
        preferencesDataSource.updateDarkModeSchedule(enabled, startHour, endHour)
    }
}