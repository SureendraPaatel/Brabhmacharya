package com.common

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs


// DATE/TIME EXTENSIONS

 // Convert timestamp to formatted date string
fun Long.toDateString(pattern: String = Constants.DATE_FORMAT_SHORT): String {
    return try {
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        sdf.format(Date(this))
    } catch (e: Exception) {
        ""
    }
}

/**
 * Convert timestamp to formatted time string
 */
fun Long.toTimeString(pattern: String = Constants.TIME_FORMAT_12H): String {
    return try {
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        sdf.format(Date(this))
    } catch (e: Exception) {
        ""
    }
}

/**
 * Check if timestamp is today
 */
fun Long.isToday(): Boolean {
    val today = Calendar.getInstance()
    val date = Calendar.getInstance().apply { timeInMillis = this@isToday }

    return today.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
            today.get(Calendar.DAY_OF_YEAR) == date.get(Calendar.DAY_OF_YEAR)
}

/**
 * Check if timestamp is yesterday
 */
fun Long.isYesterday(): Boolean {
    val yesterday = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -1)
    }
    val date = Calendar.getInstance().apply { timeInMillis = this@isYesterday }

    return yesterday.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
            yesterday.get(Calendar.DAY_OF_YEAR) == date.get(Calendar.DAY_OF_YEAR)
}

/**
 * Check if timestamp is in the same week
 */
fun Long.isThisWeek(): Boolean {
    val today = Calendar.getInstance()
    val date = Calendar.getInstance().apply { timeInMillis = this@isThisWeek }

    return today.get(Calendar.YEAR) == date.get(Calendar.YEAR) &&
            today.get(Calendar.WEEK_OF_YEAR) == date.get(Calendar.WEEK_OF_YEAR)
}

/**
 * Get number of days difference between two timestamps
 */
fun Long.daysDifference(other: Long): Int {
    val diff = abs(this - other)
    return TimeUnit.MILLISECONDS.toDays(diff).toInt()
}

/**
 * Get start of day timestamp
 */
fun Long.startOfDay(): Long {
    return Calendar.getInstance().apply {
        timeInMillis = this@startOfDay
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

/**
 * Get end of day timestamp
 */
fun Long.endOfDay(): Long {
    return Calendar.getInstance().apply {
        timeInMillis = this@endOfDay
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }.timeInMillis
}

/**
 * Get relative time string (e.g., "2 hours ago")
 */
fun Long.toRelativeTimeString(): String {
    val now = System.currentTimeMillis()
    val diff = now - this

    return when {
        diff < TimeUnit.MINUTES.toMillis(1) -> "Just now"
        diff < TimeUnit.HOURS.toMillis(1) -> {
            val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
            "$minutes ${if (minutes == 1L) "minute" else "minutes"} ago"
        }
        diff < TimeUnit.DAYS.toMillis(1) -> {
            val hours = TimeUnit.MILLISECONDS.toHours(diff)
            "$hours ${if (hours == 1L) "hour" else "hours"} ago"
        }
        diff < TimeUnit.DAYS.toMillis(7) -> {
            val days = TimeUnit.MILLISECONDS.toDays(diff)
            "$days ${if (days == 1L) "day" else "days"} ago"
        }
        else -> toDateString()
    }
}

/**
 * Get current timestamp
 */
fun now(): Long = System.currentTimeMillis()

/**
 * Get today's start timestamp
 */
fun todayStart(): Long = now().startOfDay()

/**
 * Get today's end timestamp
 */
fun todayEnd(): Long = now().endOfDay()

// ============================================================================
// STRING EXTENSIONS
// ============================================================================

/**
 * Capitalize first letter of each word
 */
fun String.capitalizeWords(): String {
    return split(" ").joinToString(" ") { word ->
        word.lowercase().replaceFirstChar {
            if (it.isLowerCase()) it.titlecase() else it.toString()
        }
    }
}

/**
 * Truncate string with ellipsis
 */
fun String.truncate(maxLength: Int, ellipsis: String = "..."): String {
    return if (length > maxLength) {
        take(maxLength - ellipsis.length) + ellipsis
    } else {
        this
    }
}

/**
 * Check if string is valid email
 */
fun String.isValidEmail(): Boolean {
    val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
    return matches(emailRegex)
}

/**
 * Check if string contains only digits
 */
fun String.isDigitsOnly(): Boolean = all { it.isDigit() }

/**
 * Remove all whitespace
 */
fun String.removeWhitespace(): String = replace("\\s".toRegex(), "")

// ============================================================================
// COLLECTION EXTENSIONS
// ============================================================================

/**
 * Get element at index or default value
 */
fun <T> List<T>.getOrDefault(index: Int, default: T): T {
    return getOrElse(index) { default }
}

/**
 * Check if list is not null and not empty
 */
fun <T> List<T>?.isNotNullOrEmpty(): Boolean {
    return this != null && isNotEmpty()
}

/**
 * Safe sublist
 */
fun <T> List<T>.safeSubList(fromIndex: Int, toIndex: Int): List<T> {
    val from = fromIndex.coerceIn(0, size)
    val to = toIndex.coerceIn(0, size)
    return if (from < to) subList(from, to) else emptyList()
}

// ============================================================================
// NUMBER EXTENSIONS
// ============================================================================

/**
 * Format number with suffix (K, M, B)
 */
fun Int.toCompactString(): String {
    return when {
        this >= 1_000_000_000 -> String.format(Locale.getDefault(), "%.1fB", this / 1_000_000_000.0)
        this >= 1_000_000 -> String.format(Locale.getDefault(), "%.1fM", this / 1_000_000.0)
        this >= 1_000 -> String.format(Locale.getDefault(), "%.1fK", this / 1_000.0)
        else -> toString()
    }
}

/**
 * Format percentage
 */
fun Float.toPercentageString(decimals: Int = 1): String {
    return String.format(Locale.getDefault(), "%.${decimals}f%%", this * 100)
}

/**
 * Clamp value between min and max
 */
fun Int.clamp(min: Int, max: Int): Int = coerceIn(min, max)
fun Float.clamp(min: Float, max: Float): Float = coerceIn(min, max)