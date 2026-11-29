<?php

namespace App\Enums;

use App\Enums\Concerns\HasAutoLabel;
use Filament\Support\Contracts\HasLabel;

enum SizeCategory: string implements HasLabel
{
    use HasAutoLabel;

    case Small = 'small';
    case Medium = 'medium';
    case Large = 'large';
}
