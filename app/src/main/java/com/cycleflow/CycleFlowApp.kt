package com.cycleflow

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.cycleflow.ad.AdManager
import com.cycleflow.data.db.CycleDatabase
import com.cycleflow.notification.NotificationHelper
import com.cycleflow.notification.ReminderWorker

class CycleFlowApp : Application() {
    lateinit var database: CycleDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        database = CycleDatabase.getDatabase(this)
        createNotificationChannels()
        scheduleReminders()
        AdManager.initialize(this)
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            listOf(
                NotificationHelper.CHANNEL_REMINDERS to "Cycle Reminders" to "Daily logging reminders",
                NotificationHelper.CHANNEL_PREDICTIONS to "Cycle Predictions" to "Period and fertility predictions",
                NotificationHelper.CHANNEL_TIPS to "Health Tips" to "Daily health and wellness tips",
                NotificationHelper.CHANNEL_ACHIEVEMENTS to "Achievements" to "Badges, streaks and level ups"
            ).forEach { (channelInfo, description) ->
                val (channelId, channelName) = channelInfo
                val channel = NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_HIGH).apply {
                    this.description = description
                    enableVibration(true)
                    setShowBadge(true)
                }
                val manager = getSystemService(NotificationManager::class.java)
                manager.createNotificationChannel(channel)
            }
        }
    }

    private fun scheduleReminders() {
        ReminderWorker.scheduleDailyLogReminder(this, 9, 0)
        ReminderWorker.schedulePeriodicReminders(this)
    }

    companion object {
        const val CHANNEL_ID = "cycle_flow_reminders"
    }
}
