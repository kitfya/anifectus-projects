<?php

namespace App\Filament\Resources;

use App\Enums\ActivityLevel;
use App\Enums\AdoptionStatus;
use App\Enums\GenderType;
use App\Enums\ModerationStatus;
use App\Enums\SizeCategory;
use App\Filament\Resources\AnimalResource\Pages;
use App\Filament\Resources\AnimalResource\RelationManagers\AdoptionApplicationsRelationManager;
use App\Filament\Resources\AnimalResource\RelationManagers\PhotosRelationManager;
use App\Models\Animal;
use Filament\Forms;
use Filament\Forms\Form;
use Filament\Resources\Resource;
use Filament\Tables;
use Filament\Tables\Table;

class AnimalResource extends Resource
{
    protected static ?string $model = Animal::class;

    protected static ?string $navigationIcon = 'heroicon-o-rectangle-stack';

    public static function form(Form $form): Form
    {
        return $form
            ->schema([
                Forms\Components\Select::make('owner_id')
                    ->relationship('owner', 'name')
                    ->required(),
                Forms\Components\TextInput::make('name')
                    ->required()
                    ->maxLength(100),
                Forms\Components\TextInput::make('species')
                    ->required()
                    ->maxLength(50),
                Forms\Components\TextInput::make('breed')
                    ->maxLength(100),
                Forms\Components\TextInput::make('age_months')
                    ->required()
                    ->numeric(),
                Forms\Components\Select::make('gender')
                    ->options(GenderType::class)
                    ->required(),
                Forms\Components\Select::make('size_category')
                    ->options(SizeCategory::class)
                    ->required(),
                Forms\Components\Select::make('activity_level')
                    ->options(ActivityLevel::class)
                    ->required(),
                Forms\Components\TextInput::make('health_status')
                    ->required()
                    ->maxLength(255),
                Forms\Components\Toggle::make('vaccination_status')
                    ->required(),
                Forms\Components\Toggle::make('sterilization_status')
                    ->required(),
                Forms\Components\TextInput::make('temperament')
                    ->maxLength(255),
                Forms\Components\Textarea::make('description')
                    ->columnSpanFull(),
                Forms\Components\TextInput::make('location_city')
                    ->required()
                    ->maxLength(100),
                Forms\Components\Select::make('moderation_status')
                    ->options(ModerationStatus::class)
                    ->required(),
                Forms\Components\Textarea::make('moderation_notes')
                    ->columnSpanFull(),
                Forms\Components\Select::make('adoption_status')
                    ->options(AdoptionStatus::class)
                    ->required(),
                Forms\Components\Section::make('Animal Photos')
                    ->description('Upload and manage photos for this animal.')
                    ->schema([
                        Forms\Components\Repeater::make('photos')
                            ->relationship('photos')
                            ->schema([
                                Forms\Components\FileUpload::make('photo_url')
                                    ->image()
                                    ->directory('animal-photos')
                                    ->required(),
                                Forms\Components\Toggle::make('is_primary')
                                    ->default(false),
                                Forms\Components\TextInput::make('sort_order')
                                    ->numeric()
                                    ->default(0),
                            ])
                            ->columns(3)
                            ->defaultItems(0)
                            ->reorderable('sort_order')
                            ->columnSpanFull(),
                    ])
                    ->collapsible()
                    ->columnSpanFull(),
            ]);
    }

    public static function table(Table $table): Table
    {
        return $table
            ->columns([
                Tables\Columns\ImageColumn::make('photos.photo_url')
                    ->label('Photos')
                    ->circular()
                    ->stacked()
                    ->limit(3)
                    ->limitedRemainingText(),
                Tables\Columns\TextColumn::make('owner.name')
                    ->numeric()
                    ->sortable(),
                Tables\Columns\TextColumn::make('name')
                    ->searchable(),
                Tables\Columns\TextColumn::make('species')
                    ->searchable(),
                Tables\Columns\TextColumn::make('breed')
                    ->searchable(),
                Tables\Columns\TextColumn::make('age_months')
                    ->numeric()
                    ->sortable(),
                Tables\Columns\TextColumn::make('gender'),
                Tables\Columns\TextColumn::make('size_category'),
                Tables\Columns\TextColumn::make('activity_level'),
                Tables\Columns\TextColumn::make('health_status')
                    ->searchable(),
                Tables\Columns\IconColumn::make('vaccination_status')
                    ->boolean(),
                Tables\Columns\IconColumn::make('sterilization_status')
                    ->boolean(),
                Tables\Columns\TextColumn::make('temperament')
                    ->searchable(),
                Tables\Columns\TextColumn::make('location_city')
                    ->searchable(),
                Tables\Columns\TextColumn::make('moderation_status'),
                Tables\Columns\TextColumn::make('adoption_status'),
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
            PhotosRelationManager::class,
            AdoptionApplicationsRelationManager::class,
        ];
    }

    public static function getPages(): array
    {
        return [
            'index' => Pages\ListAnimals::route('/'),
            'create' => Pages\CreateAnimal::route('/create'),
            'edit' => Pages\EditAnimal::route('/{record}/edit'),
        ];
    }
}
