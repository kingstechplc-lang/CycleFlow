<?php

namespace App\Repositories;

use App\Models\GamificationState;

class GamificationRepository
{
    public function getByUser(int $userId): ?GamificationState
    {
        return GamificationState::where('user_id', $userId)->first();
    }

    public function createOrUpdate(int $userId, array $data): GamificationState
    {
        return GamificationState::updateOrCreate(
            ['user_id' => $userId],
            $data
        );
    }

    public function updatePointsAndLevel(int $userId, int $points, int $level): void
    {
        GamificationState::where('user_id', $userId)
            ->update(['total_points' => $points, 'level' => $level]);
    }

    public function updateStreak(int $userId, int $streak, int $longest, ?string $date): void
    {
        GamificationState::where('user_id', $userId)
            ->update([
                'current_streak' => $streak,
                'longest_streak' => $longest,
                'last_log_date' => $date,
            ]);
    }

    public function updateBadges(int $userId, string $badges): void
    {
        GamificationState::where('user_id', $userId)
            ->update(['earned_badges' => $badges]);
    }

    public function delete(int $userId): void
    {
        GamificationState::where('user_id', $userId)->delete();
    }
}
