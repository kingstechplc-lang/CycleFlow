<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class StoreSymptomLogRequest extends FormRequest
{
    public function authorize(): true
    {
        return true;
    }

    public function rules(): array
    {
        return [
            'date' => 'required|date|date_format:Y-m-d',
            'type' => 'required|string|in:' . implode(',', [
                'cramp','headache','bloating','fatigue','nausea','back_pain',
                'breast_tenderness','acne','insomnia','craving','dizziness','spotting','other'
            ]),
            'severity' => 'nullable|integer|min:1|max:5',
            'notes' => 'nullable|string|max:500',
            'timestamp' => 'nullable|integer',
        ];
    }
}
