package com.cycleflow.network

import com.cycleflow.network.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("auth/register")
    suspend fun register(@Body body: AuthRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body body: AuthRequest): Response<AuthResponse>

    @POST("auth/logout")
    suspend fun logout(): Response<MessageResponse>

    @GET("auth/user")
    suspend fun getUser(): Response<UserResponse>

    @GET("dashboard")
    suspend fun getDashboard(): Response<DashboardResponse>

    @GET("predictions")
    suspend fun getPredictions(): Response<PredictionResponse>

    @GET("period-logs")
    suspend fun getPeriodLogs(): Response<PeriodLogListResponse>

    @GET("period-logs/{date}")
    suspend fun getPeriodLog(@Path("date") date: String): Response<PeriodLogResponse>

    @POST("period-logs")
    suspend fun createPeriodLog(@Body body: PeriodLogRequest): Response<PeriodLogResponse>

    @DELETE("period-logs/{date}")
    suspend fun deletePeriodLog(@Path("date") date: String): Response<MessageResponse>

    @GET("period-logs/between/{start}/{end}")
    suspend fun getPeriodLogsBetween(
        @Path("start") start: String,
        @Path("end") end: String
    ): Response<PeriodLogListResponse>

    @GET("symptom-logs")
    suspend fun getSymptomLogs(): Response<SymptomLogListResponse>

    @GET("symptom-logs/date/{date}")
    suspend fun getSymptomLogsByDate(@Path("date") date: String): Response<SymptomLogListResponse>

    @POST("symptom-logs")
    suspend fun createSymptomLog(@Body body: SymptomLogRequest): Response<SymptomLogResponse>

    @DELETE("symptom-logs/{id}")
    suspend fun deleteSymptomLog(@Path("id") id: Long): Response<MessageResponse>

    @GET("symptom-logs/between/{start}/{end}")
    suspend fun getSymptomLogsBetween(
        @Path("start") start: String,
        @Path("end") end: String
    ): Response<SymptomLogListResponse>

    @GET("mood-logs")
    suspend fun getMoodLogs(): Response<MoodLogListResponse>

    @GET("mood-logs/date/{date}")
    suspend fun getMoodLogByDate(@Path("date") date: String): Response<MoodLogResponse>

    @POST("mood-logs")
    suspend fun createMoodLog(@Body body: MoodLogRequest): Response<MoodLogResponse>

    @DELETE("mood-logs/{id}")
    suspend fun deleteMoodLog(@Path("id") id: Long): Response<MessageResponse>

    @GET("mood-logs/between/{start}/{end}")
    suspend fun getMoodLogsBetween(
        @Path("start") start: String,
        @Path("end") end: String
    ): Response<MoodLogListResponse>

    @GET("daily-logs")
    suspend fun getDailyLogs(): Response<DailyLogListResponse>

    @GET("daily-logs/{date}")
    suspend fun getDailyLog(@Path("date") date: String): Response<DailyLogResponse>

    @POST("daily-logs")
    suspend fun createDailyLog(@Body body: DailyLogRequest): Response<DailyLogResponse>

    @DELETE("daily-logs/{date}")
    suspend fun deleteDailyLog(@Path("date") date: String): Response<MessageResponse>

    @GET("daily-logs/between/{start}/{end}")
    suspend fun getDailyLogsBetween(
        @Path("start") start: String,
        @Path("end") end: String
    ): Response<DailyLogListResponse>

    @GET("profile")
    suspend fun getProfile(): Response<UserProfileResponse>

    @PUT("profile")
    suspend fun updateProfile(@Body body: UserProfileRequest): Response<UserProfileResponse>

    @GET("gamification")
    suspend fun getGamification(): Response<GamificationResponse>

    @GET("gamification/badges")
    suspend fun getBadges(): Response<BadgesResponse>

    @POST("gamification/check-badges")
    suspend fun checkBadges(): Response<CheckBadgesResponse>

    @GET("notifications")
    suspend fun getNotifications(): Response<NotificationListResponse>

    @GET("notifications/unread")
    suspend fun getUnreadNotifications(): Response<NotificationListResponse>

    @GET("notifications/unread/count")
    suspend fun getUnreadCount(): Response<UnreadCountResponse>

    @POST("notifications")
    suspend fun createNotification(@Body body: NotificationRequest): Response<NotificationResponse>

    @POST("notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: Long): Response<MessageResponse>

    @POST("notifications/read-all")
    suspend fun markAllNotificationsRead(): Response<MessageResponse>
}
