package com.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.datastore.model.ThemeMode
import com.datastore.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

// Extension to create DataStore instance
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "brahmacharya_preferences"
)

class PreferencesDataSource(private val context: Context) {
    
    private val dataStore = context.dataStore
    
    // ========================================================================
    // PREFERENCE KEYS
    // ========================================================================
    
    private object PreferencesKeys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_DYNAMIC_COLORS = booleanPreferencesKey("use_dynamic_colors")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val REMINDER_TIME_HOUR = intPreferencesKey("reminder_time_hour")
        val REMINDER_TIME_MINUTE = intPreferencesKey("reminder_time_minute")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val AUTO_LOCK_TIMEOUT = intPreferencesKey("auto_lock_timeout")
        val FIRST_LAUNCH = booleanPreferencesKey("first_launch")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LANGUAGE = stringPreferencesKey("language")
        val LAST_BACKUP_TIME = longPreferencesKey("last_backup_time")
        val TOTAL_CHECK_INS = intPreferencesKey("total_check_ins")
        val LONGEST_STREAK = intPreferencesKey("longest_streak")
        val USER_NAME = stringPreferencesKey("user_name")
        val MOTIVATION_STATEMENT = stringPreferencesKey("motivation_statement")
        val JOURNEY_NOTES = stringPreferencesKey("journey_notes")
        val TOTAL_XP = intPreferencesKey("total_xp")
        val LEVEL = intPreferencesKey("level")
        val DARK_MODE_SCHEDULE_ENABLED = booleanPreferencesKey("dark_mode_schedule_enabled")
        val DARK_MODE_START_HOUR = intPreferencesKey("dark_mode_start_hour")
        val DARK_MODE_END_HOUR = intPreferencesKey("dark_mode_end_hour")
    }
    
    // ========================================================================
    // READ PREFERENCES
    // ========================================================================
    
    val userPreferencesFlow: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            mapUserPreferences(preferences)
        }
    
    private fun mapUserPreferences(preferences: Preferences): UserPreferences {
        val themeModeString = preferences[PreferencesKeys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val themeMode = try {
            ThemeMode.valueOf(themeModeString)
        } catch (e: IllegalArgumentException) {
            ThemeMode.SYSTEM
        }
        
        return UserPreferences(
            themeMode = themeMode,
            useDynamicColors = preferences[PreferencesKeys.USE_DYNAMIC_COLORS] ?: false,
            notificationsEnabled = preferences[PreferencesKeys.NOTIFICATIONS_ENABLED] ?: true,
            reminderTimeHour = preferences[PreferencesKeys.REMINDER_TIME_HOUR] ?: 20,
            reminderTimeMinute = preferences[PreferencesKeys.REMINDER_TIME_MINUTE] ?: 0,
            appLockEnabled = preferences[PreferencesKeys.APP_LOCK_ENABLED] ?: false,
            biometricEnabled = preferences[PreferencesKeys.BIOMETRIC_ENABLED] ?: false,
            autoLockTimeout = preferences[PreferencesKeys.AUTO_LOCK_TIMEOUT] ?: 5,
            firstLaunch = preferences[PreferencesKeys.FIRST_LAUNCH] ?: true,
            onboardingCompleted = preferences[PreferencesKeys.ONBOARDING_COMPLETED] ?: false,
            language = preferences[PreferencesKeys.LANGUAGE] ?: "en",
            lastBackupTime = preferences[PreferencesKeys.LAST_BACKUP_TIME] ?: 0L,
            totalCheckIns = preferences[PreferencesKeys.TOTAL_CHECK_INS] ?: 0,
            longestStreak = preferences[PreferencesKeys.LONGEST_STREAK] ?: 0,
            userName = preferences[PreferencesKeys.USER_NAME] ?: "",
            motivationStatement = preferences[PreferencesKeys.MOTIVATION_STATEMENT] ?: "",
            journeyNotes = preferences[PreferencesKeys.JOURNEY_NOTES] ?: "",
            totalXP = preferences[PreferencesKeys.TOTAL_XP] ?: 0,
            level = preferences[PreferencesKeys.LEVEL] ?: 1,
            darkModeScheduleEnabled = preferences[PreferencesKeys.DARK_MODE_SCHEDULE_ENABLED] ?: false,
            darkModeStartHour = preferences[PreferencesKeys.DARK_MODE_START_HOUR] ?: 20,
            darkModeEndHour = preferences[PreferencesKeys.DARK_MODE_END_HOUR] ?: 7
        )
    }
    
    // ========================================================================
    // WRITE PREFERENCES
    // ========================================================================
    
    suspend fun updateThemeMode(themeMode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = themeMode.name
        }
    }
    
    suspend fun updateUseDynamicColors(useDynamic: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.USE_DYNAMIC_COLORS] = useDynamic
        }
    }
    
    suspend fun updateNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.NOTIFICATIONS_ENABLED] = enabled
        }
    }
    
    suspend fun updateReminderTime(hour: Int, minute: Int) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.REMINDER_TIME_HOUR] = hour
            preferences[PreferencesKeys.REMINDER_TIME_MINUTE] = minute
        }
    }
    
    suspend fun updateAppLockEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.APP_LOCK_ENABLED] = enabled
        }
    }
    
    suspend fun updateBiometricEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.BIOMETRIC_ENABLED] = enabled
        }
    }
    
    suspend fun updateAutoLockTimeout(minutes: Int) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_LOCK_TIMEOUT] = minutes
        }
    }
    
    suspend fun setFirstLaunchComplete() {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.FIRST_LAUNCH] = false
        }
    }
    
    suspend fun setOnboardingCompleted() {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.ONBOARDING_COMPLETED] = true
        }
    }
    
    suspend fun updateLanguage(language: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.LANGUAGE] = language
        }
    }
    
    suspend fun updateLastBackupTime(timestamp: Long) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_BACKUP_TIME] = timestamp
        }
    }
    
    suspend fun updateTotalCheckIns(count: Int) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.TOTAL_CHECK_INS] = count
        }
    }
    
    suspend fun incrementTotalCheckIns() {
        dataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.TOTAL_CHECK_INS] ?: 0
            preferences[PreferencesKeys.TOTAL_CHECK_INS] = current + 1
        }
    }
    
    suspend fun updateLongestStreak(streak: Int) {
        dataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.LONGEST_STREAK] ?: 0
            if (streak > current) {
                preferences[PreferencesKeys.LONGEST_STREAK] = streak
            }
        }
    }
    
    suspend fun clearAllPreferences() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    suspend fun updateUserName(name: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.USER_NAME] = name
        }
    }

    suspend fun updateMotivationStatement(statement: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.MOTIVATION_STATEMENT] = statement
        }
    }

    suspend fun updateJourneyNotes(notes: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.JOURNEY_NOTES] = notes
        }
    }

    suspend fun addXP(amount: Int) {
        dataStore.edit { preferences ->
            val currentXP = (preferences[PreferencesKeys.TOTAL_XP] ?: 0) + amount
            preferences[PreferencesKeys.TOTAL_XP] = currentXP
            preferences[PreferencesKeys.LEVEL] = xpToLevel(currentXP)
        }
    }

    suspend fun getTotalXP(): Int {
        val preferences = dataStore.data.catch { emit(emptyPreferences()) }.map { it }.first()
        return preferences[PreferencesKeys.TOTAL_XP] ?: 0
    }
    
    // ========================================================================
    // SPECIFIC GETTERS (for one-time reads)
    // ========================================================================
    
    suspend fun getThemeMode(): ThemeMode {
        val preferences = dataStore.data.catch { emit(emptyPreferences()) }.map { it }.first()
        val themeModeString = preferences[PreferencesKeys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        return try {
            ThemeMode.valueOf(themeModeString)
        } catch (e: IllegalArgumentException) {
            ThemeMode.SYSTEM
        }
    }
    
    suspend fun isFirstLaunch(): Boolean {
        val preferences = dataStore.data.catch { emit(emptyPreferences()) }.map { it }.first()
        return preferences[PreferencesKeys.FIRST_LAUNCH] ?: true
    }
    
    suspend fun isOnboardingCompleted(): Boolean {
        val preferences = dataStore.data.catch { emit(emptyPreferences()) }.map { it }.first()
        return preferences[PreferencesKeys.ONBOARDING_COMPLETED] ?: false
    }
    
    suspend fun isAppLockEnabled(): Boolean {
        val preferences = dataStore.data.catch { emit(emptyPreferences()) }.map { it }.first()
        return preferences[PreferencesKeys.APP_LOCK_ENABLED] ?: false
    }

    suspend fun updateDarkModeSchedule(enabled: Boolean, startHour: Int, endHour: Int) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.DARK_MODE_SCHEDULE_ENABLED] = enabled
            preferences[PreferencesKeys.DARK_MODE_START_HOUR] = startHour
            preferences[PreferencesKeys.DARK_MODE_END_HOUR] = endHour
        }
    }
}

// XP → Level mapping (private top-level helper)
private fun xpToLevel(xp: Int): Int = when {
    xp < 100   -> 1
    xp < 250   -> 2
    xp < 500   -> 3
    xp < 1000  -> 4
    xp < 2000  -> 5
    xp < 3500  -> 6
    xp < 5000  -> 7
    xp < 7500  -> 8
    xp < 10000 -> 9
    else       -> 10
}


