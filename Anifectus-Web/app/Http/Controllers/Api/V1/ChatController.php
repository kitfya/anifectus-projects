<?php

namespace App\Http\Controllers\Api\V1;

use App\Enums\DeliveryStatus;
use App\Enums\UserRole;
use App\Events\ChatMessageSent;
use App\Http\Controllers\Controller;
use App\Http\Requests\Api\V1\ChatMessagesRequest;
use App\Http\Requests\Api\V1\StoreChatMessageRequest;
use App\Http\Resources\ChatMessageResource;
use App\Http\Resources\UserSummaryResource;
use App\Models\ChatMessage;
use App\Models\User;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;

class ChatController extends Controller
{
    public function conversations(Request $request): JsonResponse
    {
        $userId = $request->user()->id;

        $messages = ChatMessage::query()
            ->where('sender_id', $userId)
            ->orWhere('receiver_id', $userId)
            ->with(['sender', 'receiver'])
            ->latest('sent_at')
            ->get();

        $grouped = $messages->groupBy(fn (ChatMessage $message): int => $message->sender_id === $userId
            ? $message->receiver_id
            : $message->sender_id);

        $users = User::whereIn('id', $grouped->keys())->get()->keyBy('id');

        return response()->json([
            'data' => $grouped->map(function ($messages, int $otherId) use ($users, $userId): array {
                $other = $users->get($otherId);

                return [
                    'user' => $other !== null ? new UserSummaryResource($other) : null,
                    'last_message' => new ChatMessageResource($messages->first()),
                    'unread_count' => $messages
                        ->where('receiver_id', $userId)
                        ->where('delivery_status', '!=', DeliveryStatus::Read)
                        ->count(),
                ];
            })->values(),
        ]);
    }

    public function messages(ChatMessagesRequest $request): AnonymousResourceCollection
    {
        $userId = $request->user()->id;
        $otherId = $request->integer('user_id');

        $this->ensureAllowedConversation($request->user(), User::findOrFail($otherId));

        ChatMessage::query()
            ->where('sender_id', $otherId)
            ->where('receiver_id', $userId)
            ->where('delivery_status', '!=', DeliveryStatus::Read->value)
            ->update(['delivery_status' => DeliveryStatus::Read->value]);

        $messages = ChatMessage::query()
            ->where(function ($query) use ($userId, $otherId): void {
                $query->where('sender_id', $userId)->where('receiver_id', $otherId);
            })
            ->orWhere(function ($query) use ($userId, $otherId): void {
                $query->where('sender_id', $otherId)->where('receiver_id', $userId);
            })
            ->orderBy('sent_at')
            ->paginate($request->integer('per_page', 50));

        return ChatMessageResource::collection($messages);
    }

    public function send(StoreChatMessageRequest $request): JsonResponse
    {
        $this->ensureAllowedConversation(
            $request->user(),
            User::findOrFail($request->integer('receiver_id')),
        );

        $message = ChatMessage::create([
            'sender_id' => $request->user()->id,
            'receiver_id' => $request->integer('receiver_id'),
            'animal_id' => $request->input('animal_id'),
            'message_text' => $request->string('message_text')->toString(),
            'delivery_status' => DeliveryStatus::Sent,
            'sent_at' => now(),
        ]);

        broadcast(new ChatMessageSent($message));

        return response()->json([
            'data' => new ChatMessageResource($message),
        ], 201);
    }

    private function ensureAllowedConversation(User $sender, User $other): void
    {
        if ($sender->role === UserRole::Admin || $other->role === UserRole::Admin) {
            return;
        }

        $allowed = ($sender->role === UserRole::Adopter && $other->role === UserRole::PetOwner)
            || ($sender->role === UserRole::PetOwner && $other->role === UserRole::Adopter);

        abort_unless($allowed, 422, 'Chat is only available between adopters and pet owners.');
    }
}
