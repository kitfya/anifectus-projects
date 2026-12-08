<?php

use App\Enums\AdminVerificationStatus;
use App\Enums\AdoptionStatus;
use App\Enums\DeliveryStatus;
use App\Enums\ModerationStatus;
use App\Events\ChatMessageSent;
use App\Models\AdoptionApplication;
use App\Models\Animal;
use App\Models\ChatMessage;
use App\Models\DeviceToken;
use App\Models\Favorite;
use App\Models\Notification;
use App\Models\User;
use App\Models\UserVerificationDocument;
use App\Notifications\AppNotification;
use Illuminate\Auth\Notifications\ResetPassword;
use Illuminate\Auth\Notifications\VerifyEmail;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Http\UploadedFile;
use Illuminate\Support\Facades\Broadcast;
use Illuminate\Support\Facades\Event;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Facades\Http;
use Illuminate\Support\Facades\Notification as NotificationFacade;
use Illuminate\Support\Facades\Password;
use Illuminate\Support\Facades\Storage;
use Laravel\Sanctum\PersonalAccessToken;
use Laravel\Sanctum\Sanctum;

uses(RefreshDatabase::class);

it('registers and authenticates a user with a sanctum token', function () {
    NotificationFacade::fake();

    $this->postJson('/api/v1/auth/register', [
        'name' => 'Adopter Baru',
        'email' => 'adopter@example.com',
        'password' => 'password123',
        'password_confirmation' => 'password123',
        'role' => 'adopter',
    ])->assertCreated()
        ->assertJsonPath('data.user.email', 'adopter@example.com')
        ->assertJsonPath('data.user.role', 'adopter')
        ->assertJsonStructure(['data' => ['token', 'user' => ['id', 'name', 'email', 'role']]]);

    $this->assertDatabaseHas('users', [
        'email' => 'adopter@example.com',
        'role' => 'adopter',
        'verification_status' => 'pending',
    ]);

    $user = User::where('email', 'adopter@example.com')->firstOrFail();
    NotificationFacade::assertSentToTimes($user, VerifyEmail::class, 1);

    $login = $this->postJson('/api/v1/auth/login', [
        'email' => 'adopter@example.com',
        'password' => 'password123',
    ])->assertOk();

    $token = $login->json('data.token');

    $this->withToken($token)
        ->getJson('/api/v1/auth/me')
        ->assertOk()
        ->assertJsonPath('data.id', $user->id);

    $this->assertDatabaseHas('audit_logs', ['action' => 'auth.login', 'user_id' => $user->id]);

    $this->withToken($token)->postJson('/api/v1/auth/logout')->assertNoContent();

    expect(PersonalAccessToken::findToken($token))->toBeNull();

    $this->app['auth']->forgetGuards();

    $this->withToken($token)->getJson('/api/v1/auth/me')->assertUnauthorized();
});

it('lets a verified owner create an animal and keeps it hidden until moderated', function () {
    Storage::fake('public');

    $owner = User::factory()->petOwner()->create();
    Sanctum::actingAs($owner);

    $this->post('/api/v1/animals', [
        'name' => 'Milo',
        'species' => 'cat',
        'breed' => 'Domestic',
        'age_months' => 12,
        'gender' => 'male',
        'size_category' => 'small',
        'activity_level' => 'low',
        'health_status' => 'Healthy',
        'vaccination_status' => true,
        'sterilization_status' => false,
        'location_city' => 'Bandung',
        'photos' => [UploadedFile::fake()->image('milo.jpg')],
    ], ['Accept' => 'application/json'])
        ->assertCreated()
        ->assertJsonPath('data.moderation_status', 'pending');

    $animal = Animal::firstOrFail();

    expect($animal->owner_id)->toBe($owner->id)
        ->and($animal->moderation_status)->toBe(ModerationStatus::Pending);

    $this->assertDatabaseHas('animal_photos', ['animal_id' => $animal->id]);

    $this->getJson('/api/v1/animals')->assertOk()->assertJsonCount(0, 'data');
    $this->getJson('/api/v1/animals/'.$animal->id)->assertOk();

    $animal->update(['moderation_status' => ModerationStatus::Approved]);

    $this->getJson('/api/v1/animals')->assertOk()->assertJsonCount(1, 'data');

    $this->patchJson('/api/v1/animals/'.$animal->id, ['name' => 'Milo Updated'])
        ->assertOk()
        ->assertJsonPath('data.name', 'Milo Updated')
        ->assertJsonPath('data.moderation_status', 'pending');
});

