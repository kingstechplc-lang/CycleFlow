<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('daily_logs', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->date('date');
            $table->decimal('weight', 5, 1)->nullable();
            $table->decimal('temperature', 4, 1)->nullable();
            $table->decimal('sleep_hours', 3, 1)->nullable();
            $table->text('notes')->default('');
            $table->boolean('is_pregnancy_mode')->default(false);
            $table->boolean('is_pregnancy_test_positive')->default(false);
            $table->integer('pregnancy_weeks')->nullable();
            $table->boolean('intercourse_logged')->default(false);
            $table->bigInteger('timestamp')->nullable();
            $table->timestamps();

            $table->unique(['user_id', 'date']);
            $table->index(['user_id', 'date']);
            $table->index('date');
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('daily_logs');
    }
};
