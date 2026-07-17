package com.cycleflow.notification

import android.content.Context
import androidx.work.*
import com.cycleflow.data.db.CycleDatabase
import com.cycleflow.data.model.AppNotification
import com.cycleflow.data.model.NotificationType
import com.cycleflow.util.DateUtils
import java.util.concurrent.TimeUnit

class ReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        val context = applicationContext
        val db = CycleDatabase.getDatabase(context)
        val profile = db.userProfileDao().getUserProfileSync()

        if (profile?.notificationEnabled != true) return Result.success()

        val soundEnabled = profile.soundEnabled
        val today = DateUtils.today()
        val notificationType = inputData.getString("notification_type") ?: "daily_log"

        when (notificationType) {
            "daily_log" -> {
                NotificationHelper.showNotification(
                    context, NotificationHelper.CHANNEL_REMINDERS,
                    "Time to Log! 📝",
                    "Track your symptoms, mood, or period to keep your streak alive!",
                    NotificationHelper.getNotificationId(1),
                    soundEnabled
                )
                db.appNotificationDao().insertNotification(
                    AppNotification(title = "Time to Log!", message = "Track today to keep your streak alive!",
                        type = NotificationType.REMINDER)
                )
            }
            "period_reminder" -> {
                NotificationHelper.showNotification(
                    context, NotificationHelper.CHANNEL_PREDICTIONS,
                    "Period Approaching 🌸",
                    "Your next period is expected soon. Are you prepared?",
                    NotificationHelper.getNotificationId(2),
                    soundEnabled
                )
            }
            "fertile_window" -> {
                NotificationHelper.showNotification(
                    context, NotificationHelper.CHANNEL_PREDICTIONS,
                    "Fertile Window 🌺",
                    "You're entering your fertile window. Check your predictions!",
                    NotificationHelper.getNotificationId(3),
                    soundEnabled
                )
            }
            "health_tip" -> {
                NotificationHelper.showNotification(
                    context, NotificationHelper.CHANNEL_TIPS,
                    "Daily Health Tip 💡",
                    "Stay hydrated! Aim for 8 glasses of water today.",
                    NotificationHelper.getNotificationId(4),
                    soundEnabled
                )
            }
            "streak_reminder" -> {
                NotificationHelper.showNotification(
                    context, NotificationHelper.CHANNEL_REMINDERS,
                    "Don't Break Your Streak! 🔥",
                    "You've been doing great! Log today to keep your streak going.",
                    NotificationHelper.getNotificationId(5),
                    soundEnabled
                )
            }
        }

        return Result.success()
    }

    companion object {
        fun scheduleDailyLogReminder(context: Context, hour: Int, minute: Int) {
            val dailyRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(calculateInitialDelay(hour, minute), TimeUnit.MILLISECONDS)
                .setInputData(workDataOf("notification_type" to "daily_log"))
                .addTag("daily_log_reminder")
                .build()

            WorkManager.getInstance(context)
                .enqueueUniqueWork("daily_log_reminder", ExistingWorkPolicy.REPLACE, dailyRequest)
        }

        fun schedulePeriodicReminders(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build()

            val periodicWork = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
                .setConstraints(constraints)
                .setInputData(workDataOf("notification_type" to "health_tip"))
                .addTag("health_tips")
                .build()

            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork("health_tips", ExistingPeriodicWorkPolicy.KEEP, periodicWork)
        }

        fun cancelAllReminders(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork("daily_log_reminder")
            WorkManager.getInstance(context).cancelUniqueWork("health_tips")
        }

        fun scheduleDailyReminders(context: Context) {
            scheduleDailyLogReminder(context, 9, 0)
            schedulePeriodicReminders(context)
        }

        private fun calculateInitialDelay(hour: Int, minute: Int): Long {
            val cal = java.util.Calendar.getInstance()
            val now = cal.timeInMillis
            cal.set(java.util.Calendar.HOUR_OF_DAY, hour)
            cal.set(java.util.Calendar.MINUTE, minute)
            cal.set(java.util.Calendar.SECOND, 0)
            cal.set(java.util.Calendar.MILLISECOND, 0)

            var target = cal.timeInMillis
            if (target <= now) target += 24 * 60 * 60 * 1000L
            return target - now
        }
    }
}
