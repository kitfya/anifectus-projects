<?php

namespace App\Filament\Resources\UserVerificationDocumentResource\Pages;

use App\Filament\Resources\UserVerificationDocumentResource;
use Filament\Actions;
use Filament\Resources\Pages\ListRecords;

class ListUserVerificationDocuments extends ListRecords
{
    protected static string $resource = UserVerificationDocumentResource::class;

    protected function getHeaderActions(): array
    {
        return [
            Actions\CreateAction::make(),
        ];
    }

    protected function getActions(): array
    {
        return [
            Actions\DeleteAction::make()
                ->icon('heroicon-m-trash')
                ->color('danger'),
        ];
    }
}
