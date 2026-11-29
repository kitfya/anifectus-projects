<?php

namespace Database\Factories;

use App\Enums\NotificationReferenceType;
use App\Enums\NotificationStatus;
use App\Models\NotificationDelivery;
use App\Models\User;
use Illuminate\Database\Eloquent\Factories\Factory;
use Illuminate\Support\Str;

/**
 * @extends Factory<NotificationDelivery>
 */
class NotificationDeliveryFactory extends Factory
{
    /**
     * Define the model's default state.
     *
     * @return array<string, mixed>
     */
    public function definition(): array
    {
        return [
            'delivery_key' => (string) Str::uuid(),
            'user_id' => User::factory(),
            'notification_id' => null,
            'title' => fake()->sentence(5),
            'reference_type' => fake()->randomElement(NotificationReferenceType::cases()),
            'reference_id' => null,
            'status' => NotificationStatus::Pending,
            'attempts' => 0,
            'error' => null,
            'sent_at' => null,
            'failed_at' => null,
        ];
    }
}
