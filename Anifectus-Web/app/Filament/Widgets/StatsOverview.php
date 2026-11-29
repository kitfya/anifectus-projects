<?php

namespace App\Filament\Widgets;

use App\Models\AdoptionApplication;
use App\Models\Animal;
use App\Models\User;
use Filament\Widgets\StatsOverviewWidget as BaseWidget;
use Filament\Widgets\StatsOverviewWidget\Stat;

class StatsOverview extends BaseWidget
{
    protected function getStats(): array
    {
        return [
            Stat::make('Users', User::count())
                ->label('Total Pengguna')
                ->description('Daftar terdaftar di platform')
                ->icon('heroicon-m-users')
                ->color('primary'),
            Stat::make('Animals', Animal::count())
                ->label('Total Hewan')
                ->description('Daftar hewan di platform')
                ->icon('heroicon-m-heart')
                ->color('secondary'),
            Stat::make('Available', Animal::where('adoption_status', 'available')->count())
                ->label('Tersedia')
                ->description('Hewan siap adopsi')
                ->icon('heroicon-m-sparkles')
                ->color('success'),
            Stat::make('Pending', AdoptionApplication::where('admin_verification_status', 'pending')->count())
                ->label('Menunggu')
                ->description('Permohonan pending verifikasi')
                ->icon('heroicon-m-clock')
                ->color('warning'),
        ];
    }
}
