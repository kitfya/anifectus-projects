<?php

namespace App\Observers;

use App\Enums\ModerationStatus;
use App\Enums\NotificationReferenceType;
use App\Enums\UserRole;
use App\Models\Animal;
use App\Models\User;
use App\Notifications\AppNotification;
use App\Services\AuditLogger;

class AnimalObserver
{
    public function created(Animal $animal): void
    {
        app(AuditLogger::class)->log('animal.created', $animal, [
            'owner_id' => $animal->owner_id,
        ]);

        User::where('role', UserRole::Admin)->get()->each(
            fn (User $admin) => $admin->notify(new AppNotification(
                'New animal pending moderation',
                "{$animal->name} is waiting for moderation.",
                NotificationReferenceType::Animal,
                $animal->id,
            )),
        );
    }

    public function updated(Animal $animal): void
    {
        if (! $animal->wasChanged('moderation_status')) {
            return;
        }

        app(AuditLogger::class)->log('animal.moderation.updated', $animal, [
            'from' => $animal->getOriginal('moderation_status'),
            'to' => $animal->moderation_status->value,
        ]);

        [$title, $body] = match ($animal->moderation_status) {
            ModerationStatus::Approved => ['Animal approved', "{$animal->name} has been approved."],
            ModerationStatus::Rejected => ['Animal rejected', "{$animal->name} was rejected. Check the moderation notes."],
            ModerationStatus::Pending => [null, null],
        };

        if ($title === null) {
            return;
        }

        $animal->owner->notify(new AppNotification($title, $body, NotificationReferenceType::Animal, $animal->id));
    }
}
