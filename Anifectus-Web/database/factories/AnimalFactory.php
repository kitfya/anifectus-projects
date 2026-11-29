<?php

namespace Database\Factories;

use App\Models\Animal;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;

/**
 * @extends Factory<Animal>
 */
class AnimalFactory extends Factory
{
    /**
     * Define the model's default state.
     *
     * @return array<string, mixed>
     */
    public function definition(): array
    {
        return [
            'owner_id' => User::factory(),
            'name' => fake()->firstName(),
            'species' => fake()->randomElement(['cat', 'dog', 'rabbit', 'bird']),
            'breed' => fake()->word(),
            'age_months' => fake()->numberBetween(1, 120),
            'gender' => fake()->randomElement(['male', 'female']),
            'size_category' => fake()->randomElement(['small', 'medium', 'large']),
            'activity_level' => fake()->randomElement(['low', 'medium', 'high']),
            'health_status' => fake()->sentence(3),
            'vaccination_status' => fake()->boolean(),
            'sterilization_status' => fake()->boolean(),
            'temperament' => fake()->word(),
            'description' => fake()->paragraph(),
            'location_city' => fake()->city(),
            'moderation_status' => 'pending',
            'moderation_notes' => null,
            'adoption_status' => 'available',
        ];
    }

    public function approved(): static
    {
        return $this->state(fn (array $attributes) => [
            'moderation_status' => 'approved',
        ]);
    }
}
