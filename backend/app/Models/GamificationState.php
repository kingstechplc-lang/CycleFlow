<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class GamificationState extends Model
{
    protected $fillable = [
        'user_id', 'total_points', 'current_streak', 'longest_streak',
        'last_log_date', 'level', 'earned_badges', 'tools_used_count',
        'total_logs_count', 'cycles_tracked',
    ];

    protected function casts(): array
    {
        return [
            'last_log_date' => 'date:Y-m-d',
            'total_points' => 'integer',
            'current_streak' => 'integer',
            'longest_streak' => 'integer',
            'level' => 'integer',
            'tools_used_count' => 'integer',
            'total_logs_count' => 'integer',
            'cycles_tracked' => 'integer',
        ];
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }

    public function getEarnedBadgesArrayAttribute(): array
    {
        if (empty($this->earned_badges)) return [];
        return explode(',', $this->earned_badges);
    }
}
