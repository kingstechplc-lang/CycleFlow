<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class GamificationResource extends JsonResource
{
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'total_points' => $this->total_points,
            'current_streak' => $this->current_streak,
            'longest_streak' => $this->longest_streak,
            'last_log_date' => $this->last_log_date?->format('Y-m-d'),
            'level' => $this->level,
            'earned_badges' => $this->earned_badges,
            'tools_used_count' => $this->tools_used_count,
            'total_logs_count' => $this->total_logs_count,
            'cycles_tracked' => $this->cycles_tracked,
            'created_at' => $this->created_at,
            'updated_at' => $this->updated_at,
        ];
    }
}
