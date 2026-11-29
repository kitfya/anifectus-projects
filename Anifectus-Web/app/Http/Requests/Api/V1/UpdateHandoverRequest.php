<?php

namespace App\Http\Requests\Api\V1;

use Illuminate\Foundation\Http\FormRequest;
use Illuminate\Validation\Rule;

class UpdateHandoverRequest extends FormRequest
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
            'handover_status' => ['required', Rule::in(['scheduled', 'completed', 'cancelled'])],
            'handover_notes' => ['nullable', 'string', 'max:2000'],
        ];
    }
}
