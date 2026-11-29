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
        Schema::create('adoption_applications', function (Blueprint $table) {
            $table->id();
            $table->foreignId('animal_id')->constrained()->cascadeOnDelete();
            $table->foreignId('adopter_id')->constrained('users')->cascadeOnDelete();
            $table->text('reason_for_adoption');
            $table->text('living_environment');
            $table->string('experience_level', 100)->nullable();
            $table->string('supporting_document_url')->nullable();
            $table->enum('admin_verification_status', ['pending', 'verified', 'rejected'])->default('pending');
            $table->text('admin_notes')->nullable();
            $table->foreignId('verified_by_admin_id')->nullable()->constrained('users')->nullOnDelete();
            $table->enum('owner_decision_status', ['pending', 'approved', 'rejected'])->default('pending');
            $table->text('owner_notes')->nullable();
            $table->timestamp('decided_at')->nullable();
            $table->enum('handover_status', ['pending', 'scheduled', 'completed', 'cancelled'])->default('pending');
            $table->timestamp('vaccination_proof_submitted_at')->nullable();
            $table->timestamp('vaccination_proof_confirmed_at')->nullable();
            $table->text('handover_notes')->nullable();
            $table->timestamps();
        });
    }

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::dropIfExists('adoption_applications');
    }
};
