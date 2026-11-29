<?php

namespace App\Http\Middleware;

use App\Enums\UserRole;
use App\Enums\VerificationStatus;
use Closure;
use Illuminate\Http\Request;
use Symfony\Component\HttpFoundation\Response;

class EnsureUserIsVerified
{
    public function handle(Request $request, Closure $next): Response
    {
        $user = $request->user();

        abort_unless(
            $user !== null && ($user->role === UserRole::Admin || $user->verification_status === VerificationStatus::Verified),
            403,
            'Your account must be verified by an admin before using this feature.',
        );

        return $next($request);
    }
}
