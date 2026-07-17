<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('user_profiles', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->unique()->constrained()->cascadeOnDelete();
            $table->integer('cycle_length')->default(28);
            $table->integer('period_length')->default(5);
            $table->integer('luteal_phase_length')->default(14);
            $table->date('last_period_date')->nullable();
            $table->string('app_mode')->default('tracking');
            $table->date('pregnancy_due_date')->nullable();
            $table->date('pregnancy_start_date')->nullable();
            $table->boolean('notification_enabled')->default(true);
            $table->string('reminder_time')->default('09:00');
            $table->boolean('dark_mode')->default(false);
            $table->string('name')->default('');
            $table->date('date_of_birth')->nullable();
            $table->boolean('onboarding_complete')->default(false);
            $table->string('last_tool_used')->default('');
            $table->boolean('pin_enabled')->default(false);
            $table->string('pin_hash')->default('');
            $table->boolean('sound_enabled')->default(true);
            $table->integer('pin_attempts')->default(0);
            $table->bigInteger('pin_locked_until')->default(0);
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('user_profiles');
    }
};
