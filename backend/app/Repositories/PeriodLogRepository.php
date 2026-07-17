<?php

namespace App\Repositories;

use App\Models\PeriodLog;
use Illuminate\Database\Eloquent\Collection;
use Illuminate\Support\Collection as SupportCollection;

class PeriodLogRepository
{
    public function getAllForUser(int $userId): Collection
    {
        return PeriodLog::where('user_id', $userId)
            ->orderBy('date', 'desc')
            ->get();
    }

    public function getBetweenDates(int $userId, string $start, string $end): Collection
    {
        return PeriodLog::where('user_id', $userId)
            ->whereBetween('date', [$start, $end])
            ->orderBy('date', 'asc')
            ->get();
    }

    public function getLatest(int $userId): ?PeriodLog
    {
        return PeriodLog::where('user_id', $userId)
            ->orderBy('date', 'desc')
            ->first();
    }

    public function getByDate(int $userId, string $date): ?PeriodLog
    {
        return PeriodLog::where('user_id', $userId)
            ->where('date', $date)
            ->first();
    }

    public function create(array $data): PeriodLog
    {
        return PeriodLog::create($data);
    }

    public function upsert(array $data, array $uniqueBy): PeriodLog
    {
        return PeriodLog::updateOrCreate($uniqueBy, $data);
    }

    public function deleteByDate(int $userId, string $date): bool
    {
        return (bool) PeriodLog::where('user_id', $userId)
            ->where('date', $date)
            ->delete();
    }

    public function deleteForUser(int $userId): void
    {
        PeriodLog::where('user_id', $userId)->delete();
    }

    public function getCycleStartDates(int $userId): SupportCollection
    {
        return PeriodLog::where('user_id', $userId)
            ->orderBy('date', 'asc')
            ->pluck('date');
    }
}
