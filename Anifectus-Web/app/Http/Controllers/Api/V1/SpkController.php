<?php

namespace App\Http\Controllers\Api\V1;

use App\Http\Controllers\Controller;
use App\Http\Requests\Api\V1\SpkRecommendationRequest;
use App\Http\Resources\AnimalResource;
use App\Services\SpkRecommendationService;
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;

class SpkController extends Controller
{
    public function __construct(private readonly SpkRecommendationService $spk) {}

    public function index(SpkRecommendationRequest $request): AnonymousResourceCollection
    {
        $recommendations = $this->spk->recommend($request->validated());

        return AnimalResource::collection($recommendations)->additional([
            'meta' => [
                'suggestion' => $recommendations->isEmpty()
                    ? 'No animals meet the minimum score. Try relaxing your preferences.'
                    : null,
            ],
        ]);
    }
}
