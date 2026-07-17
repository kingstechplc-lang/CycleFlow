<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('app_notifications', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->string('title');
            $table->text('message');
            $table->string('type');
            $table->bigInteger('timestamp')->nullable();
            $table->boolean('is_read')->default(false);
            $table->string('related_id')->default('');
            $table->timestamps();

            $table->index(['user_id', 'is_read']);
            $table->index('timestamp');
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('app_notifications');
    }
};
