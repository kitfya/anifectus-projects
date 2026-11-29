<?php

namespace App\Filament\Resources\AdoptionVaccinationProofResource\Pages;

use App\Filament\Resources\AdoptionVaccinationProofResource;
use Filament\Actions;
use Filament\Resources\Pages\EditRecord;

class EditAdoptionVaccinationProof extends EditRecord
{
    protected static string $resource = AdoptionVaccinationProofResource::class;

    protected function getHeaderActions(): array
    {
        return [
            Actions\DeleteAction::make(),
        ];
    }
}
