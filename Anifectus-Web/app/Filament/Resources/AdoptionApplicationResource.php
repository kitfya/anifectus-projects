<?php

namespace App\Filament\Resources;

use App\Enums\AdminVerificationStatus;
use App\Enums\HandoverStatus;
use App\Enums\OwnerDecisionStatus;
use App\Filament\Resources\AdoptionApplicationResource\Pages;
use App\Filament\Resources\AdoptionApplicationResource\RelationManagers\VaccinationProofsRelationManager;
use App\Models\AdoptionApplication;
use Filament\Forms;
use Filament\Forms\Form;
use Filament\Resources\Resource;
use Filament\Tables;
use Filament\Tables\Table;

class AdoptionApplicationResource extends Resource
{
    protected static ?string $model = AdoptionApplication::class;

    protected static ?string $navigationIcon = 'heroicon-o-clipboard-document-check';

    protected static ?string $navigationGroup = 'Hewan & Adopsi';

    protected static ?string $navigationLabel = 'Permohonan Adopsi';

    protected static ?string $modelLabel = 'Permohonan Adopsi';

    protected static ?string $pluralModelLabel = 'Permohonan Adopsi';

    protected static ?int $navigationSort = 2;

    public static function form(Form $form): Form
    {
        return $form
            ->schema([
                Forms\Components\Section::make('Informasi Hewan & Adopter')
                    ->schema([
                        Forms\Components\Select::make('animal_id')
                            ->relationship('animal', 'name')
                            ->required(),
                        Forms\Components\Select::make('adopter_id')
                            ->relationship('adopter', 'name')
                            ->required(),
                    ]),
                Forms\Components\Section::make('Permohonan Adopsi')
                    ->schema([
                        Forms\Components\Textarea::make('reason_for_adoption')
                            ->required()
                            ->columnSpanFull()
                            ->label('Alasan Adopsi'),
                        Forms\Components\Textarea::make('living_environment')
                            ->required()
                            ->columnSpanFull()
                            ->label('Lingkungan Hidup'),
                        Forms\Components\TextInput::make('experience_level')
                            ->maxLength(100)
                            ->label('Pengalaman'),
                    ]),
                Forms\Components\Section::make('Dokumen Pendukung')
                    ->schema([
                        Forms\Components\FileUpload::make('supporting_document_url')
                            ->directory('adoption-documents')
                            ->acceptedFileTypes(['application/pdf', 'image/jpeg', 'image/png'])
                            ->maxSize(5120)
                            ->label('Dokumen Pendukung'),
                    ]),
                Forms\Components\Section::make('Verifikasi Admin')
                    ->schema([
                        Forms\Components\Select::make('admin_verification_status')
                            ->options(AdminVerificationStatus::class)
                            ->required(),
                        Forms\Components\Textarea::make('admin_notes')
                            ->columnSpanFull(),
                        Forms\Components\Select::make('verified_by_admin_id')
                            ->relationship('verifiedByAdmin', 'name'),
                    ]),
                Forms\Components\Section::make('Keputusan Pemilik')
                    ->schema([
                        Forms\Components\Select::make('owner_decision_status')
                            ->options(OwnerDecisionStatus::class)
                            ->required(),
                        Forms\Components\Textarea::make('owner_notes')
                            ->columnSpanFull(),
                        Forms\Components\DateTimePicker::make('decided_at'),
                    ]),
                Forms\Components\Section::make('Handover & Vaksinasi')
                    ->schema([
                        Forms\Components\Select::make('handover_status')
                            ->options(HandoverStatus::class)
                            ->required(),
                        Forms\Components\DateTimePicker::make('vaccination_proof_submitted_at'),
                        Forms\Components\DateTimePicker::make('vaccination_proof_confirmed_at'),
                        Forms\Components\Textarea::make('handover_notes')
                            ->columnSpanFull(),
                    ]),
            ]);
    }

    public static function table(Table $table): Table
    {
        return $table
            ->columns([
                Tables\Columns\TextColumn::make('animal.name')
                    ->searchable()
                    ->sortable(),
                Tables\Columns\TextColumn::make('adopter.name')
                    ->searchable()
                    ->sortable(),
                Tables\Columns\TextColumn::make('experience_level')
                    ->searchable(),
                Tables\Columns\TextColumn::make('supporting_document_url')
                    ->searchable(),
                Tables\Columns\TextColumn::make('admin_verification_status')
                    ->badge()
                    ->color(function (AdminVerificationStatus $state): string {
                        return match ($state->value) {
                            'verified' => 'success',
                            'pending' => 'warning',
                            'rejected' => 'danger',
                            default => 'gray',
                        };
                    }),
                Tables\Columns\TextColumn::make('verifiedByAdmin.name')
                    ->searchable()
                    ->sortable(),
                Tables\Columns\TextColumn::make('owner_decision_status')
                    ->badge()
                    ->color(function (OwnerDecisionStatus $state): string {
                        return match ($state->value) {
                            'approved' => 'success',
                            'rejected' => 'danger',
                            'pending' => 'warning',
                            default => 'gray',
                        };
                    }),
                Tables\Columns\TextColumn::make('decided_at')
                    ->dateTime()
                    ->sortable(),
                Tables\Columns\TextColumn::make('handover_status')
                    ->badge()
                    ->color(function (HandoverStatus $state): string {
                        return match ($state->value) {
                            'completed' => 'success',
                            default => 'gray',
                        };
                    }),
                Tables\Columns\TextColumn::make('vaccination_proof_submitted_at')
                    ->dateTime()
                    ->sortable(),
                Tables\Columns\TextColumn::make('vaccination_proof_confirmed_at')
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
                Tables\Actions\Action::make('verifyApplication')
                    ->label('Loloskan Berkas')
                    ->icon('heroicon-o-check-badge')
                    ->color('success')
                    ->visible(fn (AdoptionApplication $record): bool => $record->admin_verification_status !== AdminVerificationStatus::Verified)
                    ->requiresConfirmation()
                    ->action(function (AdoptionApplication $record): void {
                        $record->update([
                            'admin_verification_status' => AdminVerificationStatus::Verified,
                            'admin_notes' => null,
                            'verified_by_admin_id' => auth()->id(),
                        ]);
                    }),
                Tables\Actions\Action::make('rejectApplication')
                    ->label('Tolak Berkas')
                    ->icon('heroicon-o-x-circle')
                    ->color('danger')
                    ->visible(fn (AdoptionApplication $record): bool => $record->admin_verification_status !== AdminVerificationStatus::Rejected)
                    ->form([
                        Forms\Components\Textarea::make('admin_notes')
                            ->label('Alasan Penolakan')
                            ->required()
                            ->maxLength(1000),
                    ])
                    ->action(function (AdoptionApplication $record, array $data): void {
                        $record->update([
                            'admin_verification_status' => AdminVerificationStatus::Rejected,
                            'admin_notes' => $data['admin_notes'],
                            'verified_by_admin_id' => auth()->id(),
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
            VaccinationProofsRelationManager::class,
        ];
    }

    public static function getPages(): array
    {
        return [
            'index' => Pages\ListAdoptionApplications::route('/'),
            'create' => Pages\CreateAdoptionApplication::route('/create'),
            'edit' => Pages\EditAdoptionApplication::route('/{record}/edit'),
        ];
    }
}
