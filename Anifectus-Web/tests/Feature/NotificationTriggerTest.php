<?php

use App\Enums\AdopterConfirmationStatus;
use App\Enums\ModerationStatus;
use App\Enums\NotificationReferenceType;
use App\Enums\OwnerDecisionStatus;
use App\Enums\VerificationStatus;
use App\Models\AdoptionApplication;
use App\Models\AdoptionVaccinationProof;
use App\Models\Animal;
use App\Models\ChatMessage;
use App\Models\User;
use App\Notifications\AppNotification;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\Notification;

uses(RefreshDatabase::class);

it('notifies a user when their verification status changes', function () {
    Notification::fake();

    $user = User::factory()->create();

    $user->update(['verification_status' => VerificationStatus::Verified]);

    Notification::assertSentTo(
        $user,
        AppNotification::class,
        fn (AppNotification $notification): bool => $notification->title === 'Account verified'
            && $notification->referenceType === NotificationReferenceType::UserVerification
            && $notification->referenceId === $user->id,
    );
});

it('notifies admins about new animals and owners about moderation', function () {
    Notification::fake();

    $admin = User::factory()->admin()->create();
    $owner = User::factory()->create();
    $animal = Animal::factory()->for($owner, 'owner')->create();

    Notification::assertSentTo(
        $admin,
        AppNotification::class,
        fn (AppNotification $notification): bool => $notification->title === 'New animal pending moderation'
            && $notification->referenceType === NotificationReferenceType::Animal
            && $notification->referenceId === $animal->id,
    );

    $animal->update(['moderation_status' => ModerationStatus::Approved]);

    Notification::assertSentTo(
        $owner,
        AppNotification::class,
        fn (AppNotification $notification): bool => $notification->title === 'Animal approved'
            && $notification->referenceType === NotificationReferenceType::Animal
            && $notification->referenceId === $animal->id,
    );
});

it('notifies owners and admins about applications and adopters about decisions', function () {
    Notification::fake();

    $admin = User::factory()->admin()->create();
    $owner = User::factory()->create();
    $adopter = User::factory()->create();
    $animal = Animal::factory()->for($owner, 'owner')->create();

    $application = AdoptionApplication::factory()->for($animal)->for($adopter, 'adopter')->create();

    Notification::assertSentTo(
        $owner,
        AppNotification::class,
        fn (AppNotification $notification): bool => $notification->title === 'New adoption application'
            && $notification->referenceId === $application->id,
    );

    Notification::assertSentTo(
        $admin,
        AppNotification::class,
        fn (AppNotification $notification): bool => $notification->title === 'New adoption application'
            && $notification->referenceId === $application->id,
    );

    $application->update(['owner_decision_status' => OwnerDecisionStatus::Approved]);

    Notification::assertSentTo(
        $adopter,
        AppNotification::class,
        fn (AppNotification $notification): bool => $notification->title === 'Application approved'
            && $notification->referenceId === $application->id,
    );
});

it('notifies adopters about uploaded proofs and owners about confirmation', function () {
    Notification::fake();

    $owner = User::factory()->create();
    $adopter = User::factory()->create();
    $animal = Animal::factory()->for($owner, 'owner')->create();
    $application = AdoptionApplication::factory()->for($animal)->for($adopter, 'adopter')->create();

    $proof = AdoptionVaccinationProof::factory()
        ->for($application, 'adoptionApplication')
        ->for($owner, 'uploadedByOwner')
        ->create();

    Notification::assertSentTo(
        $adopter,
        AppNotification::class,
        fn (AppNotification $notification): bool => $notification->title === 'Vaccination proof uploaded'
            && $notification->referenceId === $proof->id,
    );

    $proof->update(['adopter_confirmation_status' => AdopterConfirmationStatus::Confirmed]);

    Notification::assertSentTo(
        $owner,
        AppNotification::class,
        fn (AppNotification $notification): bool => $notification->title === 'Vaccination proof confirmed'
            && $notification->referenceId === $proof->id,
    );
});

it('notifies the receiver about new chat messages', function () {
    Notification::fake();

    $sender = User::factory()->create();
    $receiver = User::factory()->create();

    $message = ChatMessage::factory()
        ->for($sender, 'sender')
        ->for($receiver, 'receiver')
        ->create();

    Notification::assertSentTo(
        $receiver,
        AppNotification::class,
        fn (AppNotification $notification): bool => $notification->title === "New message from {$sender->name}"
            && $notification->referenceType === NotificationReferenceType::ChatMessage
            && $notification->referenceId === $message->id,
    );
});
