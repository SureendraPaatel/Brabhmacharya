package com.presentation.viewmodel

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.datastore.PreferencesRepository
import com.datastore.model.ThemeMode
import com.datastore.model.UserPreferences
import com.domain.repository.GoalRepository
import com.domain.repository.JournalRepository
import com.domain.repository.StreakRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import timber.log.Timber
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val journalRepository: JournalRepository,
    private val streakRepository: StreakRepository,
    private val goalRepository: GoalRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences?> = preferencesRepository.userPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _exportState = MutableStateFlow<String?>(null)
    val exportState: StateFlow<String?> = _exportState.asStateFlow()

    fun setThemeMode(theme: String) {
        viewModelScope.launch {
            val mode = when (theme.uppercase()) {
                "LIGHT" -> ThemeMode.LIGHT
                "DARK" -> ThemeMode.DARK
                else -> ThemeMode.SYSTEM
            }
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNotificationsEnabled(enabled)
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferencesRepository.setReminderTime(hour, minute)
        }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAppLockEnabled(enabled)
        }
    }

    fun setUseDynamicColors(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setUseDynamicColors(enabled)
        }
    }

    fun exportData(context: Context) {
        viewModelScope.launch {
            _exportState.value = "Exporting data..."
            try {
                val journals = journalRepository.getAllJournals().first()
                val streaks = streakRepository.getAllStreaks().first()
                val goals = goalRepository.getAllGoals().first()

                val journalsArray = JSONArray()
                journals.forEach { journal ->
                    journalsArray.put(JSONObject().apply {
                        put("id", journal.id)
                        put("title", journal.title)
                        put("content", journal.content)
                        put("date", journal.date)
                        put("mood", journal.mood?.name)
                        put("tags", JSONArray(journal.tags))
                        put("isFavorite", journal.isFavorite)
                        put("createdAt", journal.createdAt)
                        put("updatedAt", journal.updatedAt)
                    })
                }

                val streaksArray = JSONArray()
                streaks.forEach { streak ->
                    streaksArray.put(JSONObject().apply {
                        put("id", streak.id)
                        put("date", streak.date)
                        put("successful", streak.successful)
                        put("notes", streak.notes)
                        put("mood", streak.mood?.name)
                        put("createdAt", streak.createdAt)
                        put("updatedAt", streak.updatedAt)
                    })
                }

                val goalsArray = JSONArray()
                goals.forEach { goal ->
                    goalsArray.put(JSONObject().apply {
                        put("id", goal.id)
                        put("title", goal.title)
                        put("description", goal.description)
                        put("targetDays", goal.targetDays)
                        put("currentProgress", goal.currentProgress)
                        put("startDate", goal.startDate)
                        put("targetDate", goal.targetDate)
                        put("completed", goal.completed)
                        put("completedDate", goal.completedDate)
                        put("category", goal.category.name)
                        put("status", goal.status.name)
                        put("createdAt", goal.createdAt)
                        put("updatedAt", goal.updatedAt)
                    })
                }

                val root = JSONObject().apply {
                    put("exportedAt", System.currentTimeMillis())
                    put("appVersion", "1.0")
                    put("journals", journalsArray)
                    put("streaks", streaksArray)
                    put("goals", goalsArray)
                }

                val jsonContent = root.toString(2)
                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                val fileName = "brahmacharya_backup_$timestamp.json"

                writeToDownloads(context, fileName, jsonContent)

                _exportState.value = "✅ Exported ${journals.size} journals, ${streaks.size} check-ins, ${goals.size} goals to Downloads/$fileName"
            } catch (e: Exception) {
                Timber.e(e, "Export failed")
                _exportState.value = "❌ Export failed: ${e.message}"
            }
        }
    }

    private fun writeToDownloads(context: Context, fileName: String, content: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/json")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Could not create file in Downloads")
            resolver.openOutputStream(uri)?.use { it.write(content.toByteArray()) }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } else {
            @Suppress("DEPRECATION")
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            downloadsDir.mkdirs()
            File(downloadsDir, fileName).writeText(content)
        }
    }

    fun shareApp(context: Context) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Check out Brahmacharya app: https://play.google.com/store/apps/details?id=com.brabhmacharya")
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(Intent.createChooser(intent, "Share Brahmacharya").also { it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
    }

    fun rateApp(context: Context) {
        val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse("market://details?id=com.brabhmacharya"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            val webIntent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://play.google.com/store/apps/details?id=com.brabhmacharya"))
            webIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(webIntent)
        }
    }
}
