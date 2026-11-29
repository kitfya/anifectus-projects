<?php

namespace App\Enums;

use App\Enums\Concerns\HasAutoLabel;
use Filament\Support\Contracts\HasLabel;

enum DeliveryStatus: string implements HasLabel
{
    use HasAutoLabel;

    case Sent = 'sent';
    case Delivered = 'delivered';
    case Read = 'read';
}
