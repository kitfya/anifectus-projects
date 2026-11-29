<?php

namespace Database\Seeders;

use App\Models\User;
use Illuminate\Database\Console\Seeds\WithoutModelEvents;
use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    use WithoutModelEvents;

    /**
     * Seed the application's database.
     */
    public function run(): void
    {
        User::updateOrCreate(
            ['email' => 'admin@anifectus.id'],
            [
                'name' => 'Admin Anifectus',
                'password' => 'password',
                'role' => 'admin',
                'verification_status' => 'verified',
                'email_verified_at' => now(),
            ],
        );

        User::firstOrCreate(
            ['email' => 'test@example.com'],
            [
                'name' => 'Test User',
                'password' => 'password',
                'role' => 'adopter',
                'verification_status' => 'verified',
                'email_verified_at' => now(),
            ],
        );
    }
}
