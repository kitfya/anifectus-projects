<?php

namespace App\Observers;

use App\Enums\NotificationReferenceType;
use App\Models\ChatMessage;
use App\Notifications\AppNotification;

class ChatMessageObserver
{
    public function created(ChatMessage $chatMessage): void
    {
        $chatMessage->receiver->notify(
            new AppNotification(
                "New message from {$chatMessage->sender->name}",
                $chatMessage->message_text,
                NotificationReferenceType::ChatMessage,
                $chatMessage->id,
            ),
        );
    }
}
