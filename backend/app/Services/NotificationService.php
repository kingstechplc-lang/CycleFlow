<?php

namespace App\Services;

use App\Models\AppNotification;
use App\Repositories\AppNotificationRepository;
use Illuminate\Database\Eloquent\Collection;

class NotificationService
{
    public function __construct(
        private AppNotificationRepository $repository
    ) {}

    public function getAll(int $userId): Collection
    {
        return $this->repository->getAllForUser($userId);
    }

    public function getUnread(int $userId): Collection
    {
        return $this->repository->getUnreadForUser($userId);
    }

    public function getUnreadCount(int $userId): int
    {
        return $this->repository->getUnreadCount($userId);
    }

    public function create(int $userId, string $title, string $message, string $type, ?string $relatedId = ''): AppNotification
    {
        return $this->repository->create([
            'user_id' => $userId,
            'title' => $title,
            'message' => $message,
            'type' => $type,
            'timestamp' => now()->timestamp,
            'related_id' => $relatedId ?? '',
        ]);
    }

    public function markAsRead(int $id, int $userId): void
    {
        $this->repository->markAsRead($id, $userId);
    }

    public function markAllAsRead(int $userId): void
    {
        $this->repository->markAllAsRead($userId);
    }

    public function deleteForUser(int $userId): void
    {
        $this->repository->deleteForUser($userId);
    }
}
