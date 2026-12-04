<?php

namespace App\Filament\Widgets;

use App\Models\Animal;
use Filament\Widgets\BarChartWidget;

class TopFavoritedAnimalsWidget extends BarChartWidget
{
    protected static ?string $heading = 'Top Favorit Hewan';

    protected static ?int $sort = 2;

    protected function getData(): array
    {
        $topAnimals = Animal::select('name')
            ->withCount('favorites')
            ->orderByDesc('favorites_count')
            ->limit(5)
            ->get();

        return [
            'datasets' => [
                [
                    'label' => 'Jumlah Favorit',
                    'data' => $topAnimals->pluck('favorites_count')->toArray(),
                    'backgroundColor' => '#F97316',
                ],
            ],
            'labels' => $topAnimals->pluck('name')->toArray(),
        ];
    }
}
