<?php

namespace App\Console\Commands;

use App\Models\AuditLog;
use Illuminate\Console\Attributes\Description;
use Illuminate\Console\Attributes\Signature;
use Illuminate\Console\Command;

#[Signature('audit:prune {--months=12 : Retention period in months}')]
#[Description('Delete audit logs older than the retention period')]
class PruneAuditLogs extends Command
{
    public function handle(): int
    {
        $months = max(1, (int) $this->option('months'));
        $deleted = AuditLog::where('created_at', '<', now()->subMonths($months))->delete();

        $this->info("Deleted {$deleted} audit logs older than {$months} months.");

        return self::SUCCESS;
    }
}
