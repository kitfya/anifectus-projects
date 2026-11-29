<?php

namespace App\Filament\Resources\AnimalResource\Pages;

use App\Filament\Resources\AnimalResource;
use Filament\Actions;
use Filament\Resources\Pages\EditRecord;

class EditAnimal extends EditRecord
{
    protected static string $resource = AnimalResource::class;

    protected function getHeaderActions(): array
    {
        return [
            Actions\CancelAction::make()
                ->url($this->getResource()::getUrl('index')),
            Actions\DeleteAction::make()
                ->icon('heroicon-m-trash')
                ->color('danger'),
        ];
    }
}
