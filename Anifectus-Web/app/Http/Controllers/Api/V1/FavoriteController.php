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
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;

class FavoriteController extends Controller
{
    public function index(Request $request): AnonymousResourceCollection
    {
        $favorites = $request->user()->favorites()
            ->with(['animal.owner', 'animal.photos'])
            ->latest('created_at')
            ->get();

        return AnimalResource::collection($favorites->pluck('animal')->filter());
    }

    public function store(StoreFavoriteRequest $request): JsonResponse
    {
        $animal = Animal::where('moderation_status', ModerationStatus::Approved)
            ->findOrFail($request->integer('animal_id'));

        Favorite::firstOrCreate([
            'adopter_id' => $request->user()->id,
            'animal_id' => $animal->id,
        ]);

        return response()->json(['data' => ['animal_id' => $animal->id]], 201);
    }

    public function destroy(Favorite $favorite): JsonResponse
    {
        $this->authorize('delete', $favorite);

        $favorite->delete();

        return response()->json(null, 204);
    }
}
