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
        Schema::create('adoption_vaccination_proofs', function (Blueprint $table) {
            $table->id();
            $table->foreignId('adoption_application_id')->constrained()->cascadeOnDelete();
            $table->foreignId('uploaded_by_owner_id')->constrained('users')->cascadeOnDelete();
            $table->string('proof_photo_url');
            $table->date('vaccination_date')->nullable();
            $table->text('vaccine_notes')->nullable();
            $table->enum('adopter_confirmation_status', ['pending', 'confirmed', 'rejected'])->default('pending');
            $table->text('adopter_feedback')->nullable();
            $table->timestamp('confirmed_at')->nullable();
            $table->timestamps();
        });
    }

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::dropIfExists('adoption_vaccination_proofs');
    }
};
