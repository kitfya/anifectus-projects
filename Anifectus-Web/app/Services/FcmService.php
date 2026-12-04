<?php

namespace App\Services;

use Illuminate\Support\Facades\Cache;
use Illuminate\Support\Facades\Http;
use Illuminate\Support\Facades\Log;

class FcmService
{
    /**
     * @param  array<string, mixed>  $data
     */
    public function send(string $token, string $title, string $body, array $data = []): void
    {
        if (! $this->configured()) {
            Log::debug('FCM is not configured; push notification skipped.');

            return;
        }

        $accessToken = $this->accessToken();

        if ($accessToken === null) {
            return;
        }

        try {
            $response = Http::withToken($accessToken)
                ->post("https://fcm.googleapis.com/v1/projects/{$this->projectId()}/messages:send", [
                    'message' => [
                        'token' => $token,
                        'notification' => [
                            'title' => $title,
                            'body' => $body,
                        ],
                        'data' => array_map(static fn (mixed $value): string => (string) $value, $data),
                    ],
                ]);

            if ($response->failed()) {
                Log::warning('FCM push notification failed.', ['status' => $response->status()]);
            }
        } catch (\Throwable $exception) {
            Log::warning('FCM push notification failed.', ['message' => $exception->getMessage()]);
        }
    }

    public function configured(): bool
    {
        return $this->projectId() !== null && $this->credentials() !== null;
    }

    private function projectId(): ?string
    {
        $projectId = config('services.fcm.project_id');

        if (! is_string($projectId) || $projectId === '') {
            $projectId = $this->credentials()['project_id'] ?? null;
        }

        return is_string($projectId) && $projectId !== '' ? $projectId : null;
    }

    /**
     * @return array<string, mixed>|null
     */
    private function credentials(): ?array
    {
        $credentials = config('services.fcm.credentials');

        if (! is_string($credentials) || $credentials === '') {
            return null;
        }

        if (! str_starts_with(ltrim($credentials), '{')) {
            $path = is_file($credentials) ? $credentials : base_path($credentials);

            if (is_file($path)) {
                $credentials = file_get_contents($path);
            }
        }

        $decoded = json_decode($credentials, true);

        return is_array($decoded) ? $decoded : null;
    }

    private function accessToken(): ?string
    {
        $credentials = $this->credentials();

        if ($credentials === null) {
            return null;
        }

        return Cache::remember('fcm_access_token', now()->addMinutes(55), function () use ($credentials): ?string {
            $now = time();
            $header = $this->base64UrlEncode(json_encode(['alg' => 'RS256', 'typ' => 'JWT']));
            $claims = $this->base64UrlEncode(json_encode([
                'iss' => $credentials['client_email'] ?? null,
                'scope' => 'https://www.googleapis.com/auth/firebase.messaging',
                'aud' => $credentials['token_uri'] ?? 'https://oauth2.googleapis.com/token',
                'iat' => $now,
                'exp' => $now + 3600,
            ]));

            $signature = '';
            $signed = openssl_sign(
                $header.'.'.$claims,
                $signature,
                $credentials['private_key'] ?? '',
                OPENSSL_ALGO_SHA256,
            );

            if (! $signed) {
                Log::warning('Unable to sign FCM credentials.');

                return null;
            }

            $response = Http::asForm()->post(
                $credentials['token_uri'] ?? 'https://oauth2.googleapis.com/token',
                [
                    'grant_type' => 'urn:ietf:params:oauth:grant-type:jwt-bearer',
                    'assertion' => $header.'.'.$claims.'.'.$this->base64UrlEncode($signature),
                ],
            );

            if ($response->failed()) {
                Log::warning('Unable to obtain FCM access token.', ['status' => $response->status()]);

                return null;
            }

            return $response->json('access_token');
        });
    }

    private function base64UrlEncode(string $value): string
    {
        return rtrim(strtr(base64_encode($value), '+/', '-_'), '=');
    }
}
