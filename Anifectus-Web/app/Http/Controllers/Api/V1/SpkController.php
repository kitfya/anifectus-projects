<?php

namespace App\Http\Controllers\Api\V1;

use App\Http\Controllers\Controller;
use App\Http\Requests\Api\V1\SpkRecommendationRequest;
use App\Http\Resources\AnimalResource;
use App\Services\OllamaService;
use App\Services\SpkRecommendationService;
use Illuminate\Http\Resources\Json\AnonymousResourceCollection;

class SpkController extends Controller
{
    public function __construct(
        private readonly SpkRecommendationService $spk,
        private readonly OllamaService $ollama,
    ) {}

    public function index(SpkRecommendationRequest $request): AnonymousResourceCollection
    {
        $preferences = $request->safe()->except('ai');
        $recommendations = $this->spk->recommend($preferences);

        return AnimalResource::collection($recommendations)->additional([
            'meta' => [
                'suggestion' => $recommendations->isEmpty()
                    ? 'No animals meet the minimum score. Try relaxing your preferences.'
                    : null,
                'ai_insight' => $request->boolean('ai')
                    ? $this->ollama->recommendationInsight($preferences, $recommendations)
                    : null,
            ],
        ]);
    }
}
