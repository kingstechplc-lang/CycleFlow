<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class StoreDailyLogRequest extends FormRequest
{
    public function authorize(): true
    {
        return true;
    }

    public function rules(): array
    {
        return [
            'date' => 'required|date|date_format:Y-m-d',
            'weight' => 'nullable|numeric|min:20|max:300',
            'temperature' => 'nullable|numeric|min:35|max:42',
            'sleep_hours' => 'nullable|numeric|min:0|max:24',
            'notes' => 'nullable|string|max:2000',
            'is_pregnancy_mode' => 'nullable|boolean',
            'is_pregnancy_test_positive' => 'nullable|boolean',
            'pregnancy_weeks' => 'nullable|integer|min:1|max:42',
            'intercourse_logged' => 'nullable|boolean',
            'timestamp' => 'nullable|integer',
        ];
    }
}
