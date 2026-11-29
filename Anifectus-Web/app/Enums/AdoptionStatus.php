<?php

namespace App\Enums;

use App\Enums\Concerns\HasAutoLabel;
use Filament\Support\Contracts\HasLabel;

enum AdoptionStatus: string implements HasLabel
{
    use HasAutoLabel;

    case Available = 'available';
    case Reserved = 'reserved';
    case Adopted = 'adopted';
}
