<?php

namespace App\Filament\Resources\AdoptionApplicationResource\Pages;

use App\Filament\Resources\AdoptionApplicationResource;
use Filament\Actions;
use Filament\Resources\Pages\EditRecord;

class EditAdoptionApplication extends EditRecord
{
    protected static string $resource = AdoptionApplicationResource::class;

    protected function getHeaderActions(): array
    {
        return [
            Actions\DeleteAction::make(),
        ];
    }
}
