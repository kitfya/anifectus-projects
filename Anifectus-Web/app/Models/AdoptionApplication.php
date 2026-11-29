<?php

namespace App\Models;

use App\Enums\AdminVerificationStatus;
use App\Enums\HandoverStatus;
use App\Enums\OwnerDecisionStatus;
use App\Observers\AdoptionApplicationObserver;
use Illuminate\Database\Eloquent\Attributes\Fillable;
use Illuminate\Database\Eloquent\Attributes\ObservedBy;
use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

#[Fillable([
    'animal_id',
    'adopter_id',
    'reason_for_adoption',
    'living_environment',
    'experience_level',
    'supporting_document_url',
    'admin_verification_status',
    'admin_notes',
    'verified_by_admin_id',
    'owner_decision_status',
    'owner_notes',
    'decided_at',
    'handover_status',
    'vaccination_proof_submitted_at',
    'vaccination_proof_confirmed_at',
    'handover_notes',
])]
#[ObservedBy(AdoptionApplicationObserver::class)]
class AdoptionApplication extends Model
{
    use HasFactory;

    /**
     * @return array<string, string>
     */
    protected function casts(): array
    {
        return [
            'admin_verification_status' => AdminVerificationStatus::class,
            'owner_decision_status' => OwnerDecisionStatus::class,
            'handover_status' => HandoverStatus::class,
            'decided_at' => 'datetime',
            'vaccination_proof_submitted_at' => 'datetime',
            'vaccination_proof_confirmed_at' => 'datetime',
        ];
    }

    public function animal(): BelongsTo
    {
        return $this->belongsTo(Animal::class);
    }

    public function adopter(): BelongsTo
    {
        return $this->belongsTo(User::class, 'adopter_id');
    }

    public function verifiedByAdmin(): BelongsTo
    {
        return $this->belongsTo(User::class, 'verified_by_admin_id');
    }

    public function vaccinationProofs(): HasMany
    {
        return $this->hasMany(AdoptionVaccinationProof::class);
    }
}
