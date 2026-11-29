<?php

namespace Database\Factories;

use App\Models\Notification;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;

/**
 * @extends Factory<Notification>
 */
class NotificationFactory extends Factory
{
    /**
     * Define the model's default state.
     *
     * @return array<string, mixed>
     */
    public function definition(): array
    {
        return [
            'user_id' => User::factory(),
            'title' => fake()->sentence(5),
            'body' => fake()->paragraph(),
            'reference_type' => fake()->randomElement(['adoption_application', 'vaccination_proof', 'chat_message', 'user_verification']),
            'reference_id' => null,
            'is_read' => false,
            'sent_at' => now(),
        ];
    }
}
