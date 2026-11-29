<?php

namespace App\Models;

use App\Enums\ActivityLevel;
use App\Enums\AdoptionStatus;
use App\Enums\GenderType;
use App\Enums\ModerationStatus;
use App\Enums\SizeCategory;
use App\Observers\AnimalObserver;
use Illuminate\Database\Eloquent\Attributes\Fillable;
use Illuminate\Database\Eloquent\Attributes\ObservedBy;
use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

#[Fillable(['owner_id', 'name', 'species', 'breed', 'age_months', 'gender', 'size_category', 'activity_level', 'health_status', 'vaccination_status', 'sterilization_status', 'temperament', 'description', 'location_city', 'moderation_status', 'moderation_notes', 'adoption_status'])]
#[ObservedBy(AnimalObserver::class)]
class Animal extends Model
{
    use HasFactory;

    /**
     * @return array<string, string>
     */
    protected function casts(): array
    {
        return [
            'gender' => GenderType::class,
            'size_category' => SizeCategory::class,
            'activity_level' => ActivityLevel::class,
            'moderation_status' => ModerationStatus::class,
            'adoption_status' => AdoptionStatus::class,
            'vaccination_status' => 'boolean',
            'sterilization_status' => 'boolean',
            'age_months' => 'integer',
        ];
    }

    public function owner(): BelongsTo
    {
        return $this->belongsTo(User::class, 'owner_id');
    }

    public function photos(): HasMany
    {
        return $this->hasMany(AnimalPhoto::class);
    }

    public function favorites(): HasMany
    {
        return $this->hasMany(Favorite::class);
    }

    public function adoptionApplications(): HasMany
    {
        return $this->hasMany(AdoptionApplication::class);
    }
}
