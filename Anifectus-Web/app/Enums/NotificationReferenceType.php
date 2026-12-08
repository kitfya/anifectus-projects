<?php

namespace App\Enums;

use App\Enums\Concerns\HasAutoLabel;
use Filament\Support\Contracts\HasLabel;

enum NotificationReferenceType: string implements HasLabel
{
    use HasAutoLabel;

    case AdoptionApplication = 'adoption_application';
    case VaccinationProof = 'vaccination_proof';
    case ChatMessage = 'chat_message';
    case ForumThread = 'forum_thread';
    case UserVerification = 'user_verification';
    case Animal = 'animal';
}
