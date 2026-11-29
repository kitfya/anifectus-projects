<?php

namespace App\Filament\Resources\UserVerificationDocumentResource\Pages;

use App\Filament\Resources\UserVerificationDocumentResource;
use Filament\Actions;
use Filament\Resources\Pages\EditRecord;

class EditUserVerificationDocument extends EditRecord
{
    protected static string $resource = UserVerificationDocumentResource::class;

    protected function getHeaderActions(): array
    {
        return [
            Actions\DeleteAction::make(),
        ];
    }
}
