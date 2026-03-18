package com.brabhmacharya

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class BrahmacharyaApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    //  WorkManager 2.8.0+ uses a *property*, not a function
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
        Timber.d("Brahmacharya Application started")
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NotificationManager::class.java)

            val reminderChannel = NotificationChannel(
                CHANNEL_ID_REMINDERS,
                "Daily Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            )

            val milestoneChannel = NotificationChannel(
                CHANNEL_ID_MILESTONES,
                "Milestones",
                NotificationManager.IMPORTANCE_HIGH
            )

            val motivationChannel = NotificationChannel(
                CHANNEL_ID_MOTIVATION,
                "Daily Motivation",
                NotificationManager.IMPORTANCE_LOW
            )

            notificationManager.createNotificationChannels(
                listOf(reminderChannel, milestoneChannel, motivationChannel)
            )
        }
    }

    companion object {
        const val CHANNEL_ID_REMINDERS = "daily_reminders"
        const val CHANNEL_ID_MILESTONES = "milestones"
        const val CHANNEL_ID_MOTIVATION = "motivation"
    }
}
