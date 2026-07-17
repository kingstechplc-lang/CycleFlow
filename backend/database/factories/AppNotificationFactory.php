<?php

namespace Database\Factories;

use App\Models\AppNotification;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;

class AppNotificationFactory extends Factory
{
    protected $model = AppNotification::class;

    public function definition(): array
    {
        return [
            'user_id' => User::factory(),
            'title' => fake()->sentence(3),
            'message' => fake()->paragraph(),
            'type' => fake()->randomElement(['streak', 'badge', 'prediction', 'reminder', 'tip']),
            'timestamp' => now()->timestamp,
            'is_read' => fake()->boolean(30),
            'related_id' => '',
        ];
    }
}
