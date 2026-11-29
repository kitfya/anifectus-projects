<?php

use App\Models\User;
use Illuminate\Support\Facades\Broadcast;

Broadcast::channel('chat.{userId}', function (User $user, string $userId): bool {
    return (int) $user->id === (int) $userId;
}, ['guards' => ['sanctum', 'web']]);
