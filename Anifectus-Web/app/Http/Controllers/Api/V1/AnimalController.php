<?php

namespace App\Http\Controllers\Api\V1;

use App\Enums\AdoptionStatus;
use App\Enums\ModerationStatus;
use App\Enums\UserRole;
use App\Http\Controllers\Controller;
use App\Http\Requests\Api\V1\AnimalIndexRequest;
use App\Http\Requests\Api\V1\StoreAnimalRequest;
use App\Http\Requests\Api\V1\UpdateAnimalRequest;
use App\Http\Resources\AnimalResource;
use App\Models\Animal;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;
use Illuminate\Support\Facades\Auth;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Storage;

class AnimalController extends Controller
{
    public function index(AnimalIndexRequest $request): AnonymousResourceCollection
    {
        $query = Animal::query()
            ->where('moderation_status', ModerationStatus::Approved)
            ->where('adoption_status', AdoptionStatus::Available)
            ->with(['owner', 'photos']);

        $query->when($request->filled('q'), function ($query) use ($request): void {
            $term = '%'.$request->string('q').'%';
            $query->where(function ($query) use ($term): void {
                $query->where('name', 'like', $term)
                    ->orWhere('breed', 'like', $term)
                    ->orWhere('description', 'like', $term);
            });
        });

        foreach (['species', 'breed', 'gender', 'size_category', 'activity_level', 'location_city'] as $filter) {
            $query->when($request->filled($filter), fn ($query) => $query->where($filter, $request->input($filter)));
        }

        $query->when($request->filled('age_min'), fn ($query) => $query->where('age_months', '>=', $request->integer('age_min')));
        $query->when($request->filled('age_max'), fn ($query) => $query->where('age_months', '<=', $request->integer('age_max')));

        match ($request->input('sort', 'newest')) {
            'oldest' => $query->oldest(),
            'age_asc' => $query->orderBy('age_months'),
            'age_desc' => $query->orderByDesc('age_months'),
            default => $query->latest(),
        };

        return AnimalResource::collection($query->paginate($request->integer('per_page', 15))->withQueryString());
    }

    public function mine(Request $request): AnonymousResourceCollection
    {
        return AnimalResource::collection(
            $request->user()->animal()->with(['owner', 'photos'])->latest()->paginate(15),
        );
    }

    public function show(Animal $animal): AnimalResource
    {
        $user = Auth::guard('sanctum')->user();

        abort_unless(
            $animal->moderation_status === ModerationStatus::Approved
            || $user?->id === $animal->owner_id
            || $user?->role === UserRole::Admin,
            404,
        );

        return new AnimalResource($animal->load(['owner', 'photos']));
    }

    public function store(StoreAnimalRequest $request): JsonResponse
    {
        $validated = $request->validated();
        unset($validated['photos']);

        $animal = DB::transaction(function () use ($request, $validated): Animal {
            $animal = $request->user()->animal()->create([
                ...$validated,
                'moderation_status' => ModerationStatus::Pending,
            ]);

            foreach ($request->file('photos', []) as $index => $photo) {
                $animal->photos()->create([
                    'photo_url' => $photo->store('animals', 'public'),
                    'is_primary' => $index === 0,
                    'sort_order' => $index,
                ]);
            }

            return $animal;
        });

        return response()->json([
            'data' => new AnimalResource($animal->load(['owner', 'photos'])),
        ], 201);
    }

    public function update(UpdateAnimalRequest $request, Animal $animal): AnimalResource
    {
        $this->authorize('update', $animal);

        $animal->update([
            ...$request->validated(),
            'moderation_status' => ModerationStatus::Pending,
            'moderation_notes' => null,
        ]);

        return new AnimalResource($animal->load(['owner', 'photos']));
    }

    public function destroy(Animal $animal): JsonResponse
    {
        $this->authorize('delete', $animal);

        $animal->photos->each(function ($photo): void {
            if (! str_starts_with($photo->photo_url, 'http')) {
                Storage::disk('public')->delete($photo->photo_url);
            }
        });

        $animal->delete();

        return response()->json(null, 204);
    }
}
