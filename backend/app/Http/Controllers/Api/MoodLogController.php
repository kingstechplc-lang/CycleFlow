<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\StoreMoodLogRequest;
use App\Http\Resources\MoodLogResource;
use App\Repositories\MoodLogRepository;
use App\Services\GamificationService;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;

class MoodLogController extends Controller
{
    public function __construct(
        private MoodLogRepository $repository,
        private GamificationService $gamificationService
    ) {}

    public function index(): AnonymousResourceCollection
    {
        return MoodLogResource::collection(
            $this->repository->getAllForUser(request()->user()->id)
        );
    }

    public function byDate(string $date): ?MoodLogResource
    {
        $log = $this->repository->getByDate(request()->user()->id, $date);
        return $log ? new MoodLogResource($log) : null;
    }

    public function store(StoreMoodLogRequest $request): JsonResponse
    {
        $userId = request()->user()->id;
        $data = $request->validated();
        $data['user_id'] = $userId;

        $log = $this->repository->upsert($data, ['user_id' => $userId, 'date' => $data['date']]);

        $this->gamificationService->awardPoints($userId, 'mood_log');
        $this->gamificationService->updateStreak($userId, $data['date']);

        return response()->json(new MoodLogResource($log), 201);
    }

    public function destroy(int $id): JsonResponse
    {
        $this->repository->delete($id, request()->user()->id);
        return response()->json(['message' => 'Deleted']);
    }

    public function between(string $start, string $end): AnonymousResourceCollection
    {
        return MoodLogResource::collection(
            $this->repository->getBetweenDates(request()->user()->id, $start, $end)
        );
    }
}