it('blocks unverified owners from creating animals', function () {
    $owner = User::factory()->create(['role' => 'pet_owner']);
    Sanctum::actingAs($owner);

    $this->postJson('/api/v1/animals', [
        'name' => 'Milo',
        'species' => 'cat',
        'age_months' => 12,
        'gender' => 'male',
        'size_category' => 'small',
        'activity_level' => 'low',
        'health_status' => 'Healthy',
        'vaccination_status' => false,
        'sterilization_status' => false,
        'location_city' => 'Bandung',
    ])->assertForbidden();
});

it('runs the adoption flow through handover and vaccination confirmation', function () {
    Storage::fake('public');

    $owner = User::factory()->petOwner()->create();
    $adopter = User::factory()->adopter()->create();
    $animal = Animal::factory()->approved()->for($owner, 'owner')->create();

    Sanctum::actingAs($adopter);

    $this->postJson('/api/v1/adoption-applications', [
        'animal_id' => $animal->id,
        'reason_for_adoption' => 'I have a safe home.',
        'living_environment' => 'House with a garden.',
    ])->assertCreated();

    $application = AdoptionApplication::firstOrFail();

    Sanctum::actingAs($owner);

    $this->postJson('/api/v1/adoption-applications/'.$application->id.'/decision', [
        'decision' => 'approved',
    ])->assertUnprocessable();

    $application->update(['admin_verification_status' => AdminVerificationStatus::Verified]);

    expect($owner->appNotifications()->where('title', 'Application verified')->exists())->toBeTrue();

    $this->postJson('/api/v1/adoption-applications/'.$application->id.'/decision', [
        'decision' => 'approved',
        'owner_notes' => 'Welcome home.',
    ])->assertOk();

    expect($animal->fresh()->adoption_status)->toBe(AdoptionStatus::Reserved);

    $this->postJson('/api/v1/adoption-applications/'.$application->id.'/handover', [
        'handover_status' => 'completed',
    ])->assertUnprocessable();

    $this->post('/api/v1/adoption-applications/'.$application->id.'/vaccination-proofs', [
        'proof_photo' => UploadedFile::fake()->image('proof.jpg'),
    ], ['Accept' => 'application/json'])->assertCreated();

    $proof = $application->vaccinationProofs()->firstOrFail();

    Sanctum::actingAs($adopter);

    $this->postJson('/api/v1/vaccination-proofs/'.$proof->id.'/confirm', [
        'status' => 'confirmed',
    ])->assertOk();

    expect($application->fresh()->vaccination_proof_confirmed_at)->not->toBeNull();

    Sanctum::actingAs($owner);

    $this->postJson('/api/v1/adoption-applications/'.$application->id.'/handover', [
        'handover_status' => 'completed',
    ])->assertOk();

    expect($animal->fresh()->adoption_status)->toBe(AdoptionStatus::Adopted);
});

it('lets adopters favorite and unfavorite moderated animals', function () {
    $adopter = User::factory()->adopter()->create();
    $animal = Animal::factory()->approved()->create();

    Sanctum::actingAs($adopter);

    $this->postJson('/api/v1/favorites', ['animal_id' => $animal->id])
        ->assertCreated()
        ->assertJsonPath('data.animal_id', $animal->id);

    $favorite = Favorite::firstOrFail();

    $this->getJson('/api/v1/favorites')
        ->assertOk()
        ->assertJsonCount(1, 'data')
        ->assertJsonPath('data.0.id', $favorite->id)
        ->assertJsonPath('data.0.animal_id', $animal->id)
        ->assertJsonPath('data.0.animal.id', $animal->id);

    $this->deleteJson('/api/v1/favorites/'.$favorite->id)->assertNoContent();
    $this->assertDatabaseMissing('favorites', ['id' => $favorite->id]);
});

it('blocks unverified users from the chat forum', function () {
    $user = User::factory()->create(['role' => 'adopter']);
    Sanctum::actingAs($user);

    $this->getJson('/api/v1/chat/conversations')->assertForbidden();
});

it('authorizes a user for their private chat channel', function () {
    $user = User::factory()->adopter()->create();

    config([
        'broadcasting.default' => 'reverb',
        'broadcasting.connections.reverb.key' => 'test-key',
        'broadcasting.connections.reverb.secret' => 'test-secret',
        'broadcasting.connections.reverb.app_id' => 'test-app',
    ]);
    Broadcast::purge();
    require base_path('routes/channels.php');

    Sanctum::actingAs($user);
    $this->postJson('/api/broadcasting/auth', [
        'socket_id' => '1234.5678',
        'channel_name' => 'private-chat.'.$user->id,
    ])->assertOk()->assertJsonStructure(['auth']);

    $otherUser = User::factory()->adopter()->create();
    $this->postJson('/api/broadcasting/auth', [
        'socket_id' => '1234.5678',
        'channel_name' => 'private-chat.'.$otherUser->id,
    ])->assertForbidden();
});

