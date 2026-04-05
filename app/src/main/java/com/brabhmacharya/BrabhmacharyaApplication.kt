package com.brabhmacharya

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.brabhmacharya.worker.DailyReminderWorker
import com.brabhmacharya.worker.StreakCheckWorker
import com.common.Constants
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class BrahmacharyaApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(
                if (BuildConfig.DEBUG) android.util.Log.DEBUG
                else android.util.Log.ERROR
            )
            .build()

    override fun onCreate() {
        super.onCreate()

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        createNotificationChannels()
        scheduleWorkers()
        Timber.d("Brahmacharya Application started")
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NotificationManager::class.java)

            val reminderChannel = NotificationChannel(
                CHANNEL_ID_REMINDERS,
                "Daily Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily check-in reminder notifications"
            }

            val milestoneChannel = NotificationChannel(
                CHANNEL_ID_MILESTONES,
                "Milestones",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Milestone achievement notifications"
            }

            val motivationChannel = NotificationChannel(
                CHANNEL_ID_MOTIVATION,
                "Daily Motivation",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Motivational messages"
            }

            notificationManager.createNotificationChannels(
                listOf(reminderChannel, milestoneChannel, motivationChannel)
            )
        }
    }

    private fun scheduleWorkers() {
        val workManager = WorkManager.getInstance(this)

        // Schedule daily reminder - runs every 24 hours
        val dailyReminderRequest = PeriodicWorkRequestBuilder<DailyReminderWorker>(
            24, TimeUnit.HOURS
        ).build()

        workManager.enqueueUniquePeriodicWork(
            Constants.WORK_DAILY_REMINDER,
            ExistingPeriodicWorkPolicy.KEEP,
            dailyReminderRequest
        )

        // Schedule streak check - runs every 24 hours
        val streakCheckRequest = PeriodicWorkRequestBuilder<StreakCheckWorker>(
            24, TimeUnit.HOURS
        ).build()

        workManager.enqueueUniquePeriodicWork(
            Constants.WORK_STREAK_CHECK,
            ExistingPeriodicWorkPolicy.KEEP,
            streakCheckRequest
        )
    }

    companion object {
        const val CHANNEL_ID_REMINDERS = "daily_reminders"
        const val CHANNEL_ID_MILESTONES = "milestones"
        const val CHANNEL_ID_MOTIVATION = "motivation"
    }
}
