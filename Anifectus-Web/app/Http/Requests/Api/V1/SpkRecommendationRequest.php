<?php

namespace App\Http\Requests\Api\V1;

use App\Enums\ActivityLevel;
use App\Enums\SizeCategory;
use Illuminate\Foundation\Http\FormRequest;
use Illuminate\Validation\Rule;
use Illuminate\Validation\Validator;

class SpkRecommendationRequest extends FormRequest
{
    public function authorize(): bool
    {
        return true;
    }

    /**
     * @return array<string, mixed>
     */
    public function rules(): array
    {
        return [
            'species' => ['nullable', 'string', 'max:50'],
            'breed' => ['nullable', 'string', 'max:100'],
            'age_min' => ['nullable', 'integer', 'min:0', 'max:600'],
            'age_max' => ['nullable', 'integer', 'gte:age_min', 'max:600'],
            'size_category' => ['nullable', Rule::enum(SizeCategory::class)],
            'activity_level' => ['nullable', Rule::enum(ActivityLevel::class)],
            'location_city' => ['nullable', 'string', 'max:100'],
            'ai' => ['nullable', 'boolean'],
        ];
    }

    public function withValidator(Validator $validator): void
    {
        $validator->after(function (Validator $validator): void {
            $criteria = collect($this->only([
                'species',
                'breed',
                'age_min',
                'age_max',
                'size_category',
                'activity_level',
                'location_city',
            ]))->filter(fn (mixed $value): bool => $value !== null && $value !== '');

            if ($criteria->isEmpty()) {
                $validator->errors()->add('criteria', 'At least one preference criterion is required.');
            }
        });
    }
}
