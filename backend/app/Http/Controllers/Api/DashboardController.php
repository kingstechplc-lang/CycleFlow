<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Resources\AppNotificationResource;
use App\Http\Resources\GamificationResource;
use App\Http\Resources\UserProfileResource;
use App\Repositories\AppNotificationRepository;
use App\Repositories\GamificationRepository;
use App\Repositories\UserProfileRepository;
use Illuminate\Http\JsonResponse;

class DashboardController extends Controller
{
    public function __construct(
        private UserProfileRepository $profileRepo,
        private GamificationRepository $gamificationRepo,
        private AppNotificationRepository $notificationRepo
    ) {}

    public function index(): JsonResponse
    {
        $userId = request()->user()->id;

        $profile = $this->profileRepo->getByUser($userId);
        $gamification = $this->gamificationRepo->getByUser($userId);
        $unreadCount = $this->notificationRepo->getUnreadCount($userId);

        return response()->json([
            'profile' => $profile ? new UserProfileResource($profile) : null,
            'gamification' => $gamification ? new GamificationResource($gamification) : null,
            'unread_notifications' => $unreadCount,
        ]);
    }
}
