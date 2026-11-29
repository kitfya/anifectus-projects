<?php

namespace App\Services;

use App\Enums\ActivityLevel;
use App\Enums\AdoptionStatus;
use App\Enums\ModerationStatus;
use App\Models\Animal;
use Illuminate\Support\Collection;

class SpkRecommendationService
{
    /**
     * @var array<string, int>
     */
    private const WEIGHTS = [
        'species' => 30,
        'breed' => 20,
        'age' => 20,
        'size_category' => 15,
        'activity_level' => 10,
        'location_city' => 5,
    ];

    private const MINIMUM_SCORE = 60;

    /**
     * @param  array<string, mixed>  $preferences
     * @return Collection<int, Animal>
     */
    public function recommend(array $preferences): Collection
    {
        $weights = $this->providedWeights($preferences);

        if ($weights === []) {
            return collect();
        }

        $totalWeight = array_sum($weights);

        return Animal::query()
            ->where('moderation_status', ModerationStatus::Approved)
            ->where('adoption_status', AdoptionStatus::Available)
            ->with(['owner', 'photos'])
            ->get()
            ->map(function (Animal $animal) use ($preferences, $weights, $totalWeight): Animal {
                $score = 0.0;

                if (isset($weights['species'])) {
                    $score += self::WEIGHTS['species'] * $this->exactMatch($animal->species, $preferences['species']);
                }

                if (isset($weights['breed'])) {
                    $score += self::WEIGHTS['breed'] * $this->breedMatch($animal->breed, $preferences['breed']);
                }

                if (isset($weights['age'])) {
                    $score += self::WEIGHTS['age'] * $this->ageMatch($animal->age_months, $preferences['age_min'] ?? null, $preferences['age_max'] ?? null);
                }

                if (isset($weights['size_category'])) {
                    $score += self::WEIGHTS['size_category'] * $this->exactMatch($animal->size_category->value, $preferences['size_category']);
                }

                if (isset($weights['activity_level'])) {
                    $score += self::WEIGHTS['activity_level'] * $this->activityMatch($animal->activity_level, $preferences['activity_level']);
                }

                if (isset($weights['location_city'])) {
                    $score += self::WEIGHTS['location_city'] * $this->locationMatch($animal->location_city, $preferences['location_city']);
                }

                $animal->setAttribute('score', round(($score / $totalWeight) * 100, 2));

                return $animal;
            })
            ->filter(fn (Animal $animal): bool => $animal->score >= self::MINIMUM_SCORE)
            ->sortByDesc('score')
            ->take(20)
            ->values();
    }

    /**
     * @param  array<string, mixed>  $preferences
     * @return array<string, int>
     */
    private function providedWeights(array $preferences): array
    {
        $weights = [];

        foreach (self::WEIGHTS as $criterion => $weight) {
            if ($criterion === 'age') {
                if (($preferences['age_min'] ?? null) !== null || ($preferences['age_max'] ?? null) !== null) {
                    $weights['age'] = $weight;
                }

                continue;
            }

            if (($preferences[$criterion] ?? null) !== null && $preferences[$criterion] !== '') {
                $weights[$criterion] = $weight;
            }
        }

        return $weights;
    }

    private function exactMatch(?string $actual, ?string $expected): float
    {
        if ($actual === null || $expected === null) {
            return 0.0;
        }

        return strtolower(trim($actual)) === strtolower(trim($expected)) ? 1.0 : 0.0;
    }

    private function breedMatch(?string $actual, ?string $expected): float
    {
        if ($actual === null || $expected === null) {
            return 0.0;
        }

        $actual = strtolower(trim($actual));
        $expected = strtolower(trim($expected));

        if ($actual === $expected) {
            return 1.0;
        }

        return str_contains($actual, $expected) || str_contains($expected, $actual) ? 0.5 : 0.0;
    }

    private function ageMatch(int $ageMonths, ?int $min, ?int $max): float
    {
        if (($min === null || $ageMonths >= $min) && ($max === null || $ageMonths <= $max)) {
            return 1.0;
        }

        $distance = $min !== null && $ageMonths < $min
            ? $min - $ageMonths
            : $ageMonths - $max;

        return max(0.0, 1.0 - ($distance / 12));
    }

    private function activityMatch(ActivityLevel $actual, string $expected): float
    {
        if ($actual->value === $expected) {
            return 1.0;
        }

        $adjacent = [
            ActivityLevel::Low->value => [ActivityLevel::Medium->value],
            ActivityLevel::Medium->value => [ActivityLevel::Low->value, ActivityLevel::High->value],
            ActivityLevel::High->value => [ActivityLevel::Medium->value],
        ];

        return in_array($expected, $adjacent[$actual->value], true) ? 0.5 : 0.0;
    }

    private function locationMatch(?string $actual, ?string $expected): float
    {
        if ($actual === null || $expected === null) {
            return 0.0;
        }

        $actual = strtolower(trim($actual));
        $expected = strtolower(trim($expected));

        if ($actual === $expected) {
            return 1.0;
        }

        return str_contains($actual, $expected) || str_contains($expected, $actual) ? 0.5 : 0.0;
    }
}
