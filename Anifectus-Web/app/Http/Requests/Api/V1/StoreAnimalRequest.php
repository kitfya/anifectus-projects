<?php

namespace App\Http\Requests\Api\V1;

use App\Enums\ActivityLevel;
use App\Enums\GenderType;
use App\Enums\SizeCategory;
use Illuminate\Foundation\Http\FormRequest;
use Illuminate\Validation\Rule;

class StoreAnimalRequest extends FormRequest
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
            'name' => ['required', 'string', 'max:100'],
            'species' => ['required', 'string', 'max:50'],
            'breed' => ['nullable', 'string', 'max:100'],
            'age_months' => ['required', 'integer', 'min:0', 'max:600'],
            'gender' => ['required', Rule::enum(GenderType::class)],
            'size_category' => ['required', Rule::enum(SizeCategory::class)],
            'activity_level' => ['required', Rule::enum(ActivityLevel::class)],
            'health_status' => ['required', 'string', 'max:255'],
            'vaccination_status' => ['required', 'boolean'],
            'sterilization_status' => ['required', 'boolean'],
            'temperament' => ['nullable', 'string', 'max:255'],
            'description' => ['nullable', 'string'],
            'location_city' => ['required', 'string', 'max:100'],
            'photos' => ['nullable', 'array', 'max:5'],
            'photos.*' => ['image', 'mimes:jpg,jpeg,png', 'max:5120'],
        ];
    }
}
