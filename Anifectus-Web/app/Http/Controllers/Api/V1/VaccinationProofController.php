<?php

namespace App\Http\Controllers\Api\V1;

use App\Enums\AdopterConfirmationStatus;
use App\Enums\HandoverStatus;
use App\Enums\OwnerDecisionStatus;
use App\Http\Controllers\Controller;
use App\Http\Requests\Api\V1\ConfirmVaccinationProofRequest;
use App\Http\Requests\Api\V1\StoreVaccinationProofRequest;
use App\Http\Resources\VaccinationProofResource;
use App\Models\AdoptionApplication;
use App\Models\AdoptionVaccinationProof;
use Illuminate\Http\JsonResponse;

class VaccinationProofController extends Controller
{
    public function store(StoreVaccinationProofRequest $request, AdoptionApplication $application): JsonResponse
    {
        $this->authorize('uploadProof', $application);

        abort_unless(
            $application->owner_decision_status === OwnerDecisionStatus::Approved,
            422,
            'Vaccination proof can only be uploaded after the owner approves the application.',
        );

        abort_if(
            $application->handover_status === HandoverStatus::Completed,
            422,
            'Vaccination proof must be confirmed before the handover is completed.',
        );

        $proof = $application->vaccinationProofs()->create([
            'uploaded_by_owner_id' => $request->user()->id,
            'proof_photo_url' => $request->file('proof_photo')->store('vaccination-proofs', 'public'),
            'vaccination_date' => $request->input('vaccination_date'),
            'vaccine_notes' => $request->input('vaccine_notes'),
        ]);

        $application->update(['vaccination_proof_submitted_at' => now()]);

        return response()->json([
            'data' => new VaccinationProofResource($proof),
        ], 201);
    }

    public function confirm(ConfirmVaccinationProofRequest $request, AdoptionVaccinationProof $proof): JsonResponse
    {
        $this->authorize('confirm', $proof);

        abort_unless(
            $proof->adopter_confirmation_status === AdopterConfirmationStatus::Pending,
            422,
            'This vaccination proof has already been confirmed or rejected.',
        );

        $confirmed = $request->string('status')->toString() === 'confirmed';

        $proof->update([
            'adopter_confirmation_status' => $confirmed ? AdopterConfirmationStatus::Confirmed : AdopterConfirmationStatus::Rejected,
            'adopter_feedback' => $request->input('adopter_feedback'),
            'confirmed_at' => $confirmed ? now() : null,
        ]);

        if ($confirmed) {
            $proof->adoptionApplication->update(['vaccination_proof_confirmed_at' => now()]);
        }

        return response()->json([
            'data' => new VaccinationProofResource($proof->refresh()),
        ]);
    }
}
