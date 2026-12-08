<?php

use App\Http\Controllers\PasswordResetController;
use App\Http\Controllers\PublicAnimalController;
use Illuminate\Support\Facades\Route;

Route::get('/', function () {
    return view('welcome');
});

Route::get('/hewan/{animal}', [PublicAnimalController::class, 'show'])->name('animals.public');

Route::get('/reset-password/{token}', [PasswordResetController::class, 'show'])->name('password.reset');
Route::post('/reset-password', [PasswordResetController::class, 'update'])->name('password.update');
