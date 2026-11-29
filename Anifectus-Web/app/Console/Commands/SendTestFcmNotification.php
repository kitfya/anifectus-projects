<?php

namespace App\Console\Commands;

use App\Services\FcmService;
use Illuminate\Console\Attributes\Description;
use Illuminate\Console\Attributes\Signature;
use Illuminate\Console\Command;

#[Signature('fcm:test {token : FCM device token} {--title=FCM test} {--body=Test notification}')]
#[Description('Send a test push notification through Firebase Cloud Messaging')]
class SendTestFcmNotification extends Command
{
    public function handle(FcmService $fcm): int
    {
        if (! $fcm->configured()) {
            $this->error('FCM is not configured. Set FCM_PROJECT_ID and FCM_CREDENTIALS first.');

            return self::FAILURE;
        }

        $fcm->send(
            $this->argument('token'),
            (string) $this->option('title'),
            (string) $this->option('body'),
        );

        $this->info('FCM test notification sent.');

        return self::SUCCESS;
    }
}
