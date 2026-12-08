<?php

namespace App\Filament\Resources;

use App\Enums\UserRole;
use App\Enums\VerificationStatus;
use App\Filament\Resources\UserResource\Pages;
use App\Filament\Resources\UserResource\RelationManagers\VerificationRelationManager;
use App\Models\User;
use Filament\Forms;
use Filament\Forms\Form;
use Filament\Resources\Resource;
use Filament\Tables;
use Filament\Tables\Table;

class UserResource extends Resource
{
    protected static ?string $model = User::class;

    protected static ?string $navigationIcon = 'heroicon-o-users';

    protected static ?string $navigationGroup = 'Pengguna';

    protected static ?string $navigationLabel = 'Pengguna';

    protected static ?string $modelLabel = 'Pengguna';

    protected static ?string $pluralModelLabel = 'Pengguna';

    protected static ?int $navigationSort = 1;

    public static function form(Form $form): Form
    {
        return $form
            ->schema([
                Forms\Components\Section::make('Akun Pengguna')
                    ->schema([
                        Forms\Components\TextInput::make('name')
                            ->required()
                            ->maxLength(120),
                        Forms\Components\TextInput::make('email')
                            ->email()
                            ->required()
                            ->maxLength(150)
                            ->unique(ignoreRecord: true),
                        Forms\Components\TextInput::make('password')
                            ->password()
                            ->required(fn (string $operation): bool => $operation === 'create')
                            ->dehydrated(fn (?string $state): bool => filled($state))
                            ->maxLength(255),
                        Forms\Components\TextInput::make('phone')
                            ->tel()
                            ->maxLength(20),
                    ]),
                Forms\Components\Section::make('Peran & Verifikasi')
                    ->schema([
                        Forms\Components\Select::make('role')
                            ->options(UserRole::class)
                            ->required(),
                        Forms\Components\Select::make('verification_status')
                            ->options(VerificationStatus::class)
                            ->required(),
                        Forms\Components\Textarea::make('verification_notes')
                            ->columnSpanFull(),
                    ]),
                Forms\Components\Section::make('Riwayat')
                    ->schema([
                        Forms\Components\DateTimePicker::make('email_verified_at'),
                        Forms\Components\Select::make('verified_by')
                            ->relationship('verifiedBy', 'name'),
                        Forms\Components\DateTimePicker::make('verified_at'),
                    ]),
            ]);
    }

    public static function table(Table $table): Table
    {
        return $table
            ->columns([
                Tables\Columns\TextColumn::make('name')
                    ->searchable(),
                Tables\Columns\TextColumn::make('email')
                    ->searchable(),
                Tables\Columns\TextColumn::make('email_verified_at')
                    ->dateTime()
                    ->sortable(),
                Tables\Columns\TextColumn::make('phone')
                    ->searchable(),
                Tables\Columns\TextColumn::make('role')
                    ->badge()
                    ->color(function (UserRole $state): string {
                        return match ($state->value) {
                            'admin' => 'danger',
                            'pet_owner' => 'primary',
                            'adopter' => 'success',
                            default => 'gray',
                        };
                    }),
                Tables\Columns\IconColumn::make('verification_status')
                    ->boolean(),
                Tables\Columns\TextColumn::make('verified_at')
                    ->dateTime()
                    ->sortable(),
                Tables\Columns\TextColumn::make('verifiedBy.name')
                    ->label('Verified By')
                    ->searchable(),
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
                Tables\Actions\Action::make('verify')
                    ->label('Verifikasi')
                    ->icon('heroicon-o-check-badge')
                    ->color('success')
                    ->visible(fn (User $record): bool => $record->verification_status !== VerificationStatus::Verified)
                    ->requiresConfirmation()
                    ->action(function (User $record): void {
                        $record->update([
                            'verification_status' => VerificationStatus::Verified,
                            'verification_notes' => null,
                            'verified_at' => now(),
                            'verified_by' => auth()->id(),
                        ]);
                    }),
                Tables\Actions\Action::make('rejectVerification')
                    ->label('Tolak Verifikasi')
                    ->icon('heroicon-o-x-circle')
                    ->color('danger')
                    ->visible(fn (User $record): bool => $record->verification_status !== VerificationStatus::Rejected)
                    ->form([
                        Forms\Components\Textarea::make('verification_notes')
                            ->label('Alasan Penolakan')
                            ->required()
                            ->maxLength(1000),
                    ])
                    ->action(function (User $record, array $data): void {
                        $record->update([
                            'verification_status' => VerificationStatus::Rejected,
                            'verification_notes' => $data['verification_notes'],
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
            VerificationRelationManager::class,
        ];
    }

    public static function getPages(): array
    {
        return [
            'index' => Pages\ListUsers::route('/'),
            'create' => Pages\CreateUser::route('/create'),
            'edit' => Pages\EditUser::route('/{record}/edit'),
        ];
    }
}
