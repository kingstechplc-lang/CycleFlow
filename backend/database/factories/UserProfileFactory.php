<?php

namespace Database\Factories;

use App\Models\UserProfile;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;

class UserProfileFactory extends Factory
{
    protected $model = UserProfile::class;

    public function definition(): array
    {
        return [
            'user_id' => User::factory(),
            'cycle_length' => fake()->numberBetween(26, 32),
            'period_length' => fake()->numberBetween(3, 7),
            'luteal_phase_length' => fake()->numberBetween(12, 16),
            'last_period_date' => fake()->date('Y-m-d', '-30 days'),
            'app_mode' => 'tracking',
            'notification_enabled' => true,
            'reminder_time' => '09:00',
            'dark_mode' => false,
            'name' => fake()->name(),
            'onboarding_complete' => true,
            'pin_enabled' => false,
            'sound_enabled' => true,
        ];
    }
}
