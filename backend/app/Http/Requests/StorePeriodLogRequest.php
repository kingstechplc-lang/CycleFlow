<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class StorePeriodLogRequest extends FormRequest
{
    public function authorize(): true
    {
        return true;
    }

    public function rules(): array
    {
        return [
            'date' => 'required|date|date_format:Y-m-d',
            'flow_level' => 'required|string|in:none,light,medium,heavy,very_heavy',
            'notes' => 'nullable|string|max:1000',
            'timestamp' => 'nullable|integer',
        ];
    }
}
