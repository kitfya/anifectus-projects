<?php

namespace App\Filament\Resources\AnimalResource\RelationManagers;

use App\Enums\AdminVerificationStatus;
use App\Enums\HandoverStatus;
use App\Enums\OwnerDecisionStatus;
use Filament\Forms;
use Filament\Forms\Form;
use Filament\Resources\RelationManagers\RelationManager;
use Filament\Tables;
use Filament\Tables\Table;

class AdoptionApplicationsRelationManager extends RelationManager
{
    protected static string $relationship = 'adoptionApplications';

    public function form(Form $form): Form
    {
        return $form
            ->schema([
                Forms\Components\Select::make('adopter_id')
                    ->relationship('adopter', 'name')
                    ->required()
                    ->searchable()
                    ->placeholder('Pilih adopter'),
                Forms\Components\Textarea::make('reason_for_adoption')
                    ->required()
                    ->columnSpanFull()
                    ->label('Alasan Adopsi')
                    ->placeholder('Mengalami...'),
                Forms\Components\Textarea::make('living_environment')
                    ->required()
                    ->columnSpanFull()
                    ->label('Lingkungan Hidup')
                    ->placeholder('Mengalami...'),
                Forms\Components\TextInput::make('experience_level')
                    ->maxLength(100)
                    ->label('Pengalaman'),
            ]);
    }

    public function table(Table $table): Table
    {
        return $table
            ->recordTitleAttribute('id')
            ->columns([
                Tables\Columns\TextColumn::make('adopter.name')
                    ->label('Adopter')
                    ->searchable(),
                Tables\Columns\TextColumn::make('admin_verification_status')
                    ->label('Verifikasi Admin')
                    ->badge()
                    ->color(function (AdminVerificationStatus $state): string {
                        return match ($state->value) {
                            'verified' => 'success',
                            'pending' => 'warning',
                            'rejected' => 'danger',
                            default => 'gray',
                        };
                    }),
                Tables\Columns\TextColumn::make('owner_decision_status')
                    ->label('Keputusan Pemilik')
                    ->badge()
                    ->color(function (OwnerDecisionStatus $state): string {
                        return match ($state->value) {
                            'approved' => 'success',
                            'rejected' => 'danger',
                            'pending' => 'warning',
                            default => 'gray',
                        };
                    }),
                Tables\Columns\TextColumn::make('handover_status')
                    ->label('Status Handover')
                    ->badge()
                    ->color(function (HandoverStatus $state): string {
                        return match ($state->value) {
                            'completed' => 'success',
                            default => 'gray',
                        };
                    }),
                Tables\Columns\TextColumn::make('created_at')
                    ->dateTime()
                    ->sortable()
                    ->label('Dibuat'),
            ])
            ->filters([])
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
