<?php

namespace App\Providers;

use App\Repositories\PeriodLogRepository;
use App\Repositories\SymptomLogRepository;
use App\Repositories\MoodLogRepository;
use App\Repositories\DailyLogRepository;
use App\Repositories\UserProfileRepository;
use App\Repositories\GamificationRepository;
use App\Repositories\AppNotificationRepository;
use App\Services\CyclePredictorService;
use App\Services\GamificationService;
use App\Services\NotificationService;
use Illuminate\Support\ServiceProvider;

class AppServiceProvider extends ServiceProvider
{
    public function register(): void
    {
        $this->app->singleton(PeriodLogRepository::class);
        $this->app->singleton(SymptomLogRepository::class);
        $this->app->singleton(MoodLogRepository::class);
        $this->app->singleton(DailyLogRepository::class);
        $this->app->singleton(UserProfileRepository::class);
        $this->app->singleton(GamificationRepository::class);
        $this->app->singleton(AppNotificationRepository::class);
        $this->app->singleton(CyclePredictorService::class);

        $this->app->singleton(GamificationService::class);
        $this->app->singleton(NotificationService::class);
    }

    public function boot(): void
    {
        //
    }
}