it('only allows chat between adopters and pet owners', function () {
    $adopter = User::factory()->adopter()->create();
    $otherAdopter = User::factory()->adopter()->create();

    Sanctum::actingAs($adopter);

    $this->postJson('/api/v1/chat/messages', [
        'receiver_id' => $otherAdopter->id,
        'message_text' => 'Hello.',
    ])->assertUnprocessable();
});

it('sends and reads chat messages with realtime events', function () {
    Event::fake([ChatMessageSent::class]);

    $sender = User::factory()->adopter()->create();
    $receiver = User::factory()->petOwner()->create();

    Sanctum::actingAs($sender);

    $this->postJson('/api/v1/chat/messages', [
        'receiver_id' => $receiver->id,
        'message_text' => 'Hello there.',
    ])->assertCreated();

    Event::assertDispatched(ChatMessageSent::class);

    $message = ChatMessage::firstOrFail();

    Sanctum::actingAs($receiver);

    $this->getJson('/api/v1/chat/messages?user_id='.$sender->id)
        ->assertOk()
        ->assertJsonCount(1, 'data')
        ->assertJsonPath('data.0.message_text', 'Hello there.')
        ->assertJsonPath('data.0.sender.name', $sender->name)
        ->assertJsonPath('data.0.receiver.name', $receiver->name);

    expect($message->fresh()->delivery_status)->toBe(DeliveryStatus::Read);

    Sanctum::actingAs($sender);
    $this->postJson('/api/v1/chat/messages', [
        'receiver_id' => $receiver->id,
        'message_text' => 'Second message.',
    ])->assertCreated();

    Sanctum::actingAs($receiver);
    $this->getJson('/api/v1/chat/messages?user_id='.$sender->id)
        ->assertOk()
        ->assertJsonCount(2, 'data')
        ->assertJsonPath('data.1.message_text', 'Second message.');

    $this->getJson('/api/v1/chat/conversations')
        ->assertOk()
        ->assertJsonPath('data.0.user.id', $sender->id)
        ->assertJsonPath('data.0.unread_count', 0);
});

it('sends a password reset link and resets the password', function () {
    NotificationFacade::fake();

    $user = User::factory()->create(['password' => Hash::make('oldpassword')]);

    $this->postJson('/api/v1/auth/forgot-password', ['email' => $user->email])
        ->assertOk();

    NotificationFacade::assertSentTo($user, ResetPassword::class);

    $token = Password::createToken($user);

    $this->post('/reset-password', [
        'token' => $token,
        'email' => $user->email,
        'password' => 'newpassword123',
        'password_confirmation' => 'newpassword123',
    ])->assertRedirect('/');

    expect(Hash::check('newpassword123', $user->fresh()->password))->toBeTrue();
});

it('creates public forum threads and comments with author notifications', function () {
    NotificationFacade::fake();

    $author = User::factory()->adopter()->create();
    $commenter = User::factory()->petOwner()->create();

    Sanctum::actingAs($author);

    $threadId = $this->postJson('/api/v1/forum/threads', [
        'title' => 'Tips merawat kucing adopsi',
        'body' => 'Bagikan pengalaman kalian di sini.',
        'category' => 'tips',
    ])->assertCreated()
        ->assertJsonPath('data.author.name', $author->name)
        ->json('data.id');

    Sanctum::actingAs($commenter);

    $this->getJson('/api/v1/forum/threads?q=kucing&category=tips')
        ->assertOk()
        ->assertJsonPath('data.0.id', $threadId)
        ->assertJsonPath('data.0.comments_count', 0);

    $this->postJson("/api/v1/forum/threads/{$threadId}/comments", [
        'body' => 'Terima kasih tipsnya!',
    ])->assertCreated()
        ->assertJsonPath('data.author.name', $commenter->name);

    $this->getJson("/api/v1/forum/threads/{$threadId}")
        ->assertOk()
        ->assertJsonPath('data.comments.0.body', 'Terima kasih tipsnya!')
        ->assertJsonPath('data.comments_count', 1);

    NotificationFacade::assertSentTo($author, AppNotification::class);
});

it('requires a verified account to post in the forum', function () {
    $pending = User::factory()->create([
        'role' => 'adopter',
        'verification_status' => 'pending',
    ]);

    Sanctum::actingAs($pending);

    $this->postJson('/api/v1/forum/threads', [
        'title' => 'Halo',
        'body' => 'Belum terverifikasi.',
    ])->assertForbidden();
});

