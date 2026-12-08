<?php

namespace App\Filament\Resources;

use App\Enums\AdopterConfirmationStatus;
use App\Filament\Resources\AdoptionVaccinationProofResource\Pages;
use App\Models\AdoptionVaccinationProof;
use Filament\Forms;
use Filament\Forms\Form;
use Filament\Resources\Resource;
use Filament\Tables;
use Filament\Tables\Table;

class AdoptionVaccinationProofResource extends Resource
{
    protected static ?string $model = AdoptionVaccinationProof::class;

    protected static ?string $navigationIcon = 'heroicon-o-shield-check';

    protected static ?string $navigationGroup = 'Hewan & Adopsi';

    protected static ?string $navigationLabel = 'Bukti Vaksinasi';

    protected static ?string $modelLabel = 'Bukti Vaksinasi';

    protected static ?string $pluralModelLabel = 'Bukti Vaksinasi';

    protected static ?int $navigationSort = 3;

    public static function form(Form $form): Form
    {
        return $form
            ->schema([
                Forms\Components\Select::make('adoption_application_id')
                    ->relationship('adoptionApplication', 'id')
                    ->required(),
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
                Forms\Components\Textarea::make('adopter_feedback')
                    ->columnSpanFull(),
                Forms\Components\DateTimePicker::make('confirmed_at'),
            ]);
    }

    public static function table(Table $table): Table
    {
        return $table
            ->columns([
                Tables\Columns\TextColumn::make('adoptionApplication.id')
                    ->numeric()
                    ->sortable(),
                Tables\Columns\TextColumn::make('uploadedByOwner.name')
                    ->numeric()
                    ->sortable(),
                Tables\Columns\ImageColumn::make('proof_photo_url'),
                Tables\Columns\TextColumn::make('vaccination_date')
                    ->date()
                    ->sortable(),
                Tables\Columns\TextColumn::make('adopter_confirmation_status'),
                Tables\Columns\TextColumn::make('confirmed_at')
                    ->dateTime()
                    ->sortable(),
                Tables\Columns\TextColumn::make('created_at')
                    ->dateTime()
                    ->sortable()
                    ->toggleable(isToggledHiddenByDefault: true),
                Tables\Columns\TextColumn::make('updated_at')
                    ->dateTime()
                    ->sortable()
                    ->toggleable(isToggledHiddenByDefault: true),
            ])
            ->filters([
                //
            ])
            ->actions([
                Tables\Actions\EditAction::make(),
            ])
            ->bulkActions([
                Tables\Actions\BulkActionGroup::make([
                    Tables\Actions\DeleteBulkAction::make(),
                ]),
            ]);
    }

    public static function getRelations(): array
    {
        return [
            //
        ];
    }

    public static function getPages(): array
    {
        return [
            'index' => Pages\ListAdoptionVaccinationProofs::route('/'),
            'create' => Pages\CreateAdoptionVaccinationProof::route('/create'),
            'edit' => Pages\EditAdoptionVaccinationProof::route('/{record}/edit'),
        ];
    }
}
