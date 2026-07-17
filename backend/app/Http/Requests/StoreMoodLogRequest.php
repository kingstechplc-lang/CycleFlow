<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class StoreMoodLogRequest extends FormRequest
{
    public function authorize(): true
    {
        return true;
    }

    public function rules(): array
    {
        return [
            'date' => 'required|date|date_format:Y-m-d',
            'mood' => 'required|string|in:' . implode(',', [
                'happy','sad','anxious','irritable','calm',
                'energetic','tired','emotional','focused','confident'
            ]),
            'note' => 'nullable|string|max:500',
            'timestamp' => 'nullable|integer',
        ];
    }
}
