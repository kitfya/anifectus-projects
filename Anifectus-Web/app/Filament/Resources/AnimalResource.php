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
use Filament\Support\Enums\FontWeight;
use Filament\Tables;
use Filament\Tables\Columns\TextColumn\TextColumnSize;
use Filament\Tables\Table;

class AnimalResource extends Resource
{
    protected static ?string $model = Animal::class;

    protected static ?string $navigationIcon = 'heroicon-o-heart';

    protected static ?string $navigationGroup = 'Hewan & Adopsi';

    protected static ?string $navigationLabel = 'Hewan';

    protected static ?string $modelLabel = 'Hewan';

    protected static ?string $pluralModelLabel = 'Hewan';

    protected static ?int $navigationSort = 1;

    public static function form(Form $form): Form
    {
        return $form
            ->schema([
                Forms\Components\Section::make('Informasi Hewan')
                    ->description('Data dasar hewan yang tampil di aplikasi.')
                    ->schema([
                        Forms\Components\Select::make('owner_id')
                            ->relationship('owner', 'name')
                            ->label('Pemilik')
                            ->required(),
                        Forms\Components\TextInput::make('name')
                            ->label('Nama')
                            ->required()
                            ->maxLength(100),
                        Forms\Components\TextInput::make('species')
                            ->label('Spesies')
                            ->required()
                            ->maxLength(50),
                        Forms\Components\TextInput::make('breed')
                            ->label('Ras')
                            ->maxLength(100),
                        Forms\Components\TextInput::make('age_months')
                            ->label('Usia (bulan)')
                            ->required()
                            ->numeric(),
                        Forms\Components\Select::make('gender')
                            ->label('Jenis Kelamin')
                            ->options(GenderType::class)
                            ->required(),
                        Forms\Components\Select::make('size_category')
                            ->label('Ukuran')
                            ->options(SizeCategory::class)
                            ->required(),
                        Forms\Components\Select::make('activity_level')
                            ->label('Tingkat Aktivitas')
                            ->options(ActivityLevel::class)
                            ->required(),
                        Forms\Components\TextInput::make('health_status')
                            ->label('Status Kesehatan')
                            ->required()
                            ->maxLength(255),
                        Forms\Components\TextInput::make('temperament')
                            ->label('Temperamen')
                            ->maxLength(255),
                    ])
                    ->columns(2),
                Forms\Components\Section::make('Status Adopsi & Lokasi')
                    ->schema([
                        Forms\Components\Toggle::make('vaccination_status')
                            ->label('Sudah Vaksin')
                            ->required(),
                        Forms\Components\Toggle::make('sterilization_status')
                            ->label('Sudah Steril')
                            ->required(),
                        Forms\Components\TextInput::make('location_city')
                            ->label('Kota')
                            ->required()
                            ->maxLength(100),
                        Forms\Components\Select::make('moderation_status')
                            ->label('Status Moderasi')
                            ->options(ModerationStatus::class)
                            ->required(),
                        Forms\Components\Select::make('adoption_status')
                            ->label('Status Adopsi')
                            ->options(AdoptionStatus::class)
                            ->required(),
                        Forms\Components\Textarea::make('description')
                            ->label('Deskripsi')
                            ->columnSpanFull(),
                        Forms\Components\Textarea::make('moderation_notes')
                            ->label('Catatan Moderasi')
                            ->columnSpanFull(),
                    ])
                    ->columns(2),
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
                Tables\Columns\Layout\Stack::make([
                    Tables\Columns\ImageColumn::make('photos.photo_url')
                        ->height('11rem')
                        ->width('100%')
                        ->extraAttributes(['class' => 'animal-card-photo'])
                        ->extraImgAttributes(['class' => 'object-cover']),
                    Tables\Columns\Layout\Stack::make([
                        Tables\Columns\Layout\Split::make([
                            Tables\Columns\TextColumn::make('name')
                                ->searchable()
                                ->sortable()
                                ->size(TextColumnSize::Large)
                                ->weight(FontWeight::Bold),
                            Tables\Columns\TextColumn::make('moderation_status')
                                ->badge()
                                ->formatStateUsing(fn (ModerationStatus $state): string => match ($state) {
                                    ModerationStatus::Approved => 'Disetujui',
                                    ModerationStatus::Pending => 'Menunggu',
                                    ModerationStatus::Rejected => 'Ditolak',
                                })
                                ->color(fn (ModerationStatus $state): string => match ($state) {
                                    ModerationStatus::Approved => 'success',
                                    ModerationStatus::Pending => 'warning',
                                    ModerationStatus::Rejected => 'danger',
                                }),
                        ]),
                        Tables\Columns\TextColumn::make('species')
                            ->searchable(['species', 'breed', 'location_city'])
                            ->description(fn (Animal $record): string => collect([$record->breed, $record->location_city])->filter()->join(' · ')),
                        Tables\Columns\Layout\Split::make([
                            Tables\Columns\TextColumn::make('age_months')
                                ->icon('heroicon-m-cake')
                                ->formatStateUsing(fn (int $state): string => $state < 12
                                    ? "{$state} bulan"
                                    : intdiv($state, 12).' tahun'),
                            Tables\Columns\TextColumn::make('gender')
                                ->icon('heroicon-m-user')
                                ->formatStateUsing(fn (GenderType $state): string => match ($state) {
                                    GenderType::Male => 'Jantan',
                                    GenderType::Female => 'Betina',
                                }),
                            Tables\Columns\TextColumn::make('adoption_status')
                                ->badge()
                                ->formatStateUsing(fn (AdoptionStatus $state): string => match ($state) {
                                    AdoptionStatus::Available => 'Tersedia',
                                    AdoptionStatus::Reserved => 'Dipesan',
                                    AdoptionStatus::Adopted => 'Diadopsi',
                                })
                                ->color(fn (AdoptionStatus $state): string => match ($state) {
                                    AdoptionStatus::Available => 'success',
                                    AdoptionStatus::Reserved => 'warning',
                                    AdoptionStatus::Adopted => 'info',
                                }),
                        ]),
                        Tables\Columns\Layout\Split::make([
                            Tables\Columns\IconColumn::make('vaccination_status')
                                ->boolean()
                                ->trueIcon('heroicon-o-check-badge')
                                ->falseIcon('heroicon-o-x-mark')
                                ->trueColor('success')
                                ->falseColor('gray')
                                ->tooltip(fn (Animal $record): string => $record->vaccination_status ? 'Sudah vaksin' : 'Belum vaksin'),
                            Tables\Columns\IconColumn::make('sterilization_status')
                                ->boolean()
                                ->trueIcon('heroicon-o-check-badge')
                                ->falseIcon('heroicon-o-x-mark')
                                ->trueColor('success')
                                ->falseColor('gray')
                                ->tooltip(fn (Animal $record): string => $record->sterilization_status ? 'Sudah steril' : 'Belum steril'),
                            Tables\Columns\TextColumn::make('owner.name')
                                ->icon('heroicon-m-user-circle')
                                ->color('gray')
                                ->size(TextColumnSize::Small),
                        ]),
                    ])
                        ->space(2)
                        ->extraAttributes(['class' => 'animal-card-body']),
                ])
                    ->space(0)
                    ->extraAttributes(['class' => 'animal-card']),
            ])
            ->contentGrid([
                'default' => 1,
                'md' => 2,
                'xl' => 3,
            ])
            ->defaultSort('created_at', 'desc')
            ->emptyStateHeading('Belum ada hewan')
            ->emptyStateDescription('Tambahkan hewan pertama untuk mulai mengelola data adopsi.')
            ->emptyStateIcon('heroicon-o-heart')
            ->actions([
                Tables\Actions\Action::make('approve')
                    ->label('Setujui')
                    ->icon('heroicon-o-check-badge')
                    ->color('success')
                    ->visible(fn (Animal $record): bool => $record->moderation_status !== ModerationStatus::Approved)
                    ->requiresConfirmation()
                    ->action(function (Animal $record): void {
                        $record->update([
                            'moderation_status' => ModerationStatus::Approved,
                            'moderation_notes' => null,
                        ]);
                    }),
                Tables\Actions\Action::make('rejectModeration')
                    ->label('Tolak')
                    ->icon('heroicon-o-x-circle')
                    ->color('danger')
                    ->visible(fn (Animal $record): bool => $record->moderation_status !== ModerationStatus::Rejected)
                    ->form([
                        Forms\Components\Textarea::make('moderation_notes')
                            ->label('Alasan Penolakan')
                            ->required()
                            ->maxLength(1000),
                    ])
                    ->action(function (Animal $record, array $data): void {
                        $record->update([
                            'moderation_status' => ModerationStatus::Rejected,
                            'moderation_notes' => $data['moderation_notes'],
                        ]);
                    }),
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
