<?php

namespace App\Http\Controllers\Api\V1;

use App\Enums\VerificationStatus;
use App\Http\Controllers\Controller;
use App\Http\Requests\Api\V1\StoreVerificationDocumentRequest;
use App\Http\Requests\Api\V1\UpdateProfileRequest;
use App\Http\Resources\UserResource;
use App\Http\Resources\VerificationDocumentResource;
use App\Models\UserVerificationDocument;
use App\Services\AuditLogger;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;
use Illuminate\Support\Facades\Storage;
use Symfony\Component\HttpFoundation\StreamedResponse;

class ProfileController extends Controller
{
    public function update(UpdateProfileRequest $request): UserResource
    {
        $user = $request->user();
        $user->update($request->validated());

        return new UserResource($user->refresh());
    }

    public function verificationDocuments(Request $request): AnonymousResourceCollection
    {
        return VerificationDocumentResource::collection(
            $request->user()->verification()->latest('uploaded_at')->get(),
        );
    }

    public function storeVerificationDocument(StoreVerificationDocumentRequest $request): JsonResponse
    {
        $user = $request->user();
        $path = $request->file('file')->store('verification-documents', 'local');

        $document = $user->verification()->create([
            'document_type' => $request->string('document_type')->toString(),
            'file_path' => $path,
            'uploaded_at' => now(),
        ]);

        app(AuditLogger::class)->log('verification_document.uploaded', $document, [
            'document_type' => $document->document_type,
        ], $user);

        $user->update([
            'verification_status' => VerificationStatus::Pending,
            'verification_notes' => null,
            'verified_at' => null,
            'verified_by' => null,
        ]);

        return response()->json([
            'data' => new VerificationDocumentResource($document),
        ], 201);
    }

    public function downloadVerificationDocument(UserVerificationDocument $document): StreamedResponse
    {
        $this->authorize('view', $document);

        abort_unless(Storage::disk('local')->exists($document->file_path), 404);

        return Storage::disk('local')->download($document->file_path);
    }
}
