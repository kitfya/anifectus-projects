<?php

namespace App\Http\Requests\Api\V1;

use Illuminate\Foundation\Http\FormRequest;

class StoreVaccinationProofRequest extends FormRequest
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
            'proof_photo' => ['required', 'image', 'mimes:jpg,jpeg,png', 'max:5120'],
            'vaccination_date' => ['nullable', 'date', 'before_or_equal:today'],
            'vaccine_notes' => ['nullable', 'string', 'max:2000'],
        ];
    }
}
