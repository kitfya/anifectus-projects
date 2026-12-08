<?php

namespace App\Http\Controllers;

use App\Enums\ModerationStatus;
use App\Models\Animal;
use Illuminate\View\View;

class PublicAnimalController extends Controller
{
    public function show(Animal $animal): View
    {
        $animal->load(['photos', 'owner:id,name']);

        abort_unless($animal->moderation_status === ModerationStatus::Approved, 404);

        return view('animals.public', ['animal' => $animal]);
    }
}
