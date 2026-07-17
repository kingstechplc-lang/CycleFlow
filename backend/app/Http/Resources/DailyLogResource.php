<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class DailyLogResource extends JsonResource
{
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'date' => $this->date->format('Y-m-d'),
            'weight' => $this->weight,
            'temperature' => $this->temperature,
            'sleep_hours' => $this->sleep_hours,
            'notes' => $this->notes,
            'is_pregnancy_mode' => $this->is_pregnancy_mode,
            'is_pregnancy_test_positive' => $this->is_pregnancy_test_positive,
            'pregnancy_weeks' => $this->pregnancy_weeks,
            'intercourse_logged' => $this->intercourse_logged,
            'timestamp' => $this->timestamp ?? $this->created_at?->timestamp,
            'created_at' => $this->created_at,
            'updated_at' => $this->updated_at,
        ];
    }
}
