<?php

namespace App\Enums;

use App\Enums\Concerns\HasAutoLabel;
use Filament\Support\Contracts\HasLabel;

enum UserRole: string implements HasLabel
{
    use HasAutoLabel;

    case PetOwner = 'pet_owner';
    case Adopter = 'adopter';
    case Admin = 'admin';
}
