package com.cycleflow.data.repository

import com.cycleflow.data.db.PendingSync
import com.cycleflow.data.model.*
import com.cycleflow.network.ApiClient
import com.cycleflow.network.ApiService
import com.cycleflow.network.dto.*
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject

class SyncRepository(
    private val localRepo: CycleRepository,
    private var api: ApiService?
) {

    private val publicApi = ApiClient.createPublicApi()

    val allPeriodLogs: Flow<List<PeriodLog>> = localRepo.allPeriodLogs
    val allSymptomLogs: Flow<List<SymptomLog>> = localRepo.allSymptomLogs
    val allMoodLogs: Flow<List<MoodLog>> = localRepo.allMoodLogs
    val allDailyLogs: Flow<List<DailyLog>> = localRepo.allDailyLogs
    val userProfile: Flow<UserProfile?> = localRepo.userProfile
    val gamificationState: Flow<GamificationState?> = localRepo.gamificationState
    val allNotifications: Flow<List<AppNotification>> = localRepo.allNotifications
    val unreadNotificationCount: Flow<Int> = localRepo.unreadNotificationCount
    val pendingSyncCount: Flow<Int> = localRepo.pendingSyncCount

    fun isOnline(): Boolean = api != null

    fun initializeApi(token: String?) {
        api = if (token != null) ApiClient.createAuthenticatedApi(token) else null
    }

    fun getPendingCountFlow(): Flow<Int> = localRepo.pendingSyncCount

    // ===== AUTH (no token required) =====

    suspend fun login(email: String, password: String): Result<AuthResponse> = runCatching {
        val response = publicApi.login(AuthRequest(email, password))
        if (response.isSuccessful) response.body()!!
        else throw Exception(response.errorBody()?.string() ?: "Login failed")
    }

    suspend fun register(email: String, password: String): Result<AuthResponse> = runCatching {
        val response = publicApi.register(AuthRequest(email, password))
        if (response.isSuccessful) response.body()!!
        else throw Exception(response.errorBody()?.string() ?: "Registration failed")
    }

    // ===== PENDING SYNC PROCESSING =====

    suspend fun processPendingSyncs(): SyncSummary {
        val pendingItems = localRepo.getAllPendingSyncs()
        if (pendingItems.isEmpty()) return SyncSummary(0, 0)
        var success = 0
        var failure = 0
        val api = api ?: return SyncSummary(0, pendingItems.size)

        for (item in pendingItems) {
            val ok = try {
                executePendingSync(api, item)
            } catch (_: Exception) {
                localRepo.pendingSyncDao.incrementRetry(item.id)
                false
            }
            if (ok) {
                localRepo.deletePendingSync(item)
                success++
            } else {
                failure++
            }
        }
        return SyncSummary(success, failure)
    }

    private suspend fun executePendingSync(api: ApiService, item: PendingSync): Boolean {
        return when (item.entityType to item.action) {
            "period_log" to "create" -> {
                val req = if (item.payload.isNotEmpty()) JSONObject(item.payload) else JSONObject()
                api.createPeriodLog(PeriodLogRequest(
                    date = req.optString("date", item.entityId),
                    flow_level = req.optString("flow_level", "medium"),
                    notes = req.optString("notes", "")
                )).isSuccessful
            }
            "period_log" to "delete" -> {
                api.deletePeriodLog(item.entityId).isSuccessful
            }
            "symptom_log" to "create" -> {
                val req = if (item.payload.isNotEmpty()) JSONObject(item.payload) else JSONObject()
                api.createSymptomLog(SymptomLogRequest(
                    date = req.optString("date", item.entityId),
                    type = req.optString("type", "CRAMP"),
                    severity = req.optInt("severity", 3)
                )).isSuccessful
            }
            "symptom_log" to "delete" -> {
                api.deleteSymptomLog(item.entityId.toLong()).isSuccessful
            }
            "mood_log" to "create" -> {
                val req = if (item.payload.isNotEmpty()) JSONObject(item.payload) else JSONObject()
                api.createMoodLog(MoodLogRequest(
                    date = req.optString("date", item.entityId),
                    mood = req.optString("mood", "HAPPY"),
                    note = req.optString("note", "")
                )).isSuccessful
            }
            "mood_log" to "delete" -> {
                api.deleteMoodLog(item.entityId.toLong()).isSuccessful
            }
            "daily_log" to "create" -> {
                val req = if (item.payload.isNotEmpty()) JSONObject(item.payload) else JSONObject()
                api.createDailyLog(DailyLogRequest(
                    date = req.optString("date", item.entityId),
                    weight = req.optString("weight", "").toDoubleOrNull(),
                    temperature = req.optString("temperature", "").toDoubleOrNull(),
                    sleep_hours = req.optString("sleep_hours", "").toDoubleOrNull(),
                    notes = req.optString("notes", ""),
                    intercourse_logged = req.optBoolean("intercourse_logged", false)
                )).isSuccessful
            }
            "daily_log" to "delete" -> {
                api.deleteDailyLog(item.entityId).isSuccessful
            }
            "profile" to "update" -> {
                val profile = localRepo.getUserProfileSync() ?: return false
                api.updateProfile(UserProfileRequest(
                    cycle_length = profile.cycleLength,
                    period_length = profile.periodLength,
                    luteal_phase_length = profile.lutealPhaseLength,
                    last_period_date = profile.lastPeriodDate.ifEmpty { null },
                    app_mode = profile.appMode.name.lowercase(),
                    notification_enabled = profile.notificationEnabled,
                    reminder_time = profile.reminderTime,
                    dark_mode = profile.darkMode,
                    name = profile.name,
                    onboarding_complete = profile.onboardingComplete,
                    pin_enabled = profile.pinEnabled,
                    sound_enabled = profile.soundEnabled
                )).isSuccessful
            }
            else -> false
        }
    }

    // ===== PERIOD LOGS =====

    suspend fun getAllPeriodLogsSync(): List<PeriodLog> = localRepo.getAllPeriodLogsSync()

    suspend fun getLatestPeriodLog(): PeriodLog? = localRepo.getLatestPeriodLog()

    suspend fun getPeriodLogByDate(date: String): PeriodLog? = localRepo.getPeriodLogByDate(date)

    suspend fun getPeriodLogsBetween(start: String, end: String): List<PeriodLog> =
        localRepo.getPeriodLogsBetween(start, end)

    suspend fun insertPeriodLog(log: PeriodLog) {
        localRepo.insertPeriodLog(log)
        if (api != null) {
            runCatching {
                api.createPeriodLog(
                    PeriodLogRequest(date = log.date, flow_level = log.flowLevel.name.lowercase(), notes = log.notes)
                )
            }.onFailure {
                localRepo.insertPendingSync(PendingSync(
                    entityType = "period_log",
                    entityId = log.date,
                    action = "create",
                    payload = """{"date":"${log.date}","flow_level":"${log.flowLevel.name.lowercase()}","notes":"${log.notes}"}"""
                ))
            }
        } else {
            localRepo.insertPendingSync(PendingSync(
                entityType = "period_log",
                entityId = log.date,
                action = "create",
                payload = """{"date":"${log.date}","flow_level":"${log.flowLevel.name.lowercase()}","notes":"${log.notes}"}"""
            ))
        }
    }

    suspend fun deletePeriodLogByDate(date: String) {
        localRepo.deletePeriodLogByDate(date)
        if (api != null) {
            runCatching { api.deletePeriodLog(date) }.onFailure {
                localRepo.insertPendingSync(PendingSync("period_log", date, "delete"))
            }
        } else {
            localRepo.insertPendingSync(PendingSync("period_log", date, "delete"))
        }
    }

    // ===== SYMPTOM LOGS =====

    suspend fun getSymptomLogsByDate(date: String): List<SymptomLog> =
        localRepo.getSymptomLogsByDate(date)

    suspend fun getSymptomLogsBetween(start: String, end: String): List<SymptomLog> =
        localRepo.getSymptomLogsBetween(start, end)

    suspend fun insertSymptomLog(log: SymptomLog) {
        localRepo.insertSymptomLog(log)
        if (api != null) {
            runCatching {
                api.createSymptomLog(
                    SymptomLogRequest(date = log.date, type = log.type.name.lowercase(), severity = log.severity)
                )
            }.onFailure {
                localRepo.insertPendingSync(PendingSync(
                    entityType = "symptom_log",
                    entityId = log.id.toString(),
                    action = "create",
                    payload = """{"date":"${log.date}","type":"${log.type.name.lowercase()}","severity":"${log.severity}"}"""
                ))
            }
        } else {
            localRepo.insertPendingSync(PendingSync(
                entityType = "symptom_log",
                entityId = log.id.toString(),
                action = "create",
                payload = """{"date":"${log.date}","type":"${log.type.name.lowercase()}","severity":"${log.severity}"}"""
            ))
        }
    }

    suspend fun deleteSymptomLog(log: SymptomLog) {
        localRepo.deleteSymptomLog(log)
        if (api != null) {
            runCatching { api.deleteSymptomLog(log.id) }.onFailure {
                localRepo.insertPendingSync(PendingSync("symptom_log", log.id.toString(), "delete"))
            }
        } else {
            localRepo.insertPendingSync(PendingSync("symptom_log", log.id.toString(), "delete"))
        }
    }

    // ===== MOOD LOGS =====

    suspend fun getMoodByDate(date: String): MoodLog? = localRepo.getMoodByDate(date)

    suspend fun getMoodLogsBetween(start: String, end: String): List<MoodLog> =
        localRepo.getMoodLogsBetween(start, end)

    suspend fun insertMoodLog(log: MoodLog) {
        localRepo.insertMoodLog(log)
        if (api != null) {
            runCatching {
                api.createMoodLog(
                    MoodLogRequest(date = log.date, mood = log.mood.name.lowercase(), note = log.note)
                )
            }.onFailure {
                localRepo.insertPendingSync(PendingSync(
                    entityType = "mood_log",
                    entityId = log.id.toString(),
                    action = "create",
                    payload = """{"date":"${log.date}","mood":"${log.mood.name.lowercase()}","note":"${log.note}"}"""
                ))
            }
        } else {
            localRepo.insertPendingSync(PendingSync(
                entityType = "mood_log",
                entityId = log.id.toString(),
                action = "create",
                payload = """{"date":"${log.date}","mood":"${log.mood.name.lowercase()}","note":"${log.note}"}"""
            ))
        }
    }

    suspend fun deleteMoodLog(log: MoodLog) {
        localRepo.deleteMoodLog(log)
        if (api != null) {
            runCatching { api.deleteMoodLog(log.id) }.onFailure {
                localRepo.insertPendingSync(PendingSync("mood_log", log.id.toString(), "delete"))
            }
        } else {
            localRepo.insertPendingSync(PendingSync("mood_log", log.id.toString(), "delete"))
        }
    }

    // ===== DAILY LOGS =====

    suspend fun getDailyLogByDate(date: String): DailyLog? = localRepo.getDailyLogByDate(date)

    suspend fun getDailyLogsBetween(start: String, end: String): List<DailyLog> =
        localRepo.getDailyLogsBetween(start, end)

    suspend fun insertDailyLog(log: DailyLog) {
        localRepo.insertDailyLog(log)
        val payload = """{"date":"${log.date}","weight":"${log.weight}","temperature":"${log.temperature}","sleep_hours":"${log.sleepHours}","notes":"${log.notes}","intercourse_logged":"${log.intercourseLogged}"}"""
        if (api != null) {
            runCatching {
                api.createDailyLog(
                    DailyLogRequest(
                        date = log.date, weight = log.weight?.toDouble(),
                        temperature = log.temperature?.toDouble(),
                        sleep_hours = log.sleepHours?.toDouble(),
                        notes = log.notes, intercourse_logged = log.intercourseLogged
                    )
                )
            }.onFailure {
                localRepo.insertPendingSync(PendingSync("daily_log", log.date, "create", payload))
            }
        } else {
            localRepo.insertPendingSync(PendingSync("daily_log", log.date, "create", payload))
        }
    }

    suspend fun deleteDailyLog(log: DailyLog) {
        localRepo.deleteDailyLog(log)
        if (api != null) {
            runCatching { api.deleteDailyLog(log.date) }.onFailure {
                localRepo.insertPendingSync(PendingSync("daily_log", log.date, "delete"))
            }
        } else {
            localRepo.insertPendingSync(PendingSync("daily_log", log.date, "delete"))
        }
    }

    // ===== PROFILE =====

    suspend fun getUserProfileSync(): UserProfile? = localRepo.getUserProfileSync()

    suspend fun insertOrUpdateProfile(profile: UserProfile) {
        localRepo.insertOrUpdateProfile(profile)
        if (api != null) {
            runCatching {
                api.updateProfile(
                    UserProfileRequest(
                        cycle_length = profile.cycleLength, period_length = profile.periodLength,
                        luteal_phase_length = profile.lutealPhaseLength,
                        last_period_date = profile.lastPeriodDate.ifEmpty { null },
                        app_mode = profile.appMode.name.lowercase(),
                        notification_enabled = profile.notificationEnabled,
                        reminder_time = profile.reminderTime, dark_mode = profile.darkMode,
                        name = profile.name, onboarding_complete = profile.onboardingComplete,
                        pin_enabled = profile.pinEnabled, sound_enabled = profile.soundEnabled
                    )
                )
            }.onFailure {
                localRepo.insertPendingSync(PendingSync("profile", "1", "update"))
            }
        } else {
            localRepo.insertPendingSync(PendingSync("profile", "1", "update"))
        }
    }

    suspend fun deleteAllData() = localRepo.deleteAllData()

    // ===== GAMIFICATION =====

    suspend fun getGamificationSync(): GamificationState? = localRepo.getGamificationSync()

    suspend fun saveGamification(state: GamificationState) = localRepo.saveGamification(state)

    suspend fun updateGamificationPoints(points: Int, level: Int) =
        localRepo.updateGamificationPoints(points, level)

    suspend fun updateGamificationStreak(streak: Int, longest: Int, date: String) =
        localRepo.updateGamificationStreak(streak, longest, date)

    suspend fun updateGamificationBadges(badges: String) =
        localRepo.updateGamificationBadges(badges)

    // ===== NOTIFICATIONS =====

    suspend fun insertNotification(notification: AppNotification) =
        localRepo.insertNotification(notification)

    suspend fun getUnreadNotifications(): List<AppNotification> =
        localRepo.getUnreadNotifications()

    suspend fun markNotificationRead(id: Long) = localRepo.markNotificationRead(id)

    suspend fun markAllNotificationsRead() = localRepo.markAllNotificationsRead()
}

data class SyncSummary(val synced: Int, val failed: Int)
