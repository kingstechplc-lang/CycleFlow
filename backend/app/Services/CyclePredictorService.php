<?php

namespace App\Services;

use App\Enums\CyclePhase;
use App\Enums\SymptomType;

class CyclePredictorService
{
    public function predict(
        string $lastPeriodDate,
        int $cycleLength,
        int $periodLength,
        int $lutealPhaseLength,
        array $historicalPeriods = [],
        array $symptoms = []
    ): ?array {
        if (empty($lastPeriodDate)) return null;

        $adjustedCycle = $this->calculateAdjustedCycleLength($cycleLength, $historicalPeriods);
        $adjustedLuteal = $this->calculateAdjustedLutealPhase($lutealPhaseLength, $symptoms);
        $follicularPhase = $adjustedCycle - $adjustedLuteal;

        $nextPeriod = date('Y-m-d', strtotime($lastPeriodDate . " +{$adjustedCycle} days"));
        $ovulation = date('Y-m-d', strtotime($lastPeriodDate . " +{$follicularPhase} days"));
        $fertileStart = date('Y-m-d', strtotime($ovulation . " -5 days"));
        $fertileEnd = date('Y-m-d', strtotime($ovulation . " +1 day"));

        $cycleDay = $this->daysBetween($lastPeriodDate, date('Y-m-d')) + 1;
        $daysUntil = $this->daysBetween(date('Y-m-d'), $nextPeriod);

        $phase = $this->determinePhase($cycleDay, $periodLength, $follicularPhase, $adjustedCycle, $adjustedLuteal);
        $confidence = $this->calculateConfidence(count($historicalPeriods), $adjustedCycle, $cycleLength);

        return [
            'next_period_date' => $nextPeriod,
            'ovulation_date' => $ovulation,
            'fertile_window_start' => $fertileStart,
            'fertile_window_end' => $fertileEnd,
            'current_phase' => $phase->value,
            'cycle_day' => max($cycleDay, 1),
            'days_until_next_period' => max($daysUntil, 0),
            'confidence' => $confidence,
        ];
    }

    public function calculateAdjustedCycleLength(int $baseCycle, array $historicalPeriods): int
    {
        if (count($historicalPeriods) < 2) return $baseCycle;

        sort($historicalPeriods);
        $gaps = [];
        for ($i = 1; $i < count($historicalPeriods); $i++) {
            $gap = $this->daysBetween($historicalPeriods[$i - 1], $historicalPeriods[$i]);
            if ($gap >= 20 && $gap <= 45) $gaps[] = $gap;
        }

        if (empty($gaps)) return $baseCycle;
        $avgGap = (int) round(array_sum($gaps) / count($gaps));
        return ($avgGap >= 20 && $avgGap <= 45) ? $avgGap : $baseCycle;
    }

    public function calculateAdjustedLutealPhase(int $baseLuteal, array $symptoms): int
    {
        if (empty($symptoms)) return $baseLuteal;
        $adjustedLuteal = $baseLuteal;
        $symptomCount = 0;

        foreach ($symptoms as $date => $symptomList) {
            foreach ($symptomList as $symptom) {
                $symptomStr = $symptom instanceof SymptomType ? $symptom->value : $symptom;
                if (in_array($symptomStr, ['cramp', 'bloating', 'breast_tenderness', 'acne', 'fatigue'])) {
                    $adjustedLuteal++;
                    $symptomCount++;
                }
            }
        }

        if ($symptomCount > 0) {
            $adjustedLuteal = (int) round($adjustedLuteal / max($symptomCount, 1));
        }

        return min(max($adjustedLuteal, 10), 18);
    }

    private function determinePhase(
        int $cycleDay, int $periodLength, int $follicularPhase,
        int $adjustedCycle, int $adjustedLuteal
    ): CyclePhase {
        return match (true) {
            $cycleDay <= $periodLength => CyclePhase::MENSTRUAL,
            $cycleDay <= $follicularPhase => CyclePhase::FOLLICULAR,
            $cycleDay <= ($follicularPhase + 2) => CyclePhase::OVULATORY,
            $cycleDay <= $adjustedCycle => CyclePhase::LUTEAL,
            default => CyclePhase::LUTEAL,
        };
    }

    private function calculateConfidence(int $historyCount, int $adjustedCycle, int $baseCycle): float
    {
        $baseConfidence = match (true) {
            $historyCount >= 12 => 0.9,
            $historyCount >= 6 => 0.75,
            $historyCount >= 3 => 0.6,
            $historyCount >= 1 => 0.4,
            default => 0.2,
        };

        $variation = abs($adjustedCycle - $baseCycle);
        $cyclePenalty = $variation / max($baseCycle, 1);
        return round(max($baseConfidence - ($cyclePenalty * 0.3), 0.1), 2);
    }

