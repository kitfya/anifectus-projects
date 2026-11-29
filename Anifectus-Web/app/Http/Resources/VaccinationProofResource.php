<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;
use Illuminate\Support\Facades\Storage;

class VaccinationProofResource extends JsonResource
{
    /**
     * @return array<string, mixed>
     */
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'adoption_application_id' => $this->adoption_application_id,
            'uploaded_by_owner_id' => $this->uploaded_by_owner_id,
            'proof_photo_url' => str_starts_with($this->proof_photo_url, 'http')
                ? $this->proof_photo_url
                : Storage::disk('public')->url($this->proof_photo_url),
            'vaccination_date' => $this->vaccination_date,
            'vaccine_notes' => $this->vaccine_notes,
            'adopter_confirmation_status' => $this->adopter_confirmation_status,
            'adopter_feedback' => $this->adopter_feedback,
            'confirmed_at' => $this->confirmed_at,
            'created_at' => $this->created_at,
        ];
    }
}
