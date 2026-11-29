<?php

use App\Services\FcmService;
use Illuminate\Support\Facades\Cache;
use Illuminate\Support\Facades\Http;

it('exchanges service account credentials and sends an fcm message', function () {
    $privateKey = openssl_pkey_new([
        'private_key_bits' => 2048,
        'private_key_type' => OPENSSL_KEYTYPE_RSA,
    ]);

    openssl_pkey_export($privateKey, $privateKeyPem);

    config([
        'services.fcm.project_id' => 'test-project',
        'services.fcm.credentials' => json_encode([
            'project_id' => 'test-project',
            'client_email' => 'fcm@test-project.iam.gserviceaccount.com',
            'private_key' => $privateKeyPem,
            'token_uri' => 'https://oauth2.googleapis.com/token',
        ]),
    ]);

    Cache::flush();

    Http::fake([
        'https://oauth2.googleapis.com/token' => Http::response(['access_token' => 'test-access-token']),
        'https://fcm.googleapis.com/v1/projects/test-project/messages:send' => Http::response([]),
    ]);

    app(FcmService::class)->send('device-token', 'Title', 'Body', [
        'reference_type' => 'chat_message',
        'reference_id' => 9,
    ]);

    Http::assertSent(fn ($request): bool => $request->url() === 'https://fcm.googleapis.com/v1/projects/test-project/messages:send'
        && $request->hasHeader('Authorization', 'Bearer test-access-token')
        && $request['message']['token'] === 'device-token'
        && $request['message']['notification']['title'] === 'Title'
        && $request['message']['data']['reference_id'] === '9');
});