    public function predictFertility(int $userId, string $lastPeriodDate, int $cycleLength): ?array
    {
        if (empty($lastPeriodDate)) return null;
        $ovulationDate = date('Y-m-d', strtotime($lastPeriodDate . " +" . ($cycleLength - 14) . " days"));

        return [
            'ovulation_date' => $ovulationDate,
            'fertile_window_start' => date('Y-m-d', strtotime($ovulationDate . " -5 days")),
            'fertile_window_end' => date('Y-m-d', strtotime($ovulationDate . " +1 day")),
            'is_fertile_now' => $this->isDateInRange(
                date('Y-m-d'),
                date('Y-m-d', strtotime($ovulationDate . " -5 days")),
                date('Y-m-d', strtotime($ovulationDate . " +1 day"))
            ),
            'days_until_ovulation' => max($this->daysBetween(date('Y-m-d'), $ovulationDate), 0),
        ];
    }

    public function calculatePregnancyProgress(string $dueDate, ?string $startDate): ?array
    {
        if (empty($dueDate)) return null;

        $today = date('Y-m-d');
        $totalDays = 280;
        $dueTimestamp = strtotime($dueDate);
        $todayTimestamp = strtotime($today);
        $daysRemaining = (int) (($dueTimestamp - $todayTimestamp) / 86400);
        $daysElapsed = $totalDays - $daysRemaining;
        $currentWeek = (int) floor($daysElapsed / 7);
        $currentWeek = max(1, min(42, $currentWeek));
        $progress = round(($daysElapsed / $totalDays) * 100, 1);

        return [
            'current_week' => $currentWeek,
            'current_trimester' => $this->getTrimester($currentWeek),
            'days_elapsed' => max($daysElapsed, 0),
            'days_remaining' => $daysRemaining,
            'due_date' => $dueDate,
            'progress_percent' => min(max($progress, 0), 100),
            'start_date' => $startDate,
        ];
    }

    private function getTrimester(int $week): int
    {
        return match (true) {
            $week <= 13 => 1,
            $week <= 26 => 2,
            default => 3,
        };
    }

    public function detectIrregularities(array $cycleLengths): array
    {
        if (count($cycleLengths) < 3) return [];

        $irregularities = [];
        $avg = array_sum($cycleLengths) / count($cycleLengths);
        $variations = array_map(fn($l) => abs($l - $avg), $cycleLengths);
        $maxVar = max($variations);

        if ($maxVar > 7) {
            $irregularities[] = [
                'type' => 'irregular_cycle',
                'severity' => $maxVar > 14 ? 'high' : 'medium',
                'message' => 'Your cycle length varies significantly. Consider consulting a healthcare provider.',
            ];
        }

        foreach ($cycleLengths as $length) {
            if ($length < 21) {
                $irregularities[] = [
                    'type' => 'short_cycle',
                    'severity' => 'high',
                    'message' => 'Detected a very short cycle (< 21 days).',
                ];
            } elseif ($length > 35) {
                $irregularities[] = [
                    'type' => 'long_cycle',
                    'severity' => 'medium',
                    'message' => 'Detected a long cycle (> 35 days).',
                ];
            }
        }

        return $irregularities;
    }

    public function generateHealthInsights(array $periodLogs, array $symptomLogs, array $moodLogs): array
    {
        $insights = [];

        if (count($periodLogs) >= 3) {
            $cycleLengths = [];
            for ($i = 1; $i < count($periodLogs); $i++) {
                $cycleLengths[] = $this->daysBetween($periodLogs[$i - 1], $periodLogs[$i]);
            }
            $cycleLengths = array_filter($cycleLengths, fn($l) => $l >= 20 && $l <= 45);
            if (count($cycleLengths) >= 2) {
                $avg = array_sum($cycleLengths) / count($cycleLengths);
                $insights[] = [
                    'title' => 'Cycle Regularity',
                    'description' => "Your average cycle is " . round($avg, 1) . " days.",
                    'type' => 'cycle_regularity',
                    'priority' => 'medium',
                ];
            }
        }

        $symptomCounts = array_count_values(array_column($symptomLogs, 'type'));
        if (!empty($symptomCounts)) {
            arsort($symptomCounts);
            $topSymptom = array_key_first($symptomCounts);
            $insights[] = [
                'title' => 'Most Common Symptom',
                'description' => "Your most logged symptom is " . str_replace('_', ' ', $topSymptom) . ".",
                'type' => 'symptom_pattern',
                'priority' => 'low',
            ];
        }

        return $insights;
    }

    private function isDateInRange(string $date, string $start, string $end): bool
    {
        return $date >= $start && $date <= $end;
    }

    private function daysBetween(string $start, string $end): int
    {
        return (int) ((strtotime($end) - strtotime($start)) / 86400);
    }
}
