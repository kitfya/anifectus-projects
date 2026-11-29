<?php

namespace Database\Factories;

use App\Models\Animal;
use App\Models\Favorite;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;

/**
 * @extends Factory<Favorite>
 */
class FavoriteFactory extends Factory
{
    /**
     * Define the model's default state.
     *
     * @return array<string, mixed>
     */
    public function definition(): array
    {
        return [
            'adopter_id' => User::factory(),
            'animal_id' => Animal::factory(),
        ];
    }
}
