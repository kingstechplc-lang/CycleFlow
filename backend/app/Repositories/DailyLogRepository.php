<?php

namespace App\Repositories;

use App\Models\DailyLog;
use Illuminate\Database\Eloquent\Collection;

class DailyLogRepository
{
    public function getAllForUser(int $userId): Collection
    {
        return DailyLog::where('user_id', $userId)
            ->orderBy('date', 'desc')
            ->get();
    }

    public function getByDate(int $userId, string $date): ?DailyLog
    {
        return DailyLog::where('user_id', $userId)
            ->where('date', $date)
            ->first();
    }

    public function getBetweenDates(int $userId, string $start, string $end): Collection
    {
        return DailyLog::where('user_id', $userId)
            ->whereBetween('date', [$start, $end])
            ->orderBy('date', 'asc')
            ->get();
    }

    public function create(array $data): DailyLog
    {
        return DailyLog::create($data);
    }

    public function upsert(array $data, array $uniqueBy): DailyLog
    {
        return DailyLog::updateOrCreate($uniqueBy, $data);
    }

    public function deleteByDate(int $userId, string $date): bool
    {
        return (bool) DailyLog::where('user_id', $userId)
            ->where('date', $date)
            ->delete();
    }

    public function deleteForUser(int $userId): void
    {
        DailyLog::where('user_id', $userId)->delete();
    }
}
