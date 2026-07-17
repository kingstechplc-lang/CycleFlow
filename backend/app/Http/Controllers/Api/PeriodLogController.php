<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\StorePeriodLogRequest;
use App\Http\Resources\PeriodLogResource;
use App\Repositories\PeriodLogRepository;
use App\Services\GamificationService;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;

class PeriodLogController extends Controller
{
    public function __construct(
        private PeriodLogRepository $repository,
        private GamificationService $gamificationService
    ) {}

    public function index(): AnonymousResourceCollection
    {
        return PeriodLogResource::collection(
            $this->repository->getAllForUser(request()->user()->id)
        );
    }

    public function show(string $date): ?PeriodLogResource
    {
        $log = $this->repository->getByDate(request()->user()->id, $date);
        return $log ? new PeriodLogResource($log) : null;
    }

    public function store(StorePeriodLogRequest $request): JsonResponse
    {
        $userId = request()->user()->id;
        $data = $request->validated();
        $data['user_id'] = $userId;

        $log = $this->repository->upsert($data, ['user_id' => $userId, 'date' => $data['date']]);

        $this->gamificationService->awardPoints($userId, 'period_log');
        $this->gamificationService->updateStreak($userId, $data['date']);

        return response()->json(new PeriodLogResource($log), 201);
    }

    public function destroy(string $date): JsonResponse
    {
        $this->repository->deleteByDate(request()->user()->id, $date);
        return response()->json(['message' => 'Deleted']);
    }

    public function between(string $start, string $end): AnonymousResourceCollection
    {
        return PeriodLogResource::collection(
            $this->repository->getBetweenDates(request()->user()->id, $start, $end)
        );
    }
}
