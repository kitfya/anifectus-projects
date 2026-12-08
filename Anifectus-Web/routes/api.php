<?php

use App\Http\Controllers\Api\V1\AboutController;
use App\Http\Controllers\Api\V1\AdoptionApplicationController;
use App\Http\Controllers\Api\V1\AnimalController;
use App\Http\Controllers\Api\V1\AuthController;
use App\Http\Controllers\Api\V1\ChatController;
use App\Http\Controllers\Api\V1\DeviceTokenController;
use App\Http\Controllers\Api\V1\FavoriteController;
use App\Http\Controllers\Api\V1\ForumCommentController;
use App\Http\Controllers\Api\V1\ForumThreadController;
use App\Http\Controllers\Api\V1\NotificationController;
use App\Http\Controllers\Api\V1\ProfileController;
use App\Http\Controllers\Api\V1\SpkController;
use App\Http\Controllers\Api\V1\VaccinationProofController;
use Illuminate\Support\Facades\Route;

Route::prefix('v1')->middleware('throttle:60,1')->group(function (): void {
    Route::get('about', [AboutController::class, 'index']);

    Route::post('auth/register', [AuthController::class, 'register'])->middleware('throttle:6,1');
    Route::post('auth/login', [AuthController::class, 'login'])->middleware('throttle:6,1');
    Route::post('auth/forgot-password', [AuthController::class, 'forgotPassword'])->middleware('throttle:6,1');
    Route::get('auth/email/verify/{id}/{hash}', [AuthController::class, 'verifyEmail'])
        ->name('verification.verify');

    Route::get('animals', [AnimalController::class, 'index']);
    Route::get('animals/{animal}', [AnimalController::class, 'show']);

    Route::middleware('auth:sanctum')->group(function (): void {
        Route::get('auth/me', [AuthController::class, 'me']);
        Route::post('auth/logout', [AuthController::class, 'logout']);
        Route::patch('auth/password', [AuthController::class, 'updatePassword']);
        Route::post('auth/email/verification-notification', [AuthController::class, 'sendVerificationEmail'])
            ->middleware('throttle:6,1');

        Route::patch('profile', [ProfileController::class, 'update']);
        Route::get('profile/verification-documents', [ProfileController::class, 'verificationDocuments']);
        Route::post('profile/verification-documents', [ProfileController::class, 'storeVerificationDocument']);
        Route::get('profile/verification-documents/{document}/file', [ProfileController::class, 'downloadVerificationDocument'])
            ->name('api.v1.profile.verification-documents.download');

        Route::get('notifications', [NotificationController::class, 'index']);
        Route::patch('notifications/{notification}/read', [NotificationController::class, 'markRead']);
        Route::post('notifications/read-all', [NotificationController::class, 'markAllRead']);

        Route::get('device-tokens', [DeviceTokenController::class, 'index']);
        Route::post('device-tokens', [DeviceTokenController::class, 'store']);
        Route::delete('device-tokens/{deviceToken}', [DeviceTokenController::class, 'destroy']);

        Route::middleware('role:adopter,admin')->group(function (): void {
            Route::get('favorites', [FavoriteController::class, 'index']);
            Route::post('favorites', [FavoriteController::class, 'store']);
            Route::delete('favorites/{favorite}', [FavoriteController::class, 'destroy']);
        });

        Route::get('my/animals', [AnimalController::class, 'mine'])
            ->middleware('role:pet_owner,admin');
        Route::post('animals', [AnimalController::class, 'store'])
            ->middleware(['verified.account', 'role:pet_owner,admin']);
        Route::patch('animals/{animal}', [AnimalController::class, 'update'])
            ->middleware(['verified.account', 'role:pet_owner,admin']);
        Route::delete('animals/{animal}', [AnimalController::class, 'destroy'])
            ->middleware(['verified.account', 'role:pet_owner,admin']);

        Route::get('adoption-applications', [AdoptionApplicationController::class, 'index']);
        Route::get('adoption-applications/{application}', [AdoptionApplicationController::class, 'show']);
        Route::get('adoption-applications/{application}/supporting-document', [AdoptionApplicationController::class, 'downloadSupportingDocument'])
            ->name('api.v1.adoption-applications.supporting-document');
        Route::post('adoption-applications', [AdoptionApplicationController::class, 'store'])
            ->middleware(['verified.account', 'role:adopter,admin']);
        Route::post('adoption-applications/{application}/decision', [AdoptionApplicationController::class, 'decide'])
            ->middleware(['verified.account', 'role:pet_owner,admin']);
        Route::post('adoption-applications/{application}/handover', [AdoptionApplicationController::class, 'updateHandover'])
            ->middleware(['verified.account', 'role:pet_owner,admin']);
        Route::post('adoption-applications/{application}/vaccination-proofs', [VaccinationProofController::class, 'store'])
            ->middleware(['verified.account', 'role:pet_owner,admin']);
        Route::post('vaccination-proofs/{proof}/confirm', [VaccinationProofController::class, 'confirm'])
            ->middleware(['verified.account', 'role:adopter,admin']);

        Route::get('forum/threads', [ForumThreadController::class, 'index']);
        Route::get('forum/threads/{thread}', [ForumThreadController::class, 'show']);

        Route::middleware('verified.account')->group(function (): void {
            Route::post('forum/threads', [ForumThreadController::class, 'store']);
            Route::post('forum/threads/{thread}/comments', [ForumCommentController::class, 'store']);

            Route::get('chat/conversations', [ChatController::class, 'conversations']);
            Route::get('chat/messages', [ChatController::class, 'messages']);
            Route::post('chat/messages', [ChatController::class, 'send']);
        });

        Route::match(['get', 'post'], 'spk/recommendations', [SpkController::class, 'index'])
            ->middleware('role:adopter,pet_owner,admin');
    });
});
