<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Run the migrations.
     */
    public function up(): void
    {
        Schema::create('animals', function (Blueprint $table) {
            $table->id();
            $table->foreignId('owner_id')->constrained('users')->cascadeOnDelete();
            $table->string('name', 100);
            $table->string('species', 50);
            $table->string('breed', 100)->nullable();
            $table->integer('age_months');
            $table->enum('gender', ['male', 'female']);
            $table->enum('size_category', ['small', 'medium', 'large']);
            $table->enum('activity_level', ['low', 'medium', 'high']);
            $table->string('health_status');
            $table->boolean('vaccination_status')->default(false);
            $table->boolean('sterilization_status')->default(false);
            $table->string('temperament')->nullable();
            $table->text('description')->nullable();
            $table->string('location_city', 100);
            $table->enum('moderation_status', ['pending', 'approved', 'rejected'])->default('pending');
            $table->text('moderation_notes')->nullable();
            $table->enum('adoption_status', ['available', 'reserved', 'adopted'])->default('available');
            $table->timestamps();
        });
    }

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::dropIfExists('animals');
    }
};
