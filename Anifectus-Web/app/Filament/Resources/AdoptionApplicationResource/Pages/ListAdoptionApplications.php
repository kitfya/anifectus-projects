<?php

namespace App\Filament\Resources\AdoptionApplicationResource\Pages;

use App\Filament\Resources\AdoptionApplicationResource;
use Filament\Actions;
use Filament\Resources\Pages\ListRecords;

class ListAdoptionApplications extends ListRecords
{
    protected static string $resource = AdoptionApplicationResource::class;

    protected function getHeaderActions(): array
    {
        return [
            Actions\CreateAction::make()
                ->label('Ajukan Permohonan')
                ->icon('heroicon-m-document-plus'),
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
