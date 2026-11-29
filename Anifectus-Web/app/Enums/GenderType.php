<?php

namespace App\Enums;

use App\Enums\Concerns\HasAutoLabel;
use Filament\Support\Contracts\HasLabel;

enum GenderType: string implements HasLabel
{
    use HasAutoLabel;

    case Male = 'male';
    case Female = 'female';
}
