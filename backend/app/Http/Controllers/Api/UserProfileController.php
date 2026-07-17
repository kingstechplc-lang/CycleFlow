<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\UpdateUserProfileRequest;
use App\Http\Resources\UserProfileResource;
use App\Repositories\UserProfileRepository;
use Illuminate\Http\JsonResponse;

class UserProfileController extends Controller
{
    public function __construct(
        private UserProfileRepository $repository
    ) {}

    public function show(): ?UserProfileResource
    {
        $profile = $this->repository->getByUser(request()->user()->id);
        return $profile ? new UserProfileResource($profile) : null;
    }

    public function update(UpdateUserProfileRequest $request): UserProfileResource
    {
        $profile = $this->repository->createOrUpdate(
            request()->user()->id,
            $request->validated()
        );

        return new UserProfileResource($profile);
    }

    public function destroy(): JsonResponse
    {
        $this->repository->delete(request()->user()->id);
        return response()->json(['message' => 'Profile deleted']);
    }
}
