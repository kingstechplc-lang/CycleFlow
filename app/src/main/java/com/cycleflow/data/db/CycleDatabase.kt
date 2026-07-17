package com.cycleflow.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.cycleflow.data.model.*

@Database(
    entities = [
        PeriodLog::class,
        SymptomLog::class,
        MoodLog::class,
        DailyLog::class,
        UserProfile::class,
        GamificationState::class,
        AppNotification::class,
        PendingSync::class
    ],
    version = 3,
    exportSchema = false
)
abstract class CycleDatabase : RoomDatabase() {
    abstract fun periodLogDao(): PeriodLogDao
    abstract fun symptomLogDao(): SymptomLogDao
    abstract fun moodLogDao(): MoodLogDao
    abstract fun dailyLogDao(): DailyLogDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun gamificationDao(): GamificationDao
    abstract fun appNotificationDao(): AppNotificationDao
    abstract fun pendingSyncDao(): PendingSyncDao

    companion object {
        @Volatile
        private var INSTANCE: CycleDatabase? = null

        fun getDatabase(context: Context): CycleDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CycleDatabase::class.java,
                    "cycle_flow_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
