<?php

namespace App\Repositories;

use App\Models\SymptomLog;
use Illuminate\Database\Eloquent\Collection;

class SymptomLogRepository
{
    public function getAllForUser(int $userId): Collection
    {
        return SymptomLog::where('user_id', $userId)
            ->orderBy('date', 'desc')
            ->get();
    }

    public function getByDate(int $userId, string $date): Collection
    {
        return SymptomLog::where('user_id', $userId)
            ->where('date', $date)
            ->orderBy('timestamp', 'desc')
            ->get();
    }

    public function getBetweenDates(int $userId, string $start, string $end): Collection
    {
        return SymptomLog::where('user_id', $userId)
            ->whereBetween('date', [$start, $end])
            ->orderBy('date', 'asc')
            ->get();
    }

    public function create(array $data): SymptomLog
    {
        return SymptomLog::create($data);
    }

    public function delete(int $id, int $userId): bool
    {
        return (bool) SymptomLog::where('id', $id)->where('user_id', $userId)->delete();
    }

    public function deleteForUser(int $userId): void
    {
        SymptomLog::where('user_id', $userId)->delete();
    }

    public function getDistinctTypesForUser(int $userId): array
    {
        return SymptomLog::where('user_id', $userId)
            ->distinct('type')
            ->pluck('type')
            ->toArray();
    }
}
