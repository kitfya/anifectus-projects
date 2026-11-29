<?php

namespace App\Notifications\Channels;

use App\Notifications\AppNotification;
use App\Services\FcmService;
use Illuminate\Notifications\Notification;

class PushNotificationChannel
{
    public function send(object $notifiable, Notification $notification): void
    {
        if (! $notification instanceof AppNotification) {
            return;
        }

        $notifiable->deviceTokens()->pluck('token')->each(
            fn (string $token) => app(FcmService::class)->send(
                $token,
                $notification->title,
                $notification->body,
                [
                    'reference_type' => $notification->referenceType->value,
                    'reference_id' => $notification->referenceId,
                ],
            ),
        );
    }
}
