<?php

namespace App\Observers;

use App\Enums\NotificationReferenceType;
use App\Enums\VerificationStatus;
use App\Models\User;
use App\Notifications\AppNotification;
use App\Services\AuditLogger;

class UserObserver
{
    public function updated(User $user): void
    {
        if (! $user->wasChanged('verification_status')) {
            return;
        }

        app(AuditLogger::class)->log('user.verification.updated', $user, [
            'from' => $user->getOriginal('verification_status'),
            'to' => $user->verification_status->value,
        ]);

        [$title, $body] = match ($user->verification_status) {
            VerificationStatus::Verified => ['Account verified', 'Your account has been verified.'],
            VerificationStatus::Rejected => ['Account verification rejected', 'Your account verification was rejected. Check the verification notes.'],
            VerificationStatus::Pending => [null, null],
        };

        if ($title === null) {
            return;
        }

        $user->notify(new AppNotification($title, $body, NotificationReferenceType::UserVerification, $user->id));
    }
}
