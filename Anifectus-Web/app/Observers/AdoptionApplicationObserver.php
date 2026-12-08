<?php

namespace App\Observers;

use App\Enums\AdminVerificationStatus;
use App\Enums\NotificationReferenceType;
use App\Enums\OwnerDecisionStatus;
use App\Enums\UserRole;
use App\Models\AdoptionApplication;
use App\Models\User;
use App\Notifications\AppNotification;
use App\Services\AuditLogger;

class AdoptionApplicationObserver
{
    public function created(AdoptionApplication $application): void
    {
        app(AuditLogger::class)->log('adoption.created', $application, [
            'animal_id' => $application->animal_id,
            'adopter_id' => $application->adopter_id,
        ]);

        $application->loadMissing(['animal.owner', 'adopter']);

        $title = 'New adoption application';
        $body = "{$application->adopter->name} applied to adopt {$application->animal->name}.";

        $application->animal->owner->notify(
            new AppNotification($title, $body, NotificationReferenceType::AdoptionApplication, $application->id),
        );

        User::where('role', UserRole::Admin)->get()->each(
            fn (User $admin) => $admin->notify(
                new AppNotification($title, $body, NotificationReferenceType::AdoptionApplication, $application->id),
            ),
        );
    }

    public function updated(AdoptionApplication $application): void
    {
        $application->loadMissing(['animal.owner', 'adopter']);

        $animalName = $application->animal->name;

        if ($application->wasChanged('admin_verification_status')) {
            app(AuditLogger::class)->log('adoption.admin_verification.updated', $application, [
                'from' => $application->getOriginal('admin_verification_status'),
                'to' => $application->admin_verification_status->value,
            ]);
        }

        if ($application->wasChanged('owner_decision_status')) {
            app(AuditLogger::class)->log('adoption.owner_decision.updated', $application, [
                'from' => $application->getOriginal('owner_decision_status'),
                'to' => $application->owner_decision_status->value,
            ]);
        }

        if ($application->wasChanged('handover_status')) {
            app(AuditLogger::class)->log('adoption.handover.updated', $application, [
                'from' => $application->getOriginal('handover_status'),
                'to' => $application->handover_status->value,
            ]);
        }

        if ($application->wasChanged('admin_verification_status')) {
            [$title, $body] = match ($application->admin_verification_status) {
                AdminVerificationStatus::Verified => ['Application verified', "Your application for {$animalName} has been verified."],
                AdminVerificationStatus::Rejected => ['Application rejected', "Your application for {$animalName} was rejected by the admin."],
                AdminVerificationStatus::Pending => [null, null],
            };

            if ($title !== null) {
                $application->adopter->notify(
                    new AppNotification($title, $body, NotificationReferenceType::AdoptionApplication, $application->id),
                );
            }

            if ($application->admin_verification_status === AdminVerificationStatus::Verified) {
                $application->animal?->owner?->notify(
                    new AppNotification(
                        'Application verified',
                        "An adoption application for {$animalName} has been verified and is ready for your decision.",
                        NotificationReferenceType::AdoptionApplication,
                        $application->id,
                    ),
                );
            }

            return;
        }

        if ($application->wasChanged('owner_decision_status')) {
            [$title, $body] = match ($application->owner_decision_status) {
                OwnerDecisionStatus::Approved => ['Application approved', "The owner approved your application for {$animalName}."],
                OwnerDecisionStatus::Rejected => ['Application rejected', "The owner rejected your application for {$animalName}."],
                OwnerDecisionStatus::Pending => [null, null],
            };

            if ($title !== null) {
                $application->adopter->notify(
                    new AppNotification($title, $body, NotificationReferenceType::AdoptionApplication, $application->id),
                );
            }

            return;
        }

        if ($application->wasChanged('handover_status')) {
            $title = 'Handover updated';
            $body = "The handover for {$animalName} is now {$application->handover_status->getLabel()}.";

            $application->adopter->notify(
                new AppNotification($title, $body, NotificationReferenceType::AdoptionApplication, $application->id),
            );

            $application->animal->owner->notify(
                new AppNotification($title, $body, NotificationReferenceType::AdoptionApplication, $application->id),
            );
        }
    }
}
