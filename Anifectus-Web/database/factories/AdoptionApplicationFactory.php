<?php

namespace Database\Factories;

use App\Models\AdoptionApplication;
use App\Models\Animal;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;

/**
 * @extends Factory<AdoptionApplication>
 */
class AdoptionApplicationFactory extends Factory
{
    /**
     * Define the model's default state.
     *
     * @return array<string, mixed>
     */
    public function definition(): array
    {
        return [
            'animal_id' => Animal::factory(),
            'adopter_id' => User::factory(),
            'reason_for_adoption' => fake()->paragraph(),
            'living_environment' => fake()->paragraph(),
            'experience_level' => fake()->randomElement(['beginner', 'intermediate', 'expert']),
            'supporting_document_url' => null,
            'admin_verification_status' => 'pending',
            'admin_notes' => null,
            'verified_by_admin_id' => null,
            'owner_decision_status' => 'pending',
            'owner_notes' => null,
            'decided_at' => null,
            'handover_status' => 'pending',
            'vaccination_proof_submitted_at' => null,
            'vaccination_proof_confirmed_at' => null,
            'handover_notes' => null,
        ];
    }
}
