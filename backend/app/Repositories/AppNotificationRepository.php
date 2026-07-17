<?php

namespace App\Repositories;

use App\Models\AppNotification;
use Illuminate\Database\Eloquent\Collection;

class AppNotificationRepository
{
    public function getAllForUser(int $userId): Collection
    {
        return AppNotification::where('user_id', $userId)
            ->orderBy('timestamp', 'desc')
            ->get();
    }

    public function getUnreadForUser(int $userId): Collection
    {
        return AppNotification::where('user_id', $userId)
            ->where('is_read', false)
            ->orderBy('timestamp', 'desc')
            ->get();
    }

    public function getUnreadCount(int $userId): int
    {
        return AppNotification::where('user_id', $userId)
            ->where('is_read', false)
            ->count();
    }

    public function create(array $data): AppNotification
    {
        return AppNotification::create($data);
    }

    public function markAsRead(int $id, int $userId): void
    {
        AppNotification::where('id', $id)
            ->where('user_id', $userId)
            ->update(['is_read' => true]);
    }

    public function markAllAsRead(int $userId): void
    {
        AppNotification::where('user_id', $userId)
            ->where('is_read', false)
            ->update(['is_read' => true]);
    }

    public function deleteForUser(int $userId): void
    {
        AppNotification::where('user_id', $userId)->delete();
    }
}
