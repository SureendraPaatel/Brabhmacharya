package com.brabhmacharya.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.brabhmacharya.MainActivity
import com.brabhmacharya.R
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import com.domain.repository.StreakRepository

@AndroidEntryPoint
class StreakWidgetProvider : AppWidgetProvider() {

    @Inject
    lateinit var streakRepository: StreakRepository

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { widgetId ->
            updateWidget(context, appWidgetManager, widgetId, currentStreak = 0)
        }
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val stats = streakRepository.getStatistics()
                appWidgetIds.forEach { widgetId ->
                    updateWidget(context, appWidgetManager, widgetId, stats.currentStreak)
                }
            } catch (e: Exception) {
                Timber.e(e, "Failed to update streak widget")
            }
        }
    }

    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        currentStreak: Int
    ) {
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val views = RemoteViews(context.packageName, R.layout.widget_streak).apply {
            setTextViewText(R.id.widget_streak_count, currentStreak.toString())
            setTextViewText(
                R.id.widget_streak_label,
                if (currentStreak == 1) "day streak" else "days streak"
            )
            setOnClickPendingIntent(R.id.widget_streak_count, pendingIntent)
        }

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
