<?php

namespace Database\Factories;

use App\Models\Animal;
use App\Models\ChatMessage;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;

/**
 * @extends Factory<ChatMessage>
 */
class ChatMessageFactory extends Factory
{
    /**
     * Define the model's default state.
     *
     * @return array<string, mixed>
     */
    public function definition(): array
    {
        return [
            'sender_id' => User::factory(),
            'receiver_id' => User::factory(),
            'animal_id' => Animal::factory(),
            'message_text' => fake()->sentence(),
            'delivery_status' => 'sent',
            'sent_at' => now(),
        ];
    }
}
