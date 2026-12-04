<?php

namespace App\Http\Controllers\Api\V1;

use App\Enums\ModerationStatus;
use App\Http\Controllers\Controller;
use App\Http\Requests\Api\V1\StoreFavoriteRequest;
use App\Http\Resources\AnimalResource;
use App\Models\Animal;
use App\Models\Favorite;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class FavoriteController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $favorites = $request->user()->favorites()
            ->whereHas('animal', fn ($query) => $query->where('moderation_status', ModerationStatus::Approved))
            ->with(['animal.owner', 'animal.photos'])
            ->latest('created_at')
            ->get();

        return response()->json([
            'data' => $favorites->map(fn (Favorite $favorite): array => [
                'id' => $favorite->id,
                'animal_id' => $favorite->animal_id,
                'animal' => new AnimalResource($favorite->animal),
                'created_at' => $favorite->created_at,
            ])->values(),
        ]);
    }

    public function store(StoreFavoriteRequest $request): JsonResponse
    {
        $animal = Animal::where('moderation_status', ModerationStatus::Approved)
            ->findOrFail($request->integer('animal_id'));

        $favorite = Favorite::firstOrCreate([
            'adopter_id' => $request->user()->id,
            'animal_id' => $animal->id,
        ]);

        $animal->load(['owner', 'photos']);

        return response()->json([
            'data' => [
                'id' => $favorite->id,
                'animal_id' => $animal->id,
                'animal' => new AnimalResource($animal),
                'created_at' => $favorite->created_at,
            ],
        ], 201);
    }

    public function destroy(Favorite $favorite): JsonResponse
    {
        $this->authorize('delete', $favorite);

        $favorite->delete();

        return response()->json(null, 204);
    }
}
