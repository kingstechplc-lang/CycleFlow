<?php

namespace App\Services;

use App\Models\GamificationState;
use App\Repositories\GamificationRepository;
use App\Repositories\AppNotificationRepository;

class GamificationService
{
    private array $allBadges = [
        ['id' => 'first_log', 'name' => 'First Steps', 'description' => 'Log your first period or symptom', 'icon' => '🌱'],
        ['id' => 'streak_7', 'name' => 'On Fire', 'description' => 'Maintain a 7-day logging streak', 'icon' => '🔥'],
        ['id' => 'streak_30', 'name' => 'Unstoppable', 'description' => 'Maintain a 30-day logging streak', 'icon' => '⚡'],
        ['id' => 'streak_90', 'name' => 'Legend', 'description' => 'Maintain a 90-day logging streak', 'icon' => '💎'],
        ['id' => 'streak_365', 'name' => 'Cycle Warrior', 'description' => 'One full year of tracking!', 'icon' => '🌟'],
        ['id' => 'symptom_10', 'name' => 'Symptom Tracker', 'description' => 'Log 10+ different symptoms', 'icon' => '🩺'],
        ['id' => 'mood_30', 'name' => 'Mood Explorer', 'description' => 'Log your mood 30 times', 'icon' => '🎭'],
        ['id' => 'tools_5', 'name' => 'Tool User', 'description' => 'Use 5 different health tools', 'icon' => '🛠️'],
        ['id' => 'tools_20', 'name' => 'Tool Master', 'description' => 'Use 20 different health tools', 'icon' => '🏆'],
        ['id' => 'tools_all', 'name' => 'Completionist', 'description' => 'Try all 42 health tools', 'icon' => '👑'],
        ['id' => 'cycles_3', 'name' => 'Cycle Expert', 'description' => 'Track 3 complete cycles', 'icon' => '📊'],
        ['id' => 'cycles_6', 'name' => 'Cycle Veteran', 'description' => 'Track 6 complete cycles', 'icon' => '🎯'],
        ['id' => 'pregnancy', 'name' => 'Bun in the Oven', 'description' => 'Enter pregnancy tracking mode', 'icon' => '🤰'],
        ['id' => 'fertility', 'name' => 'Fertility Focus', 'description' => 'Track your fertile window', 'icon' => '🌸'],
        ['id' => 'logs_100', 'name' => 'Century Club', 'description' => 'Log 100 total entries', 'icon' => '💯'],
        ['id' => 'logs_365', 'name' => 'Year of Data', 'description' => 'Log 365 total entries', 'icon' => '📅'],
        ['id' => 'points_1000', 'name' => 'Point Collector', 'description' => 'Earn 1,000 total points', 'icon' => '⭐'],
        ['id' => 'points_5000', 'name' => 'High Scorer', 'description' => 'Earn 5,000 total points', 'icon' => '🌟'],
        ['id' => 'level_5', 'name' => 'Rising Star', 'description' => 'Reach Level 5', 'icon' => '⭐'],
        ['id' => 'level_10', 'name' => 'Health Guru', 'description' => 'Reach Level 10', 'icon' => '🧠'],
        ['id' => 'level_25', 'name' => 'Master Tracker', 'description' => 'Reach Level 25', 'icon' => '👑'],
        ['id' => 'perfect_week', 'name' => 'Perfect Week', 'description' => 'Log something 7 days in a row', 'icon' => '📆'],
        ['id' => 'early_bird', 'name' => 'Early Bird', 'description' => 'Log before 8 AM', 'icon' => '☀️'],
        ['id' => 'night_owl', 'name' => 'Night Owl', 'description' => 'Log after 10 PM', 'icon' => '🌙'],
        ['id' => 'weight_log', 'name' => 'Weight Watcher', 'description' => 'Log your weight', 'icon' => '⚖️'],
        ['id' => 'temp_log', 'name' => 'Temperature Tracker', 'description' => 'Log your BBT', 'icon' => '🌡️'],
    ];

    private array $levels = [
        ['level' => 1, 'title' => 'Beginner', 'points_required' => 0],
        ['level' => 2, 'title' => 'Learner', 'points_required' => 50],
        ['level' => 3, 'title' => 'Observer', 'points_required' => 150],
        ['level' => 4, 'title' => 'Tracker', 'points_required' => 300],
        ['level' => 5, 'title' => 'Rising Star', 'points_required' => 500],
        ['level' => 6, 'title' => 'Dedicated', 'points_required' => 800],
        ['level' => 7, 'title' => 'Committed', 'points_required' => 1200],
        ['level' => 8, 'title' => 'Health Seeker', 'points_required' => 1700],
        ['level' => 9, 'title' => 'Wellness Pro', 'points_required' => 2300],
        ['level' => 10, 'title' => 'Health Guru', 'points_required' => 3000],
        ['level' => 11, 'title' => 'Cycle Scholar', 'points_required' => 4000],
        ['level' => 12, 'title' => 'Body Expert', 'points_required' => 5200],
        ['level' => 13, 'title' => 'Wellness Master', 'points_required' => 6600],
        ['level' => 14, 'title' => 'Mindful Tracker', 'points_required' => 8200],
        ['level' => 15, 'title' => 'Hormone Hero', 'points_required' => 10000],
        ['level' => 16, 'title' => 'Cycle Sage', 'points_required' => 12500],
        ['level' => 17, 'title' => 'Health Champion', 'points_required' => 15500],
        ['level' => 18, 'title' => 'Vitality Icon', 'points_required' => 19000],
        ['level' => 19, 'title' => 'Wellness Legend', 'points_required' => 23000],
        ['level' => 20, 'title' => 'Grand Master', 'points_required' => 28000],
    ];

