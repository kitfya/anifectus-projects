<?php

namespace App\Observers;

use App\Enums\AdopterConfirmationStatus;
use App\Enums\NotificationReferenceType;
use App\Models\AdoptionVaccinationProof;
use App\Notifications\AppNotification;
use App\Services\AuditLogger;

class AdoptionVaccinationProofObserver
{
    public function created(AdoptionVaccinationProof $proof): void
    {
        app(AuditLogger::class)->log('vaccination_proof.uploaded', $proof, [
            'adoption_application_id' => $proof->adoption_application_id,
        ]);

        $proof->loadMissing('adoptionApplication.adopter', 'adoptionApplication.animal');

        $proof->adoptionApplication->adopter->notify(
            new AppNotification(
                'Vaccination proof uploaded',
                "A vaccination proof for {$proof->adoptionApplication->animal->name} was uploaded.",
                NotificationReferenceType::VaccinationProof,
                $proof->id,
            ),
        );
    }

    public function updated(AdoptionVaccinationProof $proof): void
    {
        if (! $proof->wasChanged('adopter_confirmation_status')) {
            return;
        }

        app(AuditLogger::class)->log('vaccination_proof.confirmation.updated', $proof, [
            'from' => $proof->getOriginal('adopter_confirmation_status'),
            'to' => $proof->adopter_confirmation_status->value,
        ]);

        [$title, $body] = match ($proof->adopter_confirmation_status) {
            AdopterConfirmationStatus::Confirmed => ['Vaccination proof confirmed', 'The adopter confirmed the vaccination proof.'],
            AdopterConfirmationStatus::Rejected => ['Vaccination proof rejected', 'The adopter rejected the vaccination proof.'],
            AdopterConfirmationStatus::Pending => [null, null],
        };

        if ($title === null) {
            return;
        }

        $proof->uploadedByOwner->notify(
            new AppNotification($title, $body, NotificationReferenceType::VaccinationProof, $proof->id),
        );
    }
}
