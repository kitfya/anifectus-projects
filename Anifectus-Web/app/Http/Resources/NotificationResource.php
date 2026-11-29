<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class NotificationResource extends JsonResource
{
    /**
     * @return array<string, mixed>
     */
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'title' => $this->title,
            'body' => $this->body,
            'reference_type' => $this->reference_type,
            'reference_id' => $this->reference_id,
            'is_read' => $this->is_read,
            'sent_at' => $this->sent_at,
        ];
    }
}
