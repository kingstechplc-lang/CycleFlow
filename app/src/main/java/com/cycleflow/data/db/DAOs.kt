package com.cycleflow.data.db

import androidx.room.*
import com.cycleflow.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PeriodLogDao {
    @Query("SELECT * FROM period_logs ORDER BY date DESC")
    fun getAllPeriodLogs(): Flow<List<PeriodLog>>

    @Query("SELECT * FROM period_logs WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC")
    suspend fun getPeriodLogsBetween(startDate: String, endDate: String): List<PeriodLog>

    @Query("SELECT * FROM period_logs ORDER BY date DESC LIMIT 1")
    suspend fun getLatestPeriodLog(): PeriodLog?

    @Query("SELECT * FROM period_logs WHERE date = :date LIMIT 1")
    suspend fun getPeriodLogByDate(date: String): PeriodLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPeriodLog(log: PeriodLog)

    @Delete
    suspend fun deletePeriodLog(log: PeriodLog)

    @Query("DELETE FROM period_logs WHERE date = :date")
    suspend fun deletePeriodLogByDate(date: String)

    @Query("DELETE FROM period_logs")
    suspend fun deleteAll()
}

@Dao
interface SymptomLogDao {
    @Query("SELECT * FROM symptom_logs ORDER BY date DESC")
    fun getAllSymptomLogs(): Flow<List<SymptomLog>>

    @Query("SELECT * FROM symptom_logs WHERE date = :date ORDER BY timestamp DESC")
    suspend fun getSymptomLogsByDate(date: String): List<SymptomLog>

    @Query("SELECT * FROM symptom_logs WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC")
    suspend fun getSymptomLogsBetween(startDate: String, endDate: String): List<SymptomLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSymptomLog(log: SymptomLog)

    @Delete
    suspend fun deleteSymptomLog(log: SymptomLog)

    @Query("DELETE FROM symptom_logs")
    suspend fun deleteAll()
}

@Dao
interface MoodLogDao {
    @Query("SELECT * FROM mood_logs ORDER BY date DESC")
    fun getAllMoodLogs(): Flow<List<MoodLog>>

    @Query("SELECT * FROM mood_logs WHERE date = :date ORDER BY timestamp DESC LIMIT 1")
    suspend fun getMoodByDate(date: String): MoodLog?

    @Query("SELECT * FROM mood_logs WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC")
    suspend fun getMoodLogsBetween(startDate: String, endDate: String): List<MoodLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoodLog(log: MoodLog)

    @Delete
    suspend fun deleteMoodLog(log: MoodLog)

    @Query("DELETE FROM mood_logs")
    suspend fun deleteAll()
}

@Dao
interface DailyLogDao {
    @Query("SELECT * FROM daily_logs ORDER BY date DESC")
    fun getAllDailyLogs(): Flow<List<DailyLog>>

    @Query("SELECT * FROM daily_logs WHERE date = :date LIMIT 1")
    suspend fun getDailyLogByDate(date: String): DailyLog?

    @Query("SELECT * FROM daily_logs WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC")
    suspend fun getDailyLogsBetween(startDate: String, endDate: String): List<DailyLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyLog(log: DailyLog)

    @Delete
    suspend fun deleteDailyLog(log: DailyLog)

    @Query("DELETE FROM daily_logs")
    suspend fun deleteAll()
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getUserProfileSync(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfile)

    @Query("DELETE FROM user_profile")
    suspend fun deleteProfile()
}

@Dao
interface GamificationDao {
    @Query("SELECT * FROM gamification WHERE id = 1")
    fun getGamificationState(): Flow<GamificationState?>

    @Query("SELECT * FROM gamification WHERE id = 1")
    suspend fun getGamificationStateSync(): GamificationState?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(state: GamificationState)

    @Query("UPDATE gamification SET totalPoints = :points, level = :level WHERE id = 1")
    suspend fun updatePointsAndLevel(points: Int, level: Int)

    @Query("UPDATE gamification SET currentStreak = :streak, longestStreak = :longest, lastLogDate = :date WHERE id = 1")
    suspend fun updateStreak(streak: Int, longest: Int, date: String)

    @Query("UPDATE gamification SET earnedBadges = :badges WHERE id = 1")
    suspend fun updateBadges(badges: String)

    @Query("DELETE FROM gamification")
    suspend fun deleteAll()
}

@Dao
interface AppNotificationDao {
    @Query("SELECT * FROM app_notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<AppNotification>>

    @Query("SELECT * FROM app_notifications WHERE isRead = 0 ORDER BY timestamp DESC")
    suspend fun getUnreadNotifications(): List<AppNotification>

    @Query("SELECT COUNT(*) FROM app_notifications WHERE isRead = 0")
    fun getUnreadCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotification)

    @Query("UPDATE app_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Long)

    @Query("UPDATE app_notifications SET isRead = 1")
    suspend fun markAllAsRead()

    @Query("DELETE FROM app_notifications")
    suspend fun deleteAll()
}
