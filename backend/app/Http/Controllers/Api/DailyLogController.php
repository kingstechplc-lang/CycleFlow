<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\StoreDailyLogRequest;
use App\Http\Resources\DailyLogResource;
use App\Repositories\DailyLogRepository;
use App\Services\GamificationService;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;

class DailyLogController extends Controller
{
    public function __construct(
        private DailyLogRepository $repository,
        private GamificationService $gamificationService
    ) {}

    public function index(): AnonymousResourceCollection
    {
        return DailyLogResource::collection(
            $this->repository->getAllForUser(request()->user()->id)
        );
    }

    public function show(string $date): ?DailyLogResource
    {
        $log = $this->repository->getByDate(request()->user()->id, $date);
        return $log ? new DailyLogResource($log) : null;
    }

    public function store(StoreDailyLogRequest $request): JsonResponse
    {
        $userId = request()->user()->id;
        $data = $request->validated();
        $data['user_id'] = $userId;

        $log = $this->repository->upsert($data, ['user_id' => $userId, 'date' => $data['date']]);

        $this->gamificationService->awardPoints($userId, 'daily_log');
        $this->gamificationService->updateStreak($userId, $data['date']);

        return response()->json(new DailyLogResource($log), 201);
    }

    public function destroy(string $date): JsonResponse
    {
        $this->repository->deleteByDate(request()->user()->id, $date);
        return response()->json(['message' => 'Deleted']);
    }

    public function between(string $start, string $end): AnonymousResourceCollection
    {
        return DailyLogResource::collection(
            $this->repository->getBetweenDates(request()->user()->id, $start, $end)
        );
    }
}
