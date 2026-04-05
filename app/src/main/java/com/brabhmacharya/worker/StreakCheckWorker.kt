package com.brabhmacharya.worker

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.common.Constants
import com.domain.repository.StreakRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber

@HiltWorker
class StreakCheckWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val streakRepository: StreakRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val statistics = streakRepository.getStatistics()
            val currentStreak = statistics.currentStreak

            if (currentStreak > 0 && Constants.STREAK_MILESTONES.contains(currentStreak)) {
                sendMilestoneNotification(currentStreak)
            }

            Timber.d("StreakCheckWorker completed. Current streak: $currentStreak")
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "StreakCheckWorker failed")
            Result.retry()
        }
    }

    private fun sendMilestoneNotification(days: Int) {
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val title = when (days) {
            7 -> "🎉 First Week Complete!"
            14 -> "💪 Two Weeks Strong!"
            21 -> "🌟 Three Weeks of Dedication!"
            30 -> "🏆 One Month Milestone!"
            else -> "🔥 $days Day Milestone Reached!"
        }

        val notification = NotificationCompat.Builder(
            applicationContext,
            Constants.CHANNEL_ID_MILESTONES
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText("Congratulations on reaching $days days! Keep up the amazing work!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID_MILESTONE_BASE + days, notification)
    }

    companion object {
        const val NOTIFICATION_ID_MILESTONE_BASE = 2000
    }
}
