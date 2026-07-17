<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Repositories\PeriodLogRepository;
use App\Repositories\SymptomLogRepository;
use App\Repositories\UserProfileRepository;
use App\Services\CyclePredictorService;
use Illuminate\Http\JsonResponse;

class PredictionController extends Controller
{
    public function __construct(
        private CyclePredictorService $predictor,
        private UserProfileRepository $profileRepo,
        private PeriodLogRepository $periodLogRepo,
        private SymptomLogRepository $symptomLogRepo
    ) {}

    public function index(): JsonResponse
    {
        $userId = request()->user()->id;
        $profile = $this->profileRepo->getByUser($userId);

        if (!$profile) {
            return response()->json(['message' => 'Profile not found'], 404);
        }

        $lastPeriodDate = $profile->last_period_date?->format('Y-m-d');
        if (!$lastPeriodDate) {
            return response()->json(['message' => 'No period data yet'], 200);
        }

        $periodLogs = $this->periodLogRepo->getCycleStartDates($userId);
        $historicalPeriods = $periodLogs->toArray();

        $symptomLogs = $this->symptomLogRepo->getAllForUser($userId);
        $symptomsByDate = [];
        foreach ($symptomLogs as $log) {
            $dateKey = $log->date instanceof \Carbon\Carbon ? $log->date->format('Y-m-d') : $log->date;
            $symptomsByDate[$dateKey][] = $log->type;
        }

        $prediction = $this->predictor->predict(
            $lastPeriodDate,
            $profile->cycle_length,
            $profile->period_length,
            $profile->luteal_phase_length,
            $historicalPeriods,
            $symptomsByDate
        );

        $fertility = null;
        if ($prediction) {
            $fertility = $this->predictor->predictFertility(
                $userId,
                $lastPeriodDate,
                $profile->cycle_length
            );
        }

        $pregnancy = null;
        if ($profile->pregnancy_due_date && $profile->app_mode === 'pregnancy') {
            $pregnancy = $this->predictor->calculatePregnancyProgress(
                $profile->pregnancy_due_date->format('Y-m-d'),
                $profile->pregnancy_start_date?->format('Y-m-d')
            );
        }

        $insights = $this->predictor->generateHealthInsights(
            $historicalPeriods,
            $symptomLogs->toArray(),
            [] // mood data could be passed
        );

        return response()->json([
            'prediction' => $prediction,
            'fertility' => $fertility,
            'pregnancy' => $pregnancy,
            'insights' => $insights,
        ]);
    }
}
