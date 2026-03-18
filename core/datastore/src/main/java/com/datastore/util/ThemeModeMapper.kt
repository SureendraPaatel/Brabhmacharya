package com.datastore.util

import com.datastore.model.ThemeMode

object ThemeModeMapper {
    
    fun toDisplayString(themeMode: ThemeMode): String {
        return when (themeMode) {
            ThemeMode.LIGHT -> "Light"
            ThemeMode.DARK -> "Dark"
            ThemeMode.SYSTEM -> "System Default"
        }
    }
    
    fun fromDisplayString(displayString: String): ThemeMode {
        return when (displayString) {
            "Light" -> ThemeMode.LIGHT
            "Dark" -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
    }
    
    fun toIcon(themeMode: ThemeMode): String {
        return when (themeMode) {
            ThemeMode.LIGHT -> "☀️"
            ThemeMode.DARK -> "🌙"
            ThemeMode.SYSTEM -> "⚙️"
        }
    }
}