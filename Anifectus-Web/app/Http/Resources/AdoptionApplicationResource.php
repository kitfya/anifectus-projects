<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class AdoptionApplicationResource extends JsonResource
{
    /**
     * @return array<string, mixed>
     */
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'animal_id' => $this->animal_id,
            'adopter_id' => $this->adopter_id,
            'reason_for_adoption' => $this->reason_for_adoption,
            'living_environment' => $this->living_environment,
            'experience_level' => $this->experience_level,
            'supporting_document_url' => $this->supporting_document_url === null
                ? null
                : route('api.v1.adoption-applications.supporting-document', $this->resource),
            'admin_verification_status' => $this->admin_verification_status,
            'admin_notes' => $this->admin_notes,
            'verified_by_admin_id' => $this->verified_by_admin_id,
            'owner_decision_status' => $this->owner_decision_status,
            'owner_notes' => $this->owner_notes,
            'decided_at' => $this->decided_at,
            'handover_status' => $this->handover_status,
            'vaccination_proof_submitted_at' => $this->vaccination_proof_submitted_at,
            'vaccination_proof_confirmed_at' => $this->vaccination_proof_confirmed_at,
            'handover_notes' => $this->handover_notes,
            'created_at' => $this->created_at,
            'animal' => new AnimalResource($this->whenLoaded('animal')),
            'adopter' => new UserSummaryResource($this->whenLoaded('adopter')),
            'vaccination_proofs' => VaccinationProofResource::collection($this->whenLoaded('vaccinationProofs')),
        ];
    }
}
