<?php

namespace App\Filament\Resources\AdoptionVaccinationProofResource\Pages;

use App\Filament\Resources\AdoptionVaccinationProofResource;
use Filament\Actions;
use Filament\Resources\Pages\ListRecords;

class ListAdoptionVaccinationProofs extends ListRecords
{
    protected static string $resource = AdoptionVaccinationProofResource::class;

    protected function getHeaderActions(): array
    {
        return [
            Actions\CreateAction::make(),
        ];
    }
}
