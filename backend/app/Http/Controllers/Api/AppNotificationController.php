<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\StoreAppNotificationRequest;
use App\Http\Resources\AppNotificationResource;
use App\Services\NotificationService;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;

class AppNotificationController extends Controller
{
    public function __construct(
        private NotificationService $notificationService
    ) {}

    public function index(): AnonymousResourceCollection
    {
        return AppNotificationResource::collection(
            $this->notificationService->getAll(request()->user()->id)
        );
    }

    public function unread(): AnonymousResourceCollection
    {
        return AppNotificationResource::collection(
            $this->notificationService->getUnread(request()->user()->id)
        );
    }

    public function unreadCount(): JsonResponse
    {
        return response()->json([
            'count' => $this->notificationService->getUnreadCount(request()->user()->id),
        ]);
    }

    public function store(StoreAppNotificationRequest $request): JsonResponse
    {
        $data = $request->validated();
        $notification = $this->notificationService->create(
            request()->user()->id,
            $data['title'],
            $data['message'],
            $data['type'],
            $data['related_id'] ?? ''
        );

        return response()->json(new AppNotificationResource($notification), 201);
    }

    public function markAsRead(int $id): JsonResponse
    {
        $this->notificationService->markAsRead($id, request()->user()->id);
        return response()->json(['message' => 'Marked as read']);
    }

    public function markAllAsRead(): JsonResponse
    {
        $this->notificationService->markAllAsRead(request()->user()->id);
        return response()->json(['message' => 'All marked as read']);
    }
}
