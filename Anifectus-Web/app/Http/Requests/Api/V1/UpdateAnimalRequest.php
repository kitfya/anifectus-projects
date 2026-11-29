<?php

namespace App\Http\Requests\Api\V1;

use App\Enums\ActivityLevel;
use App\Enums\GenderType;
use App\Enums\SizeCategory;
use Illuminate\Foundation\Http\FormRequest;
use Illuminate\Validation\Rule;

class UpdateAnimalRequest extends FormRequest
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
            'name' => ['sometimes', 'required', 'string', 'max:100'],
            'species' => ['sometimes', 'required', 'string', 'max:50'],
            'breed' => ['sometimes', 'nullable', 'string', 'max:100'],
            'age_months' => ['sometimes', 'required', 'integer', 'min:0', 'max:600'],
            'gender' => ['sometimes', 'required', Rule::enum(GenderType::class)],
            'size_category' => ['sometimes', 'required', Rule::enum(SizeCategory::class)],
            'activity_level' => ['sometimes', 'required', Rule::enum(ActivityLevel::class)],
            'health_status' => ['sometimes', 'required', 'string', 'max:255'],
            'vaccination_status' => ['sometimes', 'required', 'boolean'],
            'sterilization_status' => ['sometimes', 'required', 'boolean'],
            'temperament' => ['sometimes', 'nullable', 'string', 'max:255'],
            'description' => ['sometimes', 'nullable', 'string'],
            'location_city' => ['sometimes', 'required', 'string', 'max:100'],
        ];
    }
}
