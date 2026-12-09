<?php

namespace App\Providers;

use App\Enums\UserRole;
use App\Models\User;
use Illuminate\Support\Facades\Gate;
use Illuminate\Support\Facades\Vite;
use Illuminate\Support\ServiceProvider;

class AppServiceProvider extends ServiceProvider
{
    /**
     * Register any application services.
     */
    public function register(): void
    {
        //
    }

    /**
     * Bootstrap any application services.
     */
    public function boot(): void
    {
        if (! $this->app->environment(['local', 'testing'])) {
            Vite::useHotFile(storage_path('framework/vite.hot'));
        }

        Gate::before(fn (User $user): ?bool => $user->role === UserRole::Admin ? true : null);
    }
}
