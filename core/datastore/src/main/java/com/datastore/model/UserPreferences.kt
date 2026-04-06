package com.datastore.model

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColors: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val reminderTimeHour: Int = 20, // 8 PM default
    val reminderTimeMinute: Int = 0,
    val appLockEnabled: Boolean = false,
    val biometricEnabled: Boolean = false,
    val autoLockTimeout: Int = 5, // minutes
    val firstLaunch: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val language: String = "en",
    val lastBackupTime: Long = 0L,
    val totalCheckIns: Int = 0,
    val longestStreak: Int = 0,
    // Profile fields
    val userName: String = "",
    val motivationStatement: String = "",
    val journeyNotes: String = "",
    // Gamification
    val totalXP: Int = 0,
    val level: Int = 1,
    // Dark mode scheduling
    val darkModeScheduleEnabled: Boolean = false,
    val darkModeStartHour: Int = 20,   // 8 PM
    val darkModeEndHour: Int = 7       // 7 AM
)

enum class ThemeMode {
    LIGHT, DARK, SYSTEM
}