<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class AnimalResource extends JsonResource
{
    /**
     * @return array<string, mixed>
     */
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'name' => $this->name,
            'species' => $this->species,
            'breed' => $this->breed,
            'age_months' => $this->age_months,
            'gender' => $this->gender,
            'size_category' => $this->size_category,
            'activity_level' => $this->activity_level,
            'health_status' => $this->health_status,
            'vaccination_status' => $this->vaccination_status,
            'sterilization_status' => $this->sterilization_status,
            'temperament' => $this->temperament,
            'description' => $this->description,
            'location_city' => $this->location_city,
            'moderation_status' => $this->moderation_status,
            'adoption_status' => $this->adoption_status,
            'created_at' => $this->created_at,
            'owner' => new UserSummaryResource($this->whenLoaded('owner')),
            'photos' => AnimalPhotoResource::collection($this->whenLoaded('photos')),
            'score' => $this->when(isset($this->resource->score), fn (): float => $this->resource->score),
        ];
    }
}
