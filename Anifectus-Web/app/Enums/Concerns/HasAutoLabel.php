<?php

namespace App\Enums\Concerns;

trait HasAutoLabel
{
    public function getLabel(): string
    {
        return str($this->name)->headline()->toString();
    }
}
