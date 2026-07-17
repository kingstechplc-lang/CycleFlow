<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\StoreSymptomLogRequest;
use App\Http\Resources\SymptomLogResource;
use App\Repositories\SymptomLogRepository;
use App\Services\GamificationService;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;

class SymptomLogController extends Controller
{
    public function __construct(
        private SymptomLogRepository $repository,
        private GamificationService $gamificationService
    ) {}

    public function index(): AnonymousResourceCollection
    {
        return SymptomLogResource::collection(
            $this->repository->getAllForUser(request()->user()->id)
        );
    }

    public function byDate(string $date): AnonymousResourceCollection
    {
        return SymptomLogResource::collection(
            $this->repository->getByDate(request()->user()->id, $date)
        );
    }

    public function store(StoreSymptomLogRequest $request): JsonResponse
    {
        $userId = request()->user()->id;
        $data = $request->validated();
        $data['user_id'] = $userId;

        $log = $this->repository->create($data);

        $this->gamificationService->awardPoints($userId, 'symptom_log');
        $this->gamificationService->updateStreak($userId, $data['date']);

        return response()->json(new SymptomLogResource($log), 201);
    }

    public function destroy(int $id): JsonResponse
    {
        $this->repository->delete($id, request()->user()->id);
        return response()->json(['message' => 'Deleted']);
    }

    public function between(string $start, string $end): AnonymousResourceCollection
    {
        return SymptomLogResource::collection(
            $this->repository->getBetweenDates(request()->user()->id, $start, $end)
        );
    }
}
