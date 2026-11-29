<?php

namespace App\Notifications\Channels;

use App\Notifications\AppNotification;
use Illuminate\Notifications\Notification;

class AppNotificationChannel
{
    public function send(object $notifiable, Notification $notification): void
    {
        if ($notification instanceof AppNotification && $notification->delivery?->notification_id !== null) {
            $existing = $notification->delivery->notification;

            if ($existing !== null) {
                $notification->markSent($existing);
            }

            return;
        }

        $appNotification = $notifiable->appNotifications()->create([
            ...$notification->toAppNotification($notifiable),
            'sent_at' => now(),
        ]);

        if ($notification instanceof AppNotification) {
            $notification->markSent($appNotification);
        }
    }
}
