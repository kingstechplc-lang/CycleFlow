<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class UserProfile extends Model
{
    protected $fillable = [
        'user_id', 'cycle_length', 'period_length', 'luteal_phase_length',
        'last_period_date', 'app_mode', 'pregnancy_due_date', 'pregnancy_start_date',
        'notification_enabled', 'reminder_time', 'dark_mode', 'name', 'date_of_birth',
        'onboarding_complete', 'last_tool_used', 'pin_enabled', 'pin_hash',
        'sound_enabled', 'pin_attempts', 'pin_locked_until',
    ];

    protected function casts(): array
    {
        return [
            'last_period_date' => 'date:Y-m-d',
            'pregnancy_due_date' => 'date:Y-m-d',
            'pregnancy_start_date' => 'date:Y-m-d',
            'date_of_birth' => 'date:Y-m-d',
            'notification_enabled' => 'boolean',
            'dark_mode' => 'boolean',
            'onboarding_complete' => 'boolean',
            'pin_enabled' => 'boolean',
            'sound_enabled' => 'boolean',
            'pin_attempts' => 'integer',
            'pin_locked_until' => 'integer',
            'cycle_length' => 'integer',
            'period_length' => 'integer',
            'luteal_phase_length' => 'integer',
        ];
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }
}
