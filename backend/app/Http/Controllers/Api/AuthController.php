<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\Auth\LoginRequest;
use App\Http\Requests\Auth\RegisterRequest;
use App\Models\User;
use App\Repositories\UserProfileRepository;
use App\Repositories\GamificationRepository;
use Illuminate\Http\JsonResponse;
use Illuminate\Support\Facades\Hash;

class AuthController extends Controller
{
    public function __construct(
        private UserProfileRepository $profileRepo,
        private GamificationRepository $gamificationRepo
    ) {}

    public function register(RegisterRequest $request): JsonResponse
    {
        $user = User::create([
            'email' => $request->email,
            'password' => Hash::make($request->password),
        ]);

        $this->profileRepo->createOrUpdate($user->id, ['user_id' => $user->id]);
        $this->gamificationRepo->createOrUpdate($user->id, ['user_id' => $user->id]);

        $token = $user->createToken('cycleflow-token')->plainTextToken;

        return response()->json([
            'user' => ['id' => $user->id, 'email' => $user->email],
            'token' => $token,
        ], 201);
    }

    public function login(LoginRequest $request): JsonResponse
    {
        $user = User::where('email', $request->email)->first();

        if (!$user || !Hash::check($request->password, $user->password)) {
            return response()->json(['message' => 'Invalid credentials'], 401);
        }

        $token = $user->createToken('cycleflow-token')->plainTextToken;

        return response()->json([
            'user' => ['id' => $user->id, 'email' => $user->email],
            'token' => $token,
        ]);
    }

    public function logout(): JsonResponse
    {
        request()->user()->currentAccessToken()->delete();
        return response()->json(['message' => 'Logged out']);
    }

    public function user(): JsonResponse
    {
        $user = request()->user();
        return response()->json([
            'id' => $user->id,
            'email' => $user->email,
            'created_at' => $user->created_at,
        ]);
    }
}
