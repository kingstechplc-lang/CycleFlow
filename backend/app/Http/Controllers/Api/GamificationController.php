<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Resources\GamificationResource;
use App\Repositories\GamificationRepository;
use App\Services\GamificationService;
use Illuminate\Http\JsonResponse;

class GamificationController extends Controller
{
    public function __construct(
        private GamificationRepository $repository,
        private GamificationService $gamificationService
    ) {}

    public function show(): ?GamificationResource
    {
        $state = $this->repository->getByUser(request()->user()->id);
        return $state ? new GamificationResource($state) : null;
    }

    public function badges(): JsonResponse
    {
        return response()->json([
            'all_badges' => $this->gamificationService->getAllBadges(),
            'levels' => $this->gamificationService->getAllLevels(),
        ]);
    }

    public function checkBadges(): JsonResponse
    {
        $hour = (int) now()->format('G');
        $newBadges = $this->gamificationService->checkNewBadges(request()->user()->id, $hour);

        return response()->json([
            'badges' => $newBadges,
        ]);
    }
}
