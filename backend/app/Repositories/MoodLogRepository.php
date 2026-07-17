<?php

namespace App\Repositories;

use App\Models\MoodLog;
use Illuminate\Database\Eloquent\Collection;

class MoodLogRepository
{
    public function getAllForUser(int $userId): Collection
    {
        return MoodLog::where('user_id', $userId)
            ->orderBy('date', 'desc')
            ->get();
    }

    public function getByDate(int $userId, string $date): ?MoodLog
    {
        return MoodLog::where('user_id', $userId)
            ->where('date', $date)
            ->orderBy('timestamp', 'desc')
            ->first();
    }

    public function getBetweenDates(int $userId, string $start, string $end): Collection
    {
        return MoodLog::where('user_id', $userId)
            ->whereBetween('date', [$start, $end])
            ->orderBy('date', 'asc')
            ->get();
    }

    public function create(array $data): MoodLog
    {
        return MoodLog::create($data);
    }

    public function upsert(array $data, array $uniqueBy): MoodLog
    {
        return MoodLog::updateOrCreate($uniqueBy, $data);
    }

    public function delete(int $id, int $userId): bool
    {
        return (bool) MoodLog::where('id', $id)->where('user_id', $userId)->delete();
    }

    public function deleteForUser(int $userId): void
    {
        MoodLog::where('user_id', $userId)->delete();
    }
}
