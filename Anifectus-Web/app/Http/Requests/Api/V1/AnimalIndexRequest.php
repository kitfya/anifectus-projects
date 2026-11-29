<?php

namespace App\Http\Requests\Api\V1;

use App\Enums\ActivityLevel;
use App\Enums\GenderType;
use App\Enums\SizeCategory;
use Illuminate\Foundation\Http\FormRequest;
use Illuminate\Validation\Rule;

class AnimalIndexRequest extends FormRequest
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
            'q' => ['nullable', 'string', 'max:100'],
            'species' => ['nullable', 'string', 'max:50'],
            'breed' => ['nullable', 'string', 'max:100'],
            'gender' => ['nullable', Rule::enum(GenderType::class)],
            'size_category' => ['nullable', Rule::enum(SizeCategory::class)],
            'activity_level' => ['nullable', Rule::enum(ActivityLevel::class)],
            'location_city' => ['nullable', 'string', 'max:100'],
            'age_min' => ['nullable', 'integer', 'min:0'],
            'age_max' => ['nullable', 'integer', 'gte:age_min'],
            'sort' => ['nullable', Rule::in(['newest', 'oldest', 'age_asc', 'age_desc'])],
            'per_page' => ['nullable', 'integer', 'min:1', 'max:50'],
        ];
    }
}
