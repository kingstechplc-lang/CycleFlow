<?php

namespace Database\Factories;

use App\Models\SymptomLog;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;

class SymptomLogFactory extends Factory
{
    protected $model = SymptomLog::class;

    public function definition(): array
    {
        return [
            'user_id' => User::factory(),
            'date' => fake()->date('Y-m-d'),
            'type' => fake()->randomElement([
                'cramp', 'headache', 'bloating', 'fatigue', 'nausea',
                'back_pain', 'breast_tenderness', 'acne', 'insomnia',
                'craving', 'dizziness', 'spotting', 'other'
            ]),
            'severity' => fake()->numberBetween(1, 5),
            'notes' => fake()->optional()->sentence(),
            'timestamp' => now()->timestamp,
        ];
    }
}
