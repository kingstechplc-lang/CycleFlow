package com.cycleflow.data.repository

import com.cycleflow.data.db.*
import com.cycleflow.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class CycleRepository(
    private val periodLogDao: PeriodLogDao,
    private val symptomLogDao: SymptomLogDao,
    private val moodLogDao: MoodLogDao,
    private val dailyLogDao: DailyLogDao,
    private val userProfileDao: UserProfileDao,
    private val gamificationDao: GamificationDao,
    private val appNotificationDao: AppNotificationDao,
    val pendingSyncDao: PendingSyncDao
) {
    val allPeriodLogs: Flow<List<PeriodLog>> = periodLogDao.getAllPeriodLogs()
    val allSymptomLogs: Flow<List<SymptomLog>> = symptomLogDao.getAllSymptomLogs()
    val allMoodLogs: Flow<List<MoodLog>> = moodLogDao.getAllMoodLogs()
    val allDailyLogs: Flow<List<DailyLog>> = dailyLogDao.getAllDailyLogs()
    val userProfile: Flow<UserProfile?> = userProfileDao.getUserProfile()
    val gamificationState: Flow<GamificationState?> = gamificationDao.getGamificationState()
    val allNotifications: Flow<List<AppNotification>> = appNotificationDao.getAllNotifications()
    val unreadNotificationCount: Flow<Int> = appNotificationDao.getUnreadCount()
    val pendingSyncCount: Flow<Int> = pendingSyncDao.getPendingCount()

    suspend fun getAllPeriodLogsSync(): List<PeriodLog> = periodLogDao.getAllPeriodLogs().first()

    suspend fun getLatestPeriodLog(): PeriodLog? = periodLogDao.getLatestPeriodLog()

    suspend fun getPeriodLogByDate(date: String): PeriodLog? = periodLogDao.getPeriodLogByDate(date)

    suspend fun getPeriodLogsBetween(start: String, end: String): List<PeriodLog> =
        periodLogDao.getPeriodLogsBetween(start, end)

    suspend fun insertPeriodLog(log: PeriodLog) = periodLogDao.insertPeriodLog(log)

    suspend fun deletePeriodLogByDate(date: String) = periodLogDao.deletePeriodLogByDate(date)

    suspend fun getSymptomLogsByDate(date: String): List<SymptomLog> =
        symptomLogDao.getSymptomLogsByDate(date)

    suspend fun getSymptomLogsBetween(start: String, end: String): List<SymptomLog> =
        symptomLogDao.getSymptomLogsBetween(start, end)

    suspend fun insertSymptomLog(log: SymptomLog) = symptomLogDao.insertSymptomLog(log)

    suspend fun deleteSymptomLog(log: SymptomLog) = symptomLogDao.deleteSymptomLog(log)

    suspend fun getMoodByDate(date: String): MoodLog? = moodLogDao.getMoodByDate(date)

    suspend fun getMoodLogsBetween(start: String, end: String): List<MoodLog> =
        moodLogDao.getMoodLogsBetween(start, end)

    suspend fun insertMoodLog(log: MoodLog) = moodLogDao.insertMoodLog(log)

    suspend fun deleteMoodLog(log: MoodLog) = moodLogDao.deleteMoodLog(log)

    suspend fun getDailyLogByDate(date: String): DailyLog? = dailyLogDao.getDailyLogByDate(date)

    suspend fun getDailyLogsBetween(start: String, end: String): List<DailyLog> =
        dailyLogDao.getDailyLogsBetween(start, end)

    suspend fun insertDailyLog(log: DailyLog) = dailyLogDao.insertDailyLog(log)

    suspend fun deleteDailyLog(log: DailyLog) = dailyLogDao.deleteDailyLog(log)

    suspend fun getUserProfileSync(): UserProfile? = userProfileDao.getUserProfileSync()

    suspend fun insertOrUpdateProfile(profile: UserProfile) =
        userProfileDao.insertOrUpdateProfile(profile)

    suspend fun deleteAllData() {
        periodLogDao.deleteAll()
        symptomLogDao.deleteAll()
        moodLogDao.deleteAll()
        dailyLogDao.deleteAll()
        gamificationDao.deleteAll()
        appNotificationDao.deleteAll()
        pendingSyncDao.deleteAll()
    }

    suspend fun getAllPendingSyncs(): List<PendingSync> = pendingSyncDao.getAllPendingSync()

    suspend fun insertPendingSync(sync: PendingSync) = pendingSyncDao.insert(sync)

    suspend fun deletePendingSync(sync: PendingSync) = pendingSyncDao.delete(sync)

    suspend fun getGamificationSync(): GamificationState? = gamificationDao.getGamificationStateSync()

    suspend fun saveGamification(state: GamificationState) = gamificationDao.insertOrUpdate(state)

    suspend fun updateGamificationPoints(points: Int, level: Int) =
        gamificationDao.updatePointsAndLevel(points, level)

    suspend fun updateGamificationStreak(streak: Int, longest: Int, date: String) =
        gamificationDao.updateStreak(streak, longest, date)

    suspend fun updateGamificationBadges(badges: String) = gamificationDao.updateBadges(badges)

    suspend fun insertNotification(notification: AppNotification) =
        appNotificationDao.insertNotification(notification)

    suspend fun getUnreadNotifications(): List<AppNotification> =
        appNotificationDao.getUnreadNotifications()

    suspend fun markNotificationRead(id: Long) = appNotificationDao.markAsRead(id)

    suspend fun markAllNotificationsRead() = appNotificationDao.markAllAsRead()
}
