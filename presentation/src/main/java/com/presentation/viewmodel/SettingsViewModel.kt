package com.presentation.viewmodel

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.datastore.PreferencesRepository
import com.datastore.model.ThemeMode
import com.datastore.model.UserPreferences
import com.domain.model.Goal
import com.domain.model.GoalCategory
import com.domain.model.GoalStatus
import com.domain.model.Journal
import com.domain.model.Mood
import com.domain.model.Streak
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

    private val _importState = MutableStateFlow<String?>(null)
    val importState: StateFlow<String?> = _importState.asStateFlow()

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

    fun setDarkModeSchedule(enabled: Boolean, startHour: Int, endHour: Int) {
        viewModelScope.launch {
            preferencesRepository.setDarkModeSchedule(enabled, startHour, endHour)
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

    fun importData(context: Context, uri: Uri) {
        viewModelScope.launch {
            _importState.value = "Importing data..."
            try {
                val json = context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
                    ?: throw IllegalStateException("Cannot read file")

                val root = JSONObject(json)
                var journalCount = 0
                var streakCount = 0
                var goalCount = 0

                val journalsArray: JSONArray? = root.optJSONArray("journals")
                if (journalsArray != null) {
                    for (i in 0 until journalsArray.length()) {
                        val obj = journalsArray.getJSONObject(i)
                        val tagsArray = obj.optJSONArray("tags")
                        val tags = mutableListOf<String>()
                        if (tagsArray != null) {
                            for (j in 0 until tagsArray.length()) tags.add(tagsArray.getString(j))
                        }
                        val journal = Journal(
                            title = obj.optString("title", "Untitled"),
                            content = obj.optString("content", ""),
                            date = obj.optLong("date", System.currentTimeMillis()),
                            mood = obj.optString("mood").takeIf { it.isNotEmpty() }?.let {
                                runCatching { Mood.valueOf(it) }.getOrNull()
                            },
                            tags = tags,
                            isFavorite = obj.optBoolean("isFavorite", false),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                        )
                        journalRepository.insertJournal(journal)
                        journalCount++
                    }
                }

                val streaksArray: JSONArray? = root.optJSONArray("streaks")
                if (streaksArray != null) {
                    for (i in 0 until streaksArray.length()) {
                        val obj = streaksArray.getJSONObject(i)
                        val streak = Streak(
                            date = obj.optLong("date", System.currentTimeMillis()),
                            successful = obj.optBoolean("successful", true),
                            notes = obj.optString("notes").takeIf { it.isNotEmpty() },
                            mood = obj.optString("mood").takeIf { it.isNotEmpty() }?.let {
                                runCatching { Mood.valueOf(it) }.getOrNull()
                            },
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                        )
                        streakRepository.insertStreak(streak)
                        streakCount++
                    }
                }

                val goalsArray: JSONArray? = root.optJSONArray("goals")
                if (goalsArray != null) {
                    for (i in 0 until goalsArray.length()) {
                        val obj = goalsArray.getJSONObject(i)
                        val goal = Goal(
                            title = obj.optString("title", "Goal"),
                            description = obj.optString("description").takeIf { it.isNotEmpty() },
                            targetDays = obj.optInt("targetDays", 30),
                            currentProgress = obj.optInt("currentProgress", 0),
                            startDate = obj.optLong("startDate", System.currentTimeMillis()),
                            targetDate = obj.optLong("targetDate", 0L).takeIf { it != 0L },
                            completed = obj.optBoolean("completed", false),
                            completedDate = obj.optLong("completedDate", 0L).takeIf { it != 0L },
                            category = obj.optString("category").takeIf { it.isNotEmpty() }?.let {
                                runCatching { GoalCategory.valueOf(it) }.getOrNull()
                            } ?: GoalCategory.PERSONAL,
                            status = obj.optString("status").takeIf { it.isNotEmpty() }?.let {
                                runCatching { GoalStatus.valueOf(it) }.getOrNull()
                            } ?: GoalStatus.ACTIVE,
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                        )
                        goalRepository.insertGoal(goal)
                        goalCount++
                    }
                }

                _importState.value = "✅ Imported $journalCount journals, $streakCount check-ins, $goalCount goals"
            } catch (e: Exception) {
                Timber.e(e, "Import failed")
                _importState.value = "❌ Import failed: ${e.message}"
            }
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
