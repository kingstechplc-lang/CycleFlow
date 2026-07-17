<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class StoreAppNotificationRequest extends FormRequest
{
    public function authorize(): true
    {
        return true;
    }

    public function rules(): array
    {
        return [
            'title' => 'required|string|max:255',
            'message' => 'required|string|max:2000',
            'type' => 'required|string|in:streak,badge,level_up,prediction,reminder,tip,achievement,system',
            'timestamp' => 'nullable|integer',
            'related_id' => 'nullable|string|max:255',
        ];
    }
}
