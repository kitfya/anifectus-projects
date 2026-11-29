<?php

namespace App\Notifications;

use App\Enums\NotificationReferenceType;
use App\Enums\NotificationStatus;
use App\Models\Notification as NotificationModel;
use App\Models\NotificationDelivery;
use App\Notifications\Channels\AppNotificationChannel;
use App\Notifications\Channels\PushNotificationChannel;
use Illuminate\Bus\Queueable;
use Illuminate\Contracts\Queue\ShouldQueueAfterCommit;
use Illuminate\Notifications\Notification;
use Illuminate\Support\Facades\Log;
use Illuminate\Support\Str;
use Throwable;

class AppNotification extends Notification implements ShouldQueueAfterCommit
{
    use Queueable;

    public int $tries = 3;

    public int $timeout = 30;

    public array $backoff = [10, 30, 60];

    public string $deliveryKey;

    public ?NotificationDelivery $delivery = null;

    public function __construct(
        public string $title,
        public string $body,
        public NotificationReferenceType $referenceType,
        public ?int $referenceId = null,
    ) {
        $this->deliveryKey = (string) Str::uuid();
    }

    /**
     * @return array<int, class-string>
     */
    public function via(object $notifiable): array
    {
        // shortcut: one delivery per notification; per-recipient tracking needs a notifiable-scoped key.
        $this->delivery = NotificationDelivery::updateOrCreate(
            ['delivery_key' => $this->deliveryKey],
            [
                'user_id' => $notifiable->getKey(),
                'title' => $this->title,
                'reference_type' => $this->referenceType,
                'reference_id' => $this->referenceId,
                'status' => NotificationStatus::Pending,
                'error' => null,
                'sent_at' => null,
                'failed_at' => null,
            ],
        );

        $this->delivery->increment('attempts');

        return [AppNotificationChannel::class, PushNotificationChannel::class];
    }

    public function markSent(NotificationModel $notification): void
    {
        $this->delivery?->update([
            'notification_id' => $notification->getKey(),
            'status' => NotificationStatus::Sent,
            'sent_at' => now(),
        ]);
    }

    /**
     * @return array<string, mixed>
     */
    public function toAppNotification(object $notifiable): array
    {
        return [
            'title' => $this->title,
            'body' => $this->body,
            'reference_type' => $this->referenceType,
            'reference_id' => $this->referenceId,
        ];
    }

    public function failed(Throwable $exception): void
    {
        $this->delivery?->update([
            'status' => NotificationStatus::Failed,
            'error' => $exception->getMessage(),
            'failed_at' => now(),
        ]);

        Log::error('App notification failed.', [
            'title' => $this->title,
            'reference_type' => $this->referenceType->value,
            'reference_id' => $this->referenceId,
            'exception' => $exception->getMessage(),
        ]);
    }
}
