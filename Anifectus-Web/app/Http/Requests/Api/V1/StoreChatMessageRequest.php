<?php

namespace App\Http\Requests\Api\V1;

use Illuminate\Foundation\Http\FormRequest;

class StoreChatMessageRequest extends FormRequest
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
            'receiver_id' => ['required', 'integer', 'exists:users,id', 'different:'.auth()->id()],
            'animal_id' => ['nullable', 'integer', 'exists:animals,id'],
            'message_text' => ['required', 'string', 'max:5000'],
        ];
    }
}
