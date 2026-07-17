<?php

use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\PeriodLogController;
use App\Http\Controllers\Api\SymptomLogController;
use App\Http\Controllers\Api\MoodLogController;
use App\Http\Controllers\Api\DailyLogController;
use App\Http\Controllers\Api\UserProfileController;
use App\Http\Controllers\Api\GamificationController;
use App\Http\Controllers\Api\AppNotificationController;
use App\Http\Controllers\Api\PredictionController;
use App\Http\Controllers\Api\DashboardController;
use Illuminate\Support\Facades\Route;

Route::post('/auth/register', [AuthController::class, 'register']);
Route::post('/auth/login', [AuthController::class, 'login']);

Route::middleware('auth:sanctum')->group(function () {
    Route::post('/auth/logout', [AuthController::class, 'logout']);
    Route::get('/auth/user', [AuthController::class, 'user']);

    Route::get('/dashboard', [DashboardController::class, 'index']);

    Route::get('/predictions', [PredictionController::class, 'index']);

    Route::get('/period-logs', [PeriodLogController::class, 'index']);
    Route::get('/period-logs/{date}', [PeriodLogController::class, 'show']);
    Route::post('/period-logs', [PeriodLogController::class, 'store']);
    Route::delete('/period-logs/{date}', [PeriodLogController::class, 'destroy']);
    Route::get('/period-logs/between/{start}/{end}', [PeriodLogController::class, 'between']);

    Route::get('/symptom-logs', [SymptomLogController::class, 'index']);
    Route::get('/symptom-logs/date/{date}', [SymptomLogController::class, 'byDate']);
    Route::post('/symptom-logs', [SymptomLogController::class, 'store']);
    Route::delete('/symptom-logs/{id}', [SymptomLogController::class, 'destroy']);
    Route::get('/symptom-logs/between/{start}/{end}', [SymptomLogController::class, 'between']);

    Route::get('/mood-logs', [MoodLogController::class, 'index']);
    Route::get('/mood-logs/date/{date}', [MoodLogController::class, 'byDate']);
    Route::post('/mood-logs', [MoodLogController::class, 'store']);
    Route::delete('/mood-logs/{id}', [MoodLogController::class, 'destroy']);
    Route::get('/mood-logs/between/{start}/{end}', [MoodLogController::class, 'between']);

    Route::get('/daily-logs', [DailyLogController::class, 'index']);
    Route::get('/daily-logs/{date}', [DailyLogController::class, 'show']);
    Route::post('/daily-logs', [DailyLogController::class, 'store']);
    Route::delete('/daily-logs/{date}', [DailyLogController::class, 'destroy']);
    Route::get('/daily-logs/between/{start}/{end}', [DailyLogController::class, 'between']);

    Route::get('/profile', [UserProfileController::class, 'show']);
    Route::put('/profile', [UserProfileController::class, 'update']);

    Route::get('/gamification', [GamificationController::class, 'show']);
    Route::get('/gamification/badges', [GamificationController::class, 'badges']);
    Route::post('/gamification/check-badges', [GamificationController::class, 'checkBadges']);

    Route::get('/notifications', [AppNotificationController::class, 'index']);
    Route::get('/notifications/unread', [AppNotificationController::class, 'unread']);
    Route::get('/notifications/unread/count', [AppNotificationController::class, 'unreadCount']);
    Route::post('/notifications', [AppNotificationController::class, 'store']);
    Route::post('/notifications/{id}/read', [AppNotificationController::class, 'markAsRead']);
    Route::post('/notifications/read-all', [AppNotificationController::class, 'markAllAsRead']);
});
