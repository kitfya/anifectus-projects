<?php

namespace App\Policies;

use App\Models\AdoptionApplication;
use App\Models\User;

class AdoptionApplicationPolicy
{
    public function view(User $user, AdoptionApplication $application): bool
    {
        return $user->id === $application->adopter_id
            || $user->id === $application->animal->owner_id;
    }

    public function decide(User $user, AdoptionApplication $application): bool
    {
        return $user->id === $application->animal->owner_id;
    }

    public function uploadProof(User $user, AdoptionApplication $application): bool
    {
        return $user->id === $application->animal->owner_id;
    }

    public function confirmProof(User $user, AdoptionApplication $application): bool
    {
        return $user->id === $application->adopter_id;
    }

    public function updateHandover(User $user, AdoptionApplication $application): bool
    {
        return $user->id === $application->animal->owner_id;
    }
}
