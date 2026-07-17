<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class DailyLog extends Model
{
    protected $fillable = [
        'user_id', 'date', 'weight', 'temperature', 'sleep_hours',
        'notes', 'is_pregnancy_mode', 'is_pregnancy_test_positive',
        'pregnancy_weeks', 'intercourse_logged', 'timestamp',
    ];

    protected function casts(): array
    {
        return [
            'date' => 'date:Y-m-d',
            'weight' => 'float',
            'temperature' => 'float',
            'sleep_hours' => 'float',
            'is_pregnancy_mode' => 'boolean',
            'is_pregnancy_test_positive' => 'boolean',
            'pregnancy_weeks' => 'integer',
            'intercourse_logged' => 'boolean',
            'timestamp' => 'integer',
        ];
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }
}
