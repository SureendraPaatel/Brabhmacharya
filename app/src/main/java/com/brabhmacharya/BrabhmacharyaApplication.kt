package com.brabhmacharya

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.brabhmacharya.worker.DailyReminderWorker
import com.brabhmacharya.worker.StreakCheckWorker
import com.common.Constants
import com.database.database.AppDatabase
import com.domain.repository.GoalRepository
import com.domain.repository.JournalRepository
import com.domain.repository.StreakRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class BrahmacharyaApplication : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory

    /**
     * Pre-warm the Hilt singleton graph.
     *
     * Hilt lazily creates singletons on first use. Without this, the first
     * call to hiltViewModel() during Compose composition (on the main thread)
     * would trigger Room.databaseBuilder(), DAO construction and repository
     * construction all at once — causing a ~200-400 ms synchronous main-thread
     * block that Choreographer reports as skipped frames.
     *
     * By injecting them here, that work happens during Application.onCreate()
     * while the OS splash screen is still covering the window, so the user
     * never sees a frozen first frame.
     *
     * NOTE: Room.databaseBuilder().build() is LAZY — it creates the wrapper
     * object but does NOT open the SQLite file. The file is opened on the IO
     * thread the first time a DAO query runs.
     */
    @Inject lateinit var appDatabase: AppDatabase
    @Inject lateinit var streakRepository: StreakRepository
    @Inject lateinit var goalRepository: GoalRepository
    @Inject lateinit var journalRepository: JournalRepository

    /**
     * Application-scoped coroutine scope tied to SupervisorJob so one failing
     * child does not cancel siblings. Cancelled in onTerminate() / by the OS
     * when the process dies.
     */
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    // Populated in onCreate() AFTER super.onCreate() injects all @Inject fields,
    // so workerFactory is guaranteed non-null when WorkManager reads this property.
    private lateinit var _workManagerConfiguration: Configuration

    override val workManagerConfiguration: Configuration
        get() = _workManagerConfiguration

    override fun onCreate() {
        super.onCreate()
        // All @Inject fields (workerFactory, appDatabase, …) are now initialized.

        // Build the WorkManager configuration eagerly so it is ready before
        // the first WorkManager.getInstance() call in scheduleWorkers().
        _workManagerConfiguration = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(if (BuildConfig.DEBUG) Log.DEBUG else Log.ERROR)
            .build()

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        Timber.d("Brahmacharya Application started")

        // Notification channels can be created entirely off the main thread.
        // There is no need to delay — channels are idempotent and invisible to
        // the user until a notification is actually posted.
        createNotificationChannelsAsync()
        scheduleWorkers()
    }

    private fun createNotificationChannelsAsync() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Use the structured appScope so the job is properly cancelled with
            // the application instead of leaking a bare CoroutineScope.
            appScope.launch(Dispatchers.IO) {
                try {
                    createNotificationChannels()
                } catch (e: Exception) {
                    Timber.e(e, "Error creating notification channels")
                }
            }
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NotificationManager::class.java)
                ?: run { Timber.w("NotificationManager unavailable"); return }

            notificationManager.createNotificationChannels(
                listOf(
                    NotificationChannel(
                        CHANNEL_ID_REMINDERS,
                        "Daily Reminders",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = "Daily check-in reminder notifications"
                    },
                    NotificationChannel(
                        CHANNEL_ID_MILESTONES,
                        "Milestones",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Milestone achievement notifications"
                    },
                    NotificationChannel(
                        CHANNEL_ID_MOTIVATION,
                        "Daily Motivation",
                        NotificationManager.IMPORTANCE_LOW
                    ).apply {
                        description = "Motivational messages"
                    }
                )
            )
            Timber.d("Notification channels created")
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

    override fun onTerminate() {
        super.onTerminate()
        appScope.cancel()
    }

    companion object {
        const val CHANNEL_ID_REMINDERS = "daily_reminders"
        const val CHANNEL_ID_MILESTONES = "milestones"
        const val CHANNEL_ID_MOTIVATION = "motivation"
    }
}
