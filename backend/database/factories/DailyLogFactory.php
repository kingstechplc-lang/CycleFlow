<?php

namespace Database\Factories;

use App\Models\DailyLog;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;

class DailyLogFactory extends Factory
{
    protected $model = DailyLog::class;

    public function definition(): array
    {
        return [
            'user_id' => User::factory(),
            'date' => fake()->date('Y-m-d'),
            'weight' => fake()->optional()->randomFloat(1, 45, 120),
            'temperature' => fake()->optional()->randomFloat(1, 36.0, 37.5),
            'sleep_hours' => fake()->optional()->randomFloat(1, 4, 12),
            'notes' => fake()->optional()->sentence(),
            'is_pregnancy_mode' => false,
            'is_pregnancy_test_positive' => false,
            'pregnancy_weeks' => null,
            'intercourse_logged' => fake()->boolean(20),
            'timestamp' => now()->timestamp,
        ];
    }
}
