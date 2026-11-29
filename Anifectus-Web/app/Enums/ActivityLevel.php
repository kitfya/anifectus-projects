<?php

namespace App\Enums;

use App\Enums\Concerns\HasAutoLabel;
use Filament\Support\Contracts\HasLabel;

enum ActivityLevel: string implements HasLabel
{
    use HasAutoLabel;

    case Low = 'low';
    case Medium = 'medium';
    case High = 'high';
}
