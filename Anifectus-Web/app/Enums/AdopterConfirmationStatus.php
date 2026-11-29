<?php

namespace App\Enums;

use App\Enums\Concerns\HasAutoLabel;
use Filament\Support\Contracts\HasLabel;

enum AdopterConfirmationStatus: string implements HasLabel
{
    use HasAutoLabel;

    case Pending = 'pending';
    case Confirmed = 'confirmed';
    case Rejected = 'rejected';
}
