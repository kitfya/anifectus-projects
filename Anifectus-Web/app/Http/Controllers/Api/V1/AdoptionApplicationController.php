<?php

namespace App\Http\Controllers\Api\V1;

use App\Enums\AdminVerificationStatus;
use App\Enums\AdopterConfirmationStatus;
use App\Enums\AdoptionStatus;
use App\Enums\HandoverStatus;
use App\Enums\ModerationStatus;
use App\Enums\OwnerDecisionStatus;
use App\Enums\UserRole;
use App\Http\Controllers\Controller;
use App\Http\Requests\Api\V1\DecideAdoptionApplicationRequest;
use App\Http\Requests\Api\V1\StoreAdoptionApplicationRequest;
use App\Http\Requests\Api\V1\UpdateHandoverRequest;
use App\Http\Resources\AdoptionApplicationResource;
use App\Models\AdoptionApplication;
use App\Models\Animal;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Storage;
use Symfony\Component\HttpFoundation\StreamedResponse;

class AdoptionApplicationController extends Controller
{
    public function index(Request $request): AnonymousResourceCollection
    {
        $query = AdoptionApplication::query()
            ->with(['animal.owner', 'animal.photos', 'adopter', 'vaccinationProofs'])
            ->latest();

        $user = $request->user();
        $type = $request->query('type');

        if ($type === 'incoming') {
            $query->whereHas('animal', fn ($query) => $query->where('owner_id', $user->id));
        } elseif ($type === 'outgoing') {
            $query->where('adopter_id', $user->id);
        } elseif ($user->role === UserRole::PetOwner) {
            $query->whereHas('animal', fn ($query) => $query->where('owner_id', $user->id));
        } elseif ($user->role !== UserRole::Admin) {
            $query->where('adopter_id', $user->id);
        }

        return AdoptionApplicationResource::collection($query->paginate(15));
    }

    public function store(StoreAdoptionApplicationRequest $request): JsonResponse
    {
        $application = DB::transaction(function () use ($request): AdoptionApplication {
            $animal = Animal::where('moderation_status', ModerationStatus::Approved)
                ->where('adoption_status', AdoptionStatus::Available)
                ->lockForUpdate()
                ->findOrFail($request->integer('animal_id'));

            $alreadyApplied = AdoptionApplication::where('adopter_id', $request->user()->id)
                ->where('animal_id', $animal->id)
                ->whereIn('owner_decision_status', [OwnerDecisionStatus::Pending, OwnerDecisionStatus::Approved])
                ->exists();

            abort_if($alreadyApplied, 422, 'You already have an active application for this animal.');

            $documentPath = $request->file('supporting_document')?->store('adoption-documents', 'local');

            return AdoptionApplication::create([
                'animal_id' => $animal->id,
                'adopter_id' => $request->user()->id,
                'reason_for_adoption' => $request->string('reason_for_adoption')->toString(),
                'living_environment' => $request->string('living_environment')->toString(),
                'experience_level' => $request->input('experience_level'),
                'supporting_document_url' => $documentPath,
            ]);
        });

        return response()->json([
            'data' => new AdoptionApplicationResource($application->load(['animal.owner', 'animal.photos', 'adopter'])),
        ], 201);
    }

    public function show(AdoptionApplication $application): AdoptionApplicationResource
    {
        $this->authorize('view', $application);

        return new AdoptionApplicationResource(
            $application->load(['animal.owner', 'animal.photos', 'adopter', 'vaccinationProofs']),
        );
    }

    public function downloadSupportingDocument(AdoptionApplication $application): StreamedResponse
    {
        $this->authorize('view', $application);

        abort_if($application->supporting_document_url === null, 404);
        abort_unless(Storage::disk('local')->exists($application->supporting_document_url), 404);

        return Storage::disk('local')->download($application->supporting_document_url);
    }

    public function decide(DecideAdoptionApplicationRequest $request, AdoptionApplication $application): JsonResponse
    {
        $this->authorize('decide', $application);

        $application = DB::transaction(function () use ($request, $application): AdoptionApplication {
            $application = AdoptionApplication::whereKey($application->id)->lockForUpdate()->firstOrFail();
            $animal = $application->animal()->lockForUpdate()->firstOrFail();

            abort_unless(
                $application->admin_verification_status === AdminVerificationStatus::Verified,
                422,
                'The application must be verified by an admin before the owner can decide.',
            );

            abort_unless(
                $application->owner_decision_status === OwnerDecisionStatus::Pending,
                422,
                'This application has already been decided.',
            );

            $approved = $request->string('decision')->toString() === 'approved';

            if ($approved) {
                abort_unless(
                    $animal->adoption_status === AdoptionStatus::Available,
                    422,
                    'This animal is no longer available for adoption.',
                );
            }

            $application->update([
                'owner_decision_status' => $approved ? OwnerDecisionStatus::Approved : OwnerDecisionStatus::Rejected,
                'owner_notes' => $request->input('owner_notes'),
                'decided_at' => now(),
            ]);

            if ($approved) {
                $animal->update(['adoption_status' => AdoptionStatus::Reserved]);
            }

            return $application;
        });

        return response()->json([
            'data' => new AdoptionApplicationResource($application->load(['animal.owner', 'adopter'])),
        ]);
    }

    public function updateHandover(UpdateHandoverRequest $request, AdoptionApplication $application): JsonResponse
    {
        $this->authorize('updateHandover', $application);

        $application = DB::transaction(function () use ($request, $application): AdoptionApplication {
            $application = AdoptionApplication::whereKey($application->id)->lockForUpdate()->firstOrFail();
            $animal = $application->animal()->lockForUpdate()->firstOrFail();

            abort_unless(
                $application->owner_decision_status === OwnerDecisionStatus::Approved,
                422,
                'The owner must approve the application before handover.',
            );

            $status = HandoverStatus::from($request->string('handover_status')->toString());

            if ($status === HandoverStatus::Completed) {
                abort_unless(
                    $application->vaccinationProofs()
                        ->where('adopter_confirmation_status', AdopterConfirmationStatus::Confirmed)
                        ->exists(),
                    422,
                    'A confirmed vaccination proof is required before completing the handover.',
                );
            }

            $application->update([
                'handover_status' => $status,
                'handover_notes' => $request->input('handover_notes'),
            ]);

            if ($status === HandoverStatus::Completed) {
                $animal->update(['adoption_status' => AdoptionStatus::Adopted]);
            }

            return $application;
        });

        return response()->json([
            'data' => new AdoptionApplicationResource($application->load(['animal.owner', 'adopter'])),
        ]);
    }
}
