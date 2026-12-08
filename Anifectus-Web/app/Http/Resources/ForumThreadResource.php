<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class ForumThreadResource extends JsonResource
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
            'category' => $this->category,
            'animal_id' => $this->animal_id,
            'animal' => new AnimalResource($this->whenLoaded('animal')),
            'author' => new ForumAuthorResource($this->whenLoaded('author')),
            'comments_count' => $this->whenCounted('comments_count'),
            'comments' => ForumCommentResource::collection($this->whenLoaded('comments')),
            'created_at' => $this->created_at,
            'updated_at' => $this->updated_at,
        ];
    }
}
