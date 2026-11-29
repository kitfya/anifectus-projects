<?php

namespace Database\Factories;

use App\Models\User;
use App\Models\UserVerificationDocument;
use Illuminate\Database\Eloquent\Factories\Factory;

/**
 * @extends Factory<UserVerificationDocument>
 */
class UserVerificationDocumentFactory extends Factory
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
            'document_type' => fake()->randomElement(['identity_card', 'house_photo', 'other']),
            'file_path' => 'verification-documents/'.fake()->uuid().'.jpg',
            'uploaded_at' => now(),
        ];
    }
}
