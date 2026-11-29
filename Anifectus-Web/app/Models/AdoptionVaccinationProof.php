<?php

namespace App\Models;

use App\Enums\AdopterConfirmationStatus;
use App\Observers\AdoptionVaccinationProofObserver;
use Illuminate\Database\Eloquent\Attributes\Fillable;
use Illuminate\Database\Eloquent\Attributes\ObservedBy;
use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

#[Fillable([
    'adoption_application_id',
    'uploaded_by_owner_id',
    'proof_photo_url',
    'vaccination_date',
    'vaccine_notes',
    'adopter_confirmation_status',
    'adopter_feedback',
    'confirmed_at',
])]
#[ObservedBy(AdoptionVaccinationProofObserver::class)]
class AdoptionVaccinationProof extends Model
{
    use HasFactory;

    /**
     * @return array<string, string>
     */
    protected function casts(): array
    {
        return [
            'adopter_confirmation_status' => AdopterConfirmationStatus::class,
            'vaccination_date' => 'date',
            'confirmed_at' => 'datetime',
        ];
    }

    public function adoptionApplication(): BelongsTo
    {
        return $this->belongsTo(AdoptionApplication::class);
    }

    public function uploadedByOwner(): BelongsTo
    {
        return $this->belongsTo(User::class, 'uploaded_by_owner_id');
    }
}
