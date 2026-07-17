<?php

namespace Database\Factories;

use App\Models\PeriodLog;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;

class PeriodLogFactory extends Factory
{
    protected $model = PeriodLog::class;

    public function definition(): array
    {
        return [
            'user_id' => User::factory(),
            'date' => fake()->date('Y-m-d'),
            'flow_level' => fake()->randomElement(['light', 'medium', 'heavy', 'very_heavy']),
            'notes' => fake()->optional()->sentence(),
            'timestamp' => now()->timestamp,
        ];
    }
}
