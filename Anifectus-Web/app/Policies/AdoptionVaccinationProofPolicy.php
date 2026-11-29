<?php

namespace App\Policies;

use App\Models\AdoptionVaccinationProof;
use App\Models\User;

class AdoptionVaccinationProofPolicy
{
    public function view(User $user, AdoptionVaccinationProof $proof): bool
    {
        $application = $proof->adoptionApplication;

        return $user->id === $application->adopter_id
            || $user->id === $application->animal->owner_id;
    }

    public function confirm(User $user, AdoptionVaccinationProof $proof): bool
    {
        return $user->id === $proof->adoptionApplication->adopter_id;
    }
}
