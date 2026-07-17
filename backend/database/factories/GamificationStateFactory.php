<?php

namespace Database\Factories;

use App\Models\GamificationState;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;

class GamificationStateFactory extends Factory
{
    protected $model = GamificationState::class;

    public function definition(): array
    {
        return [
            'user_id' => User::factory(),
            'total_points' => fake()->numberBetween(0, 500),
            'current_streak' => fake()->numberBetween(0, 30),
            'longest_streak' => fake()->numberBetween(0, 30),
            'last_log_date' => fake()->date('Y-m-d'),
            'level' => fake()->numberBetween(1, 10),
            'earned_badges' => '',
            'tools_used_count' => fake()->numberBetween(0, 20),
            'total_logs_count' => fake()->numberBetween(0, 100),
            'cycles_tracked' => fake()->numberBetween(0, 5),
        ];
    }
}
