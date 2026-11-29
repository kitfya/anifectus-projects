<?php

namespace App\Filament\Resources\AdoptionApplicationResource\RelationManagers;

use App\Enums\AdopterConfirmationStatus;
use Filament\Forms;
use Filament\Forms\Form;
use Filament\Resources\RelationManagers\RelationManager;
use Filament\Tables;
use Filament\Tables\Table;

class VaccinationProofsRelationManager extends RelationManager
{
    protected static string $relationship = 'vaccinationProofs';

    public function form(Form $form): Form
    {
        return $form
            ->schema([
                Forms\Components\Select::make('uploaded_by_owner_id')
                    ->relationship('uploadedByOwner', 'name')
                    ->required(),
                Forms\Components\FileUpload::make('proof_photo_url')
                    ->image()
                    ->directory('vaccination-proofs')
                    ->required(),
                Forms\Components\DatePicker::make('vaccination_date'),
                Forms\Components\Textarea::make('vaccine_notes')
                    ->columnSpanFull(),
                Forms\Components\Select::make('adopter_confirmation_status')
                    ->options(AdopterConfirmationStatus::class)
                    ->required(),
            ]);
    }

    public function table(Table $table): Table
    {
        return $table
            ->recordTitleAttribute('proof_photo_url')
            ->columns([
                Tables\Columns\ImageColumn::make('proof_photo_url'),
                Tables\Columns\TextColumn::make('uploadedByOwner.name')
                    ->sortable(),
                Tables\Columns\TextColumn::make('vaccination_date')
                    ->date()
                    ->sortable(),
                Tables\Columns\TextColumn::make('adopter_confirmation_status'),
            ])
            ->filters([
                //
            ])
            ->headerActions([
                Tables\Actions\CreateAction::make(),
            ])
            ->actions([
                Tables\Actions\EditAction::make(),
                Tables\Actions\DeleteAction::make(),
            ])
            ->bulkActions([
                Tables\Actions\BulkActionGroup::make([
                    Tables\Actions\DeleteBulkAction::make(),
                ]),
            ]);
    }
}
