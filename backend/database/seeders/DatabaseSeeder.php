<?php

namespace Database\Seeders;

use App\Models\User;
use App\Repositories\UserProfileRepository;
use App\Repositories\GamificationRepository;
use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        $user = User::factory()->create([
            'email' => 'demo@cycleflow.app',
            'password' => bcrypt('password'),
        ]);

        app(UserProfileRepository::class)->createOrUpdate($user->id, [
            'user_id' => $user->id,
            'cycle_length' => 28,
            'period_length' => 5,
            'luteal_phase_length' => 14,
            'last_period_date' => now()->subDays(10)->format('Y-m-d'),
            'name' => 'Demo User',
            'onboarding_complete' => true,
        ]);

        app(GamificationRepository::class)->createOrUpdate($user->id, [
            'user_id' => $user->id,
            'total_points' => 150,
            'level' => 2,
            'current_streak' => 5,
            'longest_streak' => 5,
            'last_log_date' => now()->format('Y-m-d'),
        ]);
    }
}
