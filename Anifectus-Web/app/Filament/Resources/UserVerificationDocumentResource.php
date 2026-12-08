<?php

namespace App\Filament\Resources;

use App\Filament\Resources\UserVerificationDocumentResource\Pages;
use App\Models\UserVerificationDocument;
use Filament\Forms;
use Filament\Forms\Form;
use Filament\Resources\Resource;
use Filament\Tables;
use Filament\Tables\Table;

class UserVerificationDocumentResource extends Resource
{
    protected static ?string $model = UserVerificationDocument::class;

    protected static ?string $navigationIcon = 'heroicon-o-identification';

    protected static ?string $navigationGroup = 'Pengguna';

    protected static ?string $navigationLabel = 'Verifikasi Dokumen';

    protected static ?string $modelLabel = 'Verifikasi Dokumen';

    protected static ?string $pluralModelLabel = 'Verifikasi Dokumen';

    protected static ?int $navigationSort = 2;

    public static function form(Form $form): Form
    {
        return $form
            ->schema([
                Forms\Components\Select::make('user_id')
                    ->relationship('user', 'name')
                    ->required(),
                Forms\Components\TextInput::make('document_type')
                    ->required()
                    ->maxLength(50),
                Forms\Components\FileUpload::make('file_path')
                    ->directory('verification-documents')
                    ->acceptedFileTypes(['application/pdf', 'image/jpeg', 'image/png'])
                    ->maxSize(5120)
                    ->required(),
                Forms\Components\DateTimePicker::make('uploaded_at')
                    ->required()
                    ->default(now()),
            ]);
    }

    public static function table(Table $table): Table
    {
        return $table
            ->columns([
                Tables\Columns\TextColumn::make('user.name')
                    ->numeric()
                    ->sortable(),
                Tables\Columns\TextColumn::make('document_type')
                    ->searchable(),
                Tables\Columns\TextColumn::make('file_path')
                    ->searchable(),
                Tables\Columns\TextColumn::make('uploaded_at')
                    ->dateTime()
                    ->sortable(),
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
            'index' => Pages\ListUserVerificationDocuments::route('/'),
            'create' => Pages\CreateUserVerificationDocument::route('/create'),
            'edit' => Pages\EditUserVerificationDocument::route('/{record}/edit'),
        ];
    }
}
