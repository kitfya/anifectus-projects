<?php

use App\Enums\NotificationReferenceType;
use App\Enums\NotificationStatus;
use App\Models\Animal;
use App\Models\DeviceToken;
use App\Models\NotificationDelivery;
use App\Models\User;
use App\Notifications\AppNotification;
use App\Notifications\Channels\PushNotificationChannel;
use App\Services\FcmService;
use Illuminate\Contracts\Queue\ShouldQueueAfterCommit;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\Log;
use Illuminate\Support\Facades\Notification;

uses(RefreshDatabase::class);

it('stores custom notifications in the app notifications table', function () {
    $user = User::factory()->create();
    $animal = Animal::factory()->create();

    Notification::sendNow($user, new AppNotification(
        title: 'Adoption update',
        body: 'Your application is being reviewed.',
        referenceType: NotificationReferenceType::AdoptionApplication,
        referenceId: $animal->id,
    ));

    $notification = $user->appNotifications()->sole();
    $delivery = NotificationDelivery::sole();

    expect($notification->title)->toBe('Adoption update')
        ->and($notification->reference_type)->toBe(NotificationReferenceType::AdoptionApplication)
        ->and($notification->reference_id)->toBe($animal->id)
        ->and($notification->is_read)->toBeFalse()
        ->and($notification->sent_at)->not->toBeNull()
        ->and($delivery->notification_id)->toBe($notification->id)
        ->and($delivery->status)->toBe(NotificationStatus::Sent)
        ->and($delivery->attempts)->toBe(1)
        ->and($delivery->sent_at)->not->toBeNull();

    $this->assertDatabaseHas('notifications', [
        'user_id' => $user->id,
        'title' => 'Adoption update',
        'reference_type' => 'adoption_application',
        'reference_id' => $animal->id,
        'is_read' => false,
    ]);
});

it('is queued after commit with retries', function () {
    $notification = new AppNotification('Title', 'Body', NotificationReferenceType::ChatMessage);

    expect($notification)
        ->toBeInstanceOf(ShouldQueueAfterCommit::class)
        ->and($notification->tries)->toBe(3)
        ->and($notification->timeout)->toBe(30)
        ->and($notification->backoff)->toBe([10, 30, 60]);
});

it('tracks and logs failed notifications', function () {
    Log::spy();

    $user = User::factory()->create();
    $notification = new AppNotification('Title', 'Body', NotificationReferenceType::ChatMessage, 42);

    $notification->via($user);
    $notification->failed(new RuntimeException('Queue failed'));

    $delivery = NotificationDelivery::sole();

    expect($delivery->status)->toBe(NotificationStatus::Failed)
        ->and($delivery->attempts)->toBe(1)
        ->and($delivery->error)->toBe('Queue failed')
        ->and($delivery->failed_at)->not->toBeNull();

    Log::shouldHaveReceived('error')
        ->once()
        ->withArgs(fn (string $message, array $context): bool => $message === 'App notification failed.'
            && $context['title'] === 'Title'
            && $context['reference_type'] === 'chat_message'
            && $context['reference_id'] === 42
            && $context['exception'] === 'Queue failed');
});

it('does not duplicate app notifications when a delivery is retried', function () {
    $user = User::factory()->create();
    $notification = new AppNotification('Title', 'Body', NotificationReferenceType::ChatMessage);

    Notification::sendNow($user, $notification);
    Notification::sendNow($user, $notification);

    expect($user->appNotifications()->count())->toBe(1)
        ->and(NotificationDelivery::sole()->attempts)->toBe(2);
});

it('pushes a notification to every registered device token', function () {
    $user = User::factory()->create();
    DeviceToken::factory()->for($user)->create(['token' => 'token-a']);
    DeviceToken::factory()->for($user)->create(['token' => 'token-b']);

    $this->mock(FcmService::class, function ($mock): void {
        $mock->shouldReceive('send')->twice();
    });

    app(PushNotificationChannel::class)->send(
        $user,
        new AppNotification('Title', 'Body', NotificationReferenceType::ChatMessage, 7),
    );
});

it('increments delivery attempts on retry', function () {
    $user = User::factory()->create();
    $notification = new AppNotification('Title', 'Body', NotificationReferenceType::ChatMessage);

    $notification->via($user);
    $notification->via($user);

    $delivery = NotificationDelivery::sole();

    expect($delivery->attempts)->toBe(2)
        ->and($delivery->status)->toBe(NotificationStatus::Pending);
});
