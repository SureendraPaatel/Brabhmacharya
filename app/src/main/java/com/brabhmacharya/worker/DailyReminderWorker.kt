package com.brabhmacharya.worker

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.brabhmacharya.MainActivity
import com.common.Constants
import com.datastore.PreferencesRepository
import com.domain.usecase.challenge.GenerateDailyChallengesUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber

@HiltWorker
class DailyReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val preferencesRepository: PreferencesRepository,
    private val generateDailyChallengesUseCase: GenerateDailyChallengesUseCase
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            generateDailyChallengesUseCase()
            sendReminderNotification()
            Timber.d("DailyReminderWorker completed")
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "DailyReminderWorker failed")
            Result.retry()
        }
    }

    private fun sendReminderNotification() {
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val openTrackerIntent = Intent(applicationContext, MainActivity::class.java).apply {
            action = ACTION_OPEN_TRACKER
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            REQUEST_CODE_OPEN_TRACKER,
            openTrackerIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            applicationContext,
            Constants.CHANNEL_ID_REMINDERS
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("🕉️ Daily Check-in Reminder")
            .setContentText("Don't forget to check in today and maintain your streak!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(NOTIFICATION_ID_DAILY_REMINDER, notification)
    }

    companion object {
        const val NOTIFICATION_ID_DAILY_REMINDER = 1001
        const val ACTION_OPEN_TRACKER = "com.brabhmacharya.ACTION_OPEN_TRACKER"
        private const val REQUEST_CODE_OPEN_TRACKER = 1001
    }
}
