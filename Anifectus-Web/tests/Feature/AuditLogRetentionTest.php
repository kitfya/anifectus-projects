<?php

use App\Models\AuditLog;
use Illuminate\Foundation\Testing\RefreshDatabase;

uses(RefreshDatabase::class);

it('prunes audit logs older than twelve months', function () {
    $old = AuditLog::factory()->create();
    $old->forceFill(['created_at' => now()->subMonths(13)])->saveQuietly();

    $recent = AuditLog::factory()->create();
    $recent->forceFill(['created_at' => now()->subMonths(11)])->saveQuietly();

    $this->artisan('audit:prune')->assertSuccessful();

    expect(AuditLog::find($old->id))->toBeNull()
        ->and(AuditLog::find($recent->id))->not->toBeNull();
});
