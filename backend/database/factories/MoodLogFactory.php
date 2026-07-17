<?php

namespace Database\Factories;

use App\Models\MoodLog;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;

class MoodLogFactory extends Factory
{
    protected $model = MoodLog::class;

    public function definition(): array
    {
        return [
            'user_id' => User::factory(),
            'date' => fake()->date('Y-m-d'),
            'mood' => fake()->randomElement([
                'happy', 'sad', 'anxious', 'irritable', 'calm',
                'energetic', 'tired', 'emotional', 'focused', 'confident'
            ]),
            'note' => fake()->optional()->sentence(),
            'timestamp' => now()->timestamp,
        ];
    }
}
