<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class SymptomLog extends Model
{
    protected $fillable = [
        'user_id', 'date', 'type', 'severity', 'notes', 'timestamp',
    ];

    protected function casts(): array
    {
        return [
            'date' => 'date:Y-m-d',
            'severity' => 'integer',
            'timestamp' => 'integer',
        ];
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }
}
