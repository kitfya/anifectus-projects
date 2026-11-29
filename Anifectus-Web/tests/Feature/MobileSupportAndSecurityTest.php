<?php

use App\Enums\AdoptionStatus;
use App\Enums\ModerationStatus;
use App\Models\Animal;
use App\Models\User;
use Illuminate\Auth\Notifications\VerifyEmail;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Facades\Notification;
use Laravel\Sanctum\Sanctum;

uses(RefreshDatabase::class);

it('retrieves about anifectus information publicly', function () {
    $response = $this->getJson('/api/v1/about')
        ->assertOk()
        ->assertJsonStructure([
            'data' => [
                'name',
                'tagline',
                'version',
                'description',
                'principles' => [
                    'non_commercial',
                    'verified_community',
                    'health_transparency',
                    'decision_support',
                ],
                'contact' => [
                    'email',
                    'website',
                ],
                'faq',
            ],
        ]);

    expect($response->json('data.name'))->toBe('Anifectus');
});

it('allows an authenticated user to change password with correct current password', function () {
    $user = User::factory()->create([
        'password' => Hash::make('oldpassword123'),
    ]);

    Sanctum::actingAs($user);

    $this->patchJson('/api/v1/auth/password', [
        'current_password' => 'wrongpassword',
        'password' => 'newpassword123',
        'password_confirmation' => 'newpassword123',
    ])->assertUnprocessable()
        ->assertJsonValidationErrors(['current_password']);

    $this->patchJson('/api/v1/auth/password', [
        'current_password' => 'oldpassword123',
        'password' => 'newpassword123',
        'password_confirmation' => 'newpassword123',
    ])->assertOk()
        ->assertJsonPath('message', 'Password updated successfully.');

    expect(Hash::check('newpassword123', $user->fresh()->password))->toBeTrue();

    $this->assertDatabaseHas('audit_logs', [
        'action' => 'auth.password_changed',
        'user_id' => $user->id,
    ]);
});

it('allows updating user preferred locale through profile update', function () {
    $user = User::factory()->create([
        'preferred_locale' => 'id',
    ]);

    Sanctum::actingAs($user);

    $this->patchJson('/api/v1/profile', [
        'preferred_locale' => 'en',
    ])->assertOk()
        ->assertJsonPath('data.preferred_locale', 'en');

    expect($user->fresh()->preferred_locale)->toBe('en');

    $this->patchJson('/api/v1/profile', [
        'preferred_locale' => 'invalid-locale',
    ])->assertUnprocessable()
        ->assertJsonValidationErrors(['preferred_locale']);
});

it('sends email verification notification and allows verifying email via link', function () {
    Notification::fake();

    $user = User::factory()->create([
        'email_verified_at' => null,
    ]);

    Sanctum::actingAs($user);

    $this->postJson('/api/v1/auth/email/verification-notification')
        ->assertOk()
        ->assertJsonPath('message', 'Verification notification sent successfully.');

    Notification::assertSentTo($user, VerifyEmail::class);

    $hash = sha1($user->getEmailForVerification());
    $this->getJson("/api/v1/auth/email/verify/{$user->id}/{$hash}")
        ->assertOk()
        ->assertJsonPath('message', 'Email verified successfully.');

    expect($user->fresh()->hasVerifiedEmail())->toBeTrue();

    Sanctum::actingAs($user->fresh());
    $this->getJson('/api/v1/auth/me')
        ->assertOk()
        ->assertJsonPath('data.is_email_verified', true);
});

it('accepts POST request for spk recommendations with preferences payload', function () {
    $user = User::factory()->adopter()->create();
    Sanctum::actingAs($user);

    Animal::factory()->create([
        'name' => 'Milo',
        'species' => 'cat',
        'breed' => 'Persian',
        'age_months' => 12,
        'moderation_status' => ModerationStatus::Approved,
        'adoption_status' => AdoptionStatus::Available,
    ]);

    $this->postJson('/api/v1/spk/recommendations', [
        'species' => 'cat',
        'breed' => 'Persian',
    ])->assertOk()
        ->assertJsonStructure([
            'data',
            'meta' => ['suggestion'],
        ]);
});