it('recommends animals using the weighted spk score', function () {
    $adopter = User::factory()->adopter()->create();
    $match = Animal::factory()->approved()->create([
        'species' => 'cat',
        'breed' => 'Domestic',
        'age_months' => 12,
        'size_category' => 'small',
        'activity_level' => 'low',
        'location_city' => 'Bandung',
    ]);
    Animal::factory()->approved()->create([
        'species' => 'dog',
        'breed' => 'Husky',
        'age_months' => 48,
        'size_category' => 'large',
        'activity_level' => 'high',
        'location_city' => 'Jakarta',
    ]);

    Sanctum::actingAs($adopter);

    $this->getJson('/api/v1/spk/recommendations?species=cat&breed=domestic&age_min=6&age_max=24&size_category=small&activity_level=low&location_city=Bandung')
        ->assertOk()
        ->assertJsonPath('data.0.id', $match->id)
        ->assertJsonPath('data.0.score', 100);

    $this->getJson('/api/v1/spk/recommendations')->assertUnprocessable();

    $this->getJson('/api/v1/spk/recommendations?species=bird&size_category=large&activity_level=high&location_city=Surabaya')
        ->assertOk()
        ->assertJsonCount(0, 'data')
        ->assertJsonPath('meta.suggestion', 'No animals meet the minimum score. Try relaxing your preferences.');
});

it('allows pet owners to use spk recommendations', function () {
    $owner = User::factory()->petOwner()->create();
    Animal::factory()->approved()->create(['species' => 'cat']);

    Sanctum::actingAs($owner);

    $this->getJson('/api/v1/spk/recommendations?species=cat')
        ->assertOk()
        ->assertJsonCount(1, 'data');
});

it('adds an optional ollama insight to spk recommendations', function () {
    config([
        'services.ollama.enabled' => true,
        'services.ollama.url' => 'http://ollama.test',
        'services.ollama.model' => 'tiny',
    ]);

    Http::fake(['ollama.test/*' => Http::response(['message' => ['content' => 'Kandidat ini cocok.']])]);

    $adopter = User::factory()->adopter()->create();
    Animal::factory()->approved()->create(['species' => 'cat']);

    Sanctum::actingAs($adopter);

    $this->postJson('/api/v1/spk/recommendations', ['species' => 'cat', 'ai' => true])
        ->assertOk()
        ->assertJsonPath('meta.ai_insight', 'Kandidat ini cocok.');

    $this->postJson('/api/v1/spk/recommendations', ['species' => 'cat'])
        ->assertOk()
        ->assertJsonPath('meta.ai_insight', null);

    Http::assertSentCount(1);
});

it('registers device tokens and marks notifications as read', function () {
    $user = User::factory()->adopter()->create();
    $notification = Notification::factory()->for($user)->create(['is_read' => false]);

    Sanctum::actingAs($user);

    $this->postJson('/api/v1/device-tokens', [
        'token' => 'device-token-1',
        'platform' => 'android',
    ])->assertCreated();

    expect(DeviceToken::firstOrFail()->user_id)->toBe($user->id);

    $this->getJson('/api/v1/notifications')
        ->assertOk()
        ->assertJsonCount(1, 'data');

    $this->patchJson('/api/v1/notifications/'.$notification->id.'/read')
        ->assertOk()
        ->assertJsonPath('data.is_read', true);
});

it('uploads verification documents privately and resets verification to pending', function () {
    Storage::fake('local');

    $user = User::factory()->verified()->create(['verification_status' => 'rejected']);
    Sanctum::actingAs($user);

    $this->post('/api/v1/profile/verification-documents', [
        'document_type' => 'identity_card',
        'file' => UploadedFile::fake()->image('identity.jpg'),
    ], ['Accept' => 'application/json'])->assertCreated();

    $document = UserVerificationDocument::firstOrFail();

    $this->get('/api/v1/profile/verification-documents/'.$document->id.'/file')->assertOk();

    $this->assertDatabaseHas('user_verification_documents', ['user_id' => $user->id]);
    expect($user->fresh()->verification_status->value)->toBe('pending');
});

it('serves a public share page only for approved animals', function () {
    $approved = Animal::factory()->approved()->create(['name' => 'Mochi']);

    $this->get('/hewan/'.$approved->id)
        ->assertOk()
        ->assertSee('Mochi');

    $pending = Animal::factory()->create(['name' => 'Belum Disetujui']);

    $this->get('/hewan/'.$pending->id)->assertNotFound();
});
