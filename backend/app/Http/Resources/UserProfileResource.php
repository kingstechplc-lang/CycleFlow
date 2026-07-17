<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class UserProfileResource extends JsonResource
{
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'cycle_length' => $this->cycle_length,
            'period_length' => $this->period_length,
            'luteal_phase_length' => $this->luteal_phase_length,
            'last_period_date' => $this->last_period_date?->format('Y-m-d'),
            'app_mode' => $this->app_mode,
            'pregnancy_due_date' => $this->pregnancy_due_date?->format('Y-m-d'),
            'pregnancy_start_date' => $this->pregnancy_start_date?->format('Y-m-d'),
            'notification_enabled' => $this->notification_enabled,
            'reminder_time' => $this->reminder_time,
            'dark_mode' => $this->dark_mode,
            'name' => $this->name,
            'date_of_birth' => $this->date_of_birth?->format('Y-m-d'),
            'onboarding_complete' => $this->onboarding_complete,
            'last_tool_used' => $this->last_tool_used,
            'pin_enabled' => $this->pin_enabled,
            'sound_enabled' => $this->sound_enabled,
            'created_at' => $this->created_at,
            'updated_at' => $this->updated_at,
        ];
    }
}
