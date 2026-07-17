# CycleFlow

Offline-first menstrual cycle tracking app with on-device generative AI assistant, built with Android (Jetpack Compose) + Laravel backend.

## Features

- **Cycle tracking** — Log periods, symptoms, moods, and daily vitals with a calendar view
- **On-device AI assistant** — Character-level Markov chain (order 4–5, 16-category corpus, 24 intents) generates unique responses using temperature-controlled sampling (0.6), no network or model download
- **Cycle predictions** — Neural-style predictor for period dates, fertile window, ovulation, and pregnancy progress
- **Offline-first sync** — All writes go to Room first, queued as `PendingSync` entities, replayed automatically when connectivity returns
- **Gamification** — Points, levels, badges, and streaks for tracking consistency
- **PIN security** — Lock the app with a PIN configured in settings
- **Ad monetization** — Banner, native, interstitial, rewarded, and app-open ads (test AdMob IDs)

## Tech Stack

### Android
- **Language**: Kotlin (Jetpack Compose, Material3)
- **Architecture**: MVVM with `AndroidViewModel` + `StateFlow`
- **Database**: Room (8 entities, version 3)
- **Network**: Retrofit 2.9 + OkHttp 4.12 + Gson
- **Auth**: Sanctum tokens persisted in DataStore
- **Sync**: Offline queue via `PendingSync` Room entity, auto-replay with `ConnectivityManager.NetworkCallback` + `callbackFlow`
- **AI**: Character-level Markov chain (custom, no dependencies)
- **Ads**: Google AdMob (play-services-ads 22.6)
- **Charts**: Vico (compose-m3)

### Backend
- **Framework**: Laravel 12
- **Database**: PostgreSQL
- **Auth**: Laravel Sanctum (token-based)
- **API**: 25+ RESTful endpoints with JSON resources

## Project Structure

```
app/src/main/java/com/cycleflow/
├── ad/                    # AdManager (AdMob integration)
├── ai/                    # CycleAssistant, MarkovChain, CycleCorpus, CyclePredictor
├── data/
│   ├── db/                # CycleDatabase, DAOs, PendingSync entity
│   ├── model/             # Data classes and enums (Models.kt, ChatMessage.kt)
│   └── repository/        # CycleRepository (local), SyncRepository (API+Room hybrid)
├── network/
│   └── dto/               # Retrofit DTOs (10 files for all endpoints)
├── notification/          # NotificationHelper, ReminderWorker (WorkManager)
├── ui/
│   ├── components/        # Shared composables (AdComponents, AppModals, etc.)
│   ├── navigation/        # Screen routes and bottom nav
│   ├── screens/           # 13 screen composables
│   └── theme/             # Color palette, typography, Material3 theme
├── util/                  # DateUtils, NetworkMonitor
└── viewmodel/             # CycleViewModel (central ViewModel, ~1000 lines)

backend/
├── app/
│   ├── Enums/             # Shared enums matching Android models
│   ├── Http/Controllers/  # API controllers (10 files)
│   ├── Http/Requests/     # Form request validation
│   ├── Http/Resources/    # JSON resource transformers
│   ├── Models/            # Eloquent models (8 files)
│   ├── Repositories/      # Data access layer (7 files)
│   └── Services/          # Business logic (predictor, gamification, notifications)
└── routes/api.php         # API route definitions
```

## Getting Started

### Backend

```bash
cd backend
cp .env.example .env        # configure database credentials
composer install
php artisan key:generate
php artisan migrate
php artisan serve            # starts at http://localhost:8000
```

### Android

Open `CycleFlow/` in Android Studio. The app connects to `http://10.0.2.2:8000/api/` (emulator → host). Build and run on an emulator or device.

The backend must be running for full auth and CRUD functionality. Without it, the app works in offline-first mode — all data persists locally in Room.

## License

MIT
