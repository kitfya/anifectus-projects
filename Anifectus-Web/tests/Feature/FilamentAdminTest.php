<?php

use App\Enums\GenderType;
use App\Enums\UserRole;
use App\Enums\VerificationStatus;
use App\Filament\Resources\AdoptionApplicationResource;
use App\Filament\Resources\AdoptionVaccinationProofResource;
use App\Filament\Resources\AnimalResource;
use App\Filament\Resources\ChatMessageResource;
use App\Filament\Resources\FavoriteResource;
use App\Filament\Resources\NotificationResource;
use App\Filament\Resources\UserResource;
use App\Filament\Resources\UserVerificationDocumentResource;
use App\Models\AdoptionApplication;
use App\Models\AdoptionVaccinationProof;
use App\Models\Animal;
use App\Models\ChatMessage;
use App\Models\Favorite;
use App\Models\Notification;
use App\Models\User;
use App\Models\UserVerificationDocument;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\Gate;

uses(RefreshDatabase::class);

it('renders every admin resource for an admin', function (string $resource) {
    $this->actingAs(User::factory()->admin()->create())
        ->get($resource::getUrl('index'))
        ->assertSuccessful();
})->with([
    UserResource::class,
    UserVerificationDocumentResource::class,
    AnimalResource::class,
    FavoriteResource::class,
    AdoptionApplicationResource::class,
    AdoptionVaccinationProofResource::class,
    NotificationResource::class,
    ChatMessageResource::class,
]);

it('renders every admin resource create page for an admin', function (string $resource) {
    $this->actingAs(User::factory()->admin()->create())
        ->get($resource::getUrl('create'))
        ->assertSuccessful();
})->with([
    UserResource::class,
    UserVerificationDocumentResource::class,
    AnimalResource::class,
    FavoriteResource::class,
    AdoptionApplicationResource::class,
    AdoptionVaccinationProofResource::class,
    NotificationResource::class,
    ChatMessageResource::class,
]);

it('renders every admin resource edit page for an admin', function (string $resource, string $model) {
    $this->actingAs(User::factory()->admin()->create())
        ->get($resource::getUrl('edit', ['record' => $model::factory()->create()]))
        ->assertSuccessful();
})->with([
    [UserResource::class, User::class],
    [UserVerificationDocumentResource::class, UserVerificationDocument::class],
    [AnimalResource::class, Animal::class],
    [FavoriteResource::class, Favorite::class],
    [AdoptionApplicationResource::class, AdoptionApplication::class],
    [AdoptionVaccinationProofResource::class, AdoptionVaccinationProof::class],
    [NotificationResource::class, Notification::class],
    [ChatMessageResource::class, ChatMessage::class],
]);

it('casts enums and authorizes admins for every ability', function () {
    $admin = User::factory()->admin()->create();
    $animal = Animal::factory()->create();

    expect($admin->role)->toBe(UserRole::Admin)
        ->and($admin->verification_status)->toBe(VerificationStatus::Pending)
        ->and($animal->gender)->toBeInstanceOf(GenderType::class)
        ->and(Gate::forUser($admin)->allows('update', $animal))->toBeTrue()
        ->and(Gate::forUser(User::factory()->create())->allows('update', $animal))->toBeFalse();
});

it('renders the dashboard for an admin', function () {
    $this->actingAs(User::factory()->admin()->create())
        ->get('/admin')
        ->assertSuccessful();
});

it('forbids non-admin users from the admin panel', function () {
    $this->actingAs(User::factory()->create())
        ->get('/admin')
        ->assertForbidden();
});