    private array $pointValues = [
        'period_log' => 10,
        'symptom_log' => 5,
        'mood_log' => 5,
        'daily_log' => 8,
        'tool_use' => 15,
        'streak_bonus' => 20,
        'daily_first_log' => 3,
        'perfect_week_bonus' => 50,
    ];

    public function __construct(
        private GamificationRepository $gamificationRepo,
        private AppNotificationRepository $notificationRepo
    ) {}

    public function getAllBadges(): array
    {
        return $this->allBadges;
    }

    public function getAllLevels(): array
    {
        return $this->levels;
    }

    public function getPointsFor(string $action): int
    {
        return $this->pointValues[$action] ?? 5;
    }

    public function getLevelForPoints(int $points): array
    {
        $matched = $this->levels[0];
        foreach ($this->levels as $level) {
            if ($points >= $level['points_required']) {
                $matched = $level;
            }
        }
        return $matched;
    }

    public function awardPoints(int $userId, string $action, int $additionalPoints = 0): GamificationState
    {
        $state = $this->gamificationRepo->getByUser($userId);
        if (!$state) {
            $state = $this->gamificationRepo->createOrUpdate($userId, ['user_id' => $userId]);
        }

        $basePoints = $this->getPointsFor($action);
        $totalPoints = $state->total_points + $basePoints + $additionalPoints;
        $newLevel = $this->getLevelForPoints($totalPoints);

        $state->total_points = $totalPoints;
        $state->level = $newLevel['level'];
        $state->total_logs_count++;
        $state->save();

        return $state;
    }

    public function updateStreak(int $userId, string $todayDate): GamificationState
    {
        $state = $this->gamificationRepo->getByUser($userId);
        if (!$state) {
            $state = $this->gamificationRepo->createOrUpdate($userId, ['user_id' => $userId]);
        }

        $daysSinceLastLog = $state->last_log_date
            ? $this->daysBetween($state->last_log_date, $todayDate)
            : 0;

        if ($state->last_log_date === null) {
            $state->current_streak = 1;
            $state->longest_streak = 1;
        } elseif ($state->last_log_date === $todayDate) {
            // same day, no change needed
        } elseif ($daysSinceLastLog === 1) {
            $state->current_streak++;
            $state->longest_streak = max($state->current_streak, $state->longest_streak);
        } else {
            $state->current_streak = 1;
        }

        $state->last_log_date = $todayDate;
        $state->save();

        return $state;
    }

    public function checkNewBadges(int $userId, int $hourOfDay): array
    {
        $state = $this->gamificationRepo->getByUser($userId);
        if (!$state) return [];

        $earnedBadges = $state->earned_badges ? explode(',', $state->earned_badges) : [];
        $newBadges = [];

        $checks = [
            'streak_7' => $state->current_streak >= 7,
            'streak_30' => $state->current_streak >= 30,
            'streak_90' => $state->current_streak >= 90,
            'streak_365' => $state->current_streak >= 365,
            'tools_5' => $state->tools_used_count >= 5,
            'tools_20' => $state->tools_used_count >= 20,
            'tools_all' => $state->tools_used_count >= 42,
            'cycles_3' => $state->cycles_tracked >= 3,
            'cycles_6' => $state->cycles_tracked >= 6,
            'logs_100' => $state->total_logs_count >= 100,
            'logs_365' => $state->total_logs_count >= 365,
            'points_1000' => $state->total_points >= 1000,
            'points_5000' => $state->total_points >= 5000,
            'level_5' => $state->level >= 5,
            'level_10' => $state->level >= 10,
            'level_25' => $state->level >= 25,
            'early_bird' => $hourOfDay < 8,
            'night_owl' => $hourOfDay >= 22,
        ];

        foreach ($checks as $badgeId => $condition) {
            if ($condition && !in_array($badgeId, $earnedBadges)) {
                $badge = collect($this->allBadges)->firstWhere('id', $badgeId);
                if ($badge) {
                    $newBadges[] = $badge;
                    $earnedBadges[] = $badgeId;
                }
            }
        }

        if (!empty($newBadges)) {
            $this->gamificationRepo->updateBadges($userId, implode(',', $earnedBadges));

            foreach ($newBadges as $badge) {
                $this->notificationRepo->create([
                    'user_id' => $userId,
                    'title' => 'Badge Unlocked!',
                    'message' => "You earned the {$badge['name']} badge! {$badge['description']}",
                    'type' => 'badge',
                    'timestamp' => now()->timestamp,
                    'related_id' => $badge['id'],
                ]);
            }
        }

        return $newBadges;
    }

    private function daysBetween(string $start, string $end): int
    {
        return (int) ((strtotime($end) - strtotime($start)) / 86400);
    }
}
