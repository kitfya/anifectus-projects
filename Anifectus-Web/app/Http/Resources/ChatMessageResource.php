<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class ChatMessageResource extends JsonResource
{
    /**
     * @return array<string, mixed>
     */
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'sender_id' => $this->sender_id,
            'receiver_id' => $this->receiver_id,
            'animal_id' => $this->animal_id,
            'message_text' => $this->message_text,
            'delivery_status' => $this->delivery_status,
            'sent_at' => $this->sent_at,
            'sender' => new UserSummaryResource($this->whenLoaded('sender')),
            'receiver' => new UserSummaryResource($this->whenLoaded('receiver')),
        ];
    }
}
