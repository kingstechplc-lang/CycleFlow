<?php

namespace App\Repositories;

use App\Models\UserProfile;

class UserProfileRepository
{
    public function getByUser(int $userId): ?UserProfile
    {
        return UserProfile::where('user_id', $userId)->first();
    }

    public function createOrUpdate(int $userId, array $data): UserProfile
    {
        return UserProfile::updateOrCreate(
            ['user_id' => $userId],
            $data
        );
    }

    public function delete(int $userId): void
    {
        UserProfile::where('user_id', $userId)->delete();
    }
}
