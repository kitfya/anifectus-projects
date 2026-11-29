<?php

namespace App\Filament\Resources\UserResource\RelationManagers;

use Filament\Forms;
use Filament\Forms\Form;
use Filament\Resources\RelationManagers\RelationManager;
use Filament\Tables;
use Filament\Tables\Table;

class VerificationRelationManager extends RelationManager
{
    protected static string $relationship = 'verification';

    public function form(Form $form): Form
    {
        return $form
            ->schema([
                Forms\Components\TextInput::make('document_type')
                    ->required()
                    ->maxLength(50)
                    ->label('Jenis Dokumen'),
                Forms\Components\FileUpload::make('file_path')
                    ->directory('verification-documents')
                    ->acceptedFileTypes(['application/pdf', 'image/jpeg', 'image/png'])
                    ->maxSize(5120)
                    ->required()
                    ->placeholder('Unggah bukti verifikasi'),
                Forms\Components\DateTimePicker::make('uploaded_at')
                    ->required()
                    ->default(now())
                    ->label('Tanggal Unggah'),
            ]);
    }

    public function table(Table $table): Table
    {
        return $table
            ->recordTitleAttribute('file_path')
            ->columns([
                Tables\Columns\TextColumn::make('document_type')
                    ->label('Jenis Dokumen')
                    ->searchable(),
                Tables\Columns\TextColumn::make('file_path')
                    ->label('Path File')
                    ->searchable()
                    ->hidden(),
                Tables\Columns\TextColumn::make('uploaded_at')
                    ->dateTime()
                    ->sortable()
                    ->label('Tanggal Unggah'),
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
