<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class UpdateUserProfileRequest extends FormRequest
{
    public function authorize(): true
    {
        return true;
    }

    public function rules(): array
    {
        return [
            'cycle_length' => 'nullable|integer|min:20|max:45',
            'period_length' => 'nullable|integer|min:1|max:15',
            'luteal_phase_length' => 'nullable|integer|min:10|max:18',
            'last_period_date' => 'nullable|date|date_format:Y-m-d',
            'app_mode' => 'nullable|string|in:tracking,pregnancy,trying_to_conceive',
            'pregnancy_due_date' => 'nullable|date|date_format:Y-m-d',
            'pregnancy_start_date' => 'nullable|date|date_format:Y-m-d',
            'notification_enabled' => 'nullable|boolean',
            'reminder_time' => 'nullable|string|date_format:H:i',
            'dark_mode' => 'nullable|boolean',
            'name' => 'nullable|string|max:255',
            'date_of_birth' => 'nullable|date|date_format:Y-m-d',
            'onboarding_complete' => 'nullable|boolean',
            'last_tool_used' => 'nullable|string|max:255',
            'pin_enabled' => 'nullable|boolean',
            'pin_hash' => 'nullable|string|max:255',
            'sound_enabled' => 'nullable|boolean',
        ];
    }
}
