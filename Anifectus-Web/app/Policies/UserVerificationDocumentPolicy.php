<?php

namespace App\Policies;

use App\Enums\UserRole;
use App\Models\User;
use App\Models\UserVerificationDocument;

class UserVerificationDocumentPolicy
{
    public function view(User $user, UserVerificationDocument $document): bool
    {
        return $user->id === $document->user_id || $user->role === UserRole::Admin;
    }
}
