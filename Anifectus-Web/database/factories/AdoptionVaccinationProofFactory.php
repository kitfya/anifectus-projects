<?php

namespace Database\Factories;

use App\Models\AdoptionApplication;
use App\Models\AdoptionVaccinationProof;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;

/**
 * @extends Factory<AdoptionVaccinationProof>
 */
class AdoptionVaccinationProofFactory extends Factory
{
    /**
     * Define the model's default state.
     *
     * @return array<string, mixed>
     */
    public function definition(): array
    {
        return [
            'adoption_application_id' => AdoptionApplication::factory(),
            'uploaded_by_owner_id' => User::factory(),
            'proof_photo_url' => fake()->imageUrl(640, 480, 'animals'),
            'vaccination_date' => fake()->date(),
            'vaccine_notes' => fake()->sentence(),
            'adopter_confirmation_status' => 'pending',
            'adopter_feedback' => null,
            'confirmed_at' => null,
        ];
    }
}
