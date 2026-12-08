<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>{{ $animal->name }} - Anifectus</title>
    <style>
        body { margin: 0; font-family: 'Plus Jakarta Sans', system-ui, sans-serif; background: #FFF8F5; color: #2B211C; }
        .wrap { max-width: 640px; margin: 0 auto; padding: 24px 16px 48px; }
        .card { background: #FCF2EB; border-radius: 20px; overflow: hidden; }
        .photo { width: 100%; aspect-ratio: 4/3; object-fit: cover; background: #FFDBCA; }
        .body { padding: 20px; }
        h1 { margin: 0 0 4px; font-size: 26px; }
        .meta { color: #7A6A60; font-size: 14px; margin-bottom: 16px; }
        .badge { display: inline-block; padding: 4px 12px; border-radius: 999px; background: #F97316; color: white; font-size: 12px; font-weight: 600; }
        .desc { margin-top: 16px; line-height: 1.6; }
        .cta { display: block; text-align: center; margin-top: 24px; padding: 14px; border-radius: 999px; background: #F97316; color: white; text-decoration: none; font-weight: 700; }
    </style>
</head>
<body>
<div class="wrap">
    <div class="card">
        @if ($animal->photos->isNotEmpty())
            @php
                $photoUrl = $animal->photos->first()->photo_url;
                $photoSrc = str_starts_with($photoUrl, 'http') ? $photoUrl : asset('storage/'.ltrim($photoUrl, '/'));
            @endphp
            <img class="photo" src="{{ $photoSrc }}" alt="Foto {{ $animal->name }}">
        @endif
        <div class="body">
            <span class="badge">{{ $animal->adoption_status->value === 'available' ? 'Siap Diadopsi' : ucfirst($animal->adoption_status->value) }}</span>
            <h1>{{ $animal->name }}</h1>
            <div class="meta">
                {{ $animal->species }} &middot; {{ $animal->breed }} &middot; {{ $animal->gender === \App\Enums\GenderType::Male ? 'Jantan' : 'Betina' }} &middot; {{ $animal->location_city }}
            </div>
            <div class="desc">{{ $animal->description }}</div>
            <div class="meta" style="margin-top:16px;">
                Diunggah oleh {{ $animal->owner?->name ?? 'Pengguna Anifectus' }}
            </div>
        </div>
    </div>
    <a class="cta" href="{{ url('/') }}">Buka Anifectus</a>
</div>
</body>
</html>
