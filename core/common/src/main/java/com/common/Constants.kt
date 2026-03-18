package com.common

object Constants {
    // Database
    const val DATABASE_NAME = "brahmacharya_database"
    const val DATABASE_VERSION = 1

    // Preferences
    const val PREFS_NAME = "brahmacharya_prefs"
    const val ENCRYPTED_PREFS_NAME = "encrypted_prefs"

    // Notification Channels
    const val CHANNEL_ID_REMINDERS = "daily_reminders"
    const val CHANNEL_ID_MILESTONES = "milestones"
    const val CHANNEL_ID_MOTIVATION = "motivation"

    // Work Manager
    const val WORK_DAILY_REMINDER = "daily_reminder_work"
    const val WORK_STREAK_CHECK = "streak_check_work"
    const val WORK_DATA_BACKUP = "data_backup_work"

    // Preferences Keys
    object PrefsKeys {
        // Theme
        const val THEME_MODE = "theme_mode"
        const val USE_DYNAMIC_COLORS = "use_dynamic_colors"

        // Notifications
        const val NOTIFICATION_ENABLED = "notification_enabled"
        const val REMINDER_TIME_HOUR = "reminder_time_hour"
        const val REMINDER_TIME_MINUTE = "reminder_time_minute"

        // Security
        const val APP_LOCK_ENABLED = "app_lock_enabled"
        const val BIOMETRIC_ENABLED = "biometric_enabled"
        const val PIN_CODE = "pin_code"
        const val AUTO_LOCK_TIMEOUT = "auto_lock_timeout"

        // App Settings
        const val FIRST_LAUNCH = "first_launch"
        const val ONBOARDING_COMPLETED = "onboarding_completed"
        const val LANGUAGE = "language"

        // Data
        const val LAST_BACKUP_TIME = "last_backup_time"
        const val TOTAL_CHECK_INS = "total_check_ins"
        const val LONGEST_STREAK = "longest_streak"
    }

    // Date/Time Formats
    const val DATE_FORMAT_FULL = "EEEE, dd MMMM yyyy"
    const val DATE_FORMAT_SHORT = "dd MMM yyyy"
    const val DATE_FORMAT_MONTH_YEAR = "MMMM yyyy"
    const val TIME_FORMAT_12H = "hh:mm a"
    const val TIME_FORMAT_24H = "HH:mm"

    // Streak Milestones (for notifications)
    val STREAK_MILESTONES = listOf(7, 14, 21, 30, 45, 60, 75, 90, 108, 150, 200, 250, 300, 365)

    // App Lock Timeout Options (in minutes)
    val AUTO_LOCK_TIMEOUTS = listOf(0, 1, 5, 15, 30, 60)

    // Journal Character Limits
    const val JOURNAL_TITLE_MAX_LENGTH = 200
    const val JOURNAL_CONTENT_MAX_LENGTH = 5000

    // Goal Character Limits
    const val GOAL_TITLE_MAX_LENGTH = 200
    const val GOAL_DESCRIPTION_MAX_LENGTH = 500
}