<?php

namespace App\Services;

use App\Models\Animal;
use Illuminate\Support\Collection;
use Illuminate\Support\Facades\Http;
use Illuminate\Support\Facades\Log;
use Throwable;

class OllamaService
{
    /**
     * @param  array<string, mixed>  $preferences
     * @param  Collection<int, Animal>  $animals
     */
    public function recommendationInsight(array $preferences, Collection $animals): ?string
    {
        if (! config('services.ollama.enabled')) {
            return null;
        }

        $url = rtrim((string) config('services.ollama.url'), '/');
        $model = (string) config('services.ollama.model');

        if ($url === '' || $model === '') {
            return null;
        }

        try {
            $response = Http::timeout((int) config('services.ollama.timeout', 20))
                ->acceptJson()
                ->post($url.'/api/chat', [
                    'model' => $model,
                    'stream' => false,
                    'messages' => [
                        [
                            'role' => 'system',
                            'content' => 'Kamu asisten adopsi hewan Anifectus. Jawab maksimal 2 kalimat bahasa Indonesia yang ramah, tanpa markdown, tanpa daftar.',
                        ],
                        [
                            'role' => 'user',
                            'content' => $this->prompt($preferences, $animals),
                        ],
                    ],
                    'options' => [
                        'temperature' => 0.2,
                        'num_predict' => 100,
                    ],
                ]);

            if ($response->failed()) {
                Log::warning('Ollama SPK insight failed.', ['status' => $response->status()]);

                return null;
            }

            $content = str_replace(['\\n', "\n", "\r"], ' ', (string) ($response->json('message.content') ?? ''));
            $content = trim(preg_replace('/\s+/', ' ', $content) ?? '');

            return $content !== '' ? $content : null;
        } catch (Throwable $exception) {
            Log::warning('Ollama SPK insight failed.', ['message' => $exception->getMessage()]);

            return null;
        }
    }

    /**
     * @param  array<string, mixed>  $preferences
     * @param  Collection<int, Animal>  $animals
     */
    private function prompt(array $preferences, Collection $animals): string
    {
        $criteria = collect($preferences)
            ->filter(fn (mixed $value): bool => $value !== null && $value !== '')
            ->map(fn (mixed $value, string $key): string => $key.': '.json_encode($value))
            ->implode(', ');

        $candidates = $animals
            ->take(3)
            ->map(fn (Animal $animal): string => sprintf(
                '- %s (%s, %s, %d bulan, ukuran %s, aktivitas %s, %s), skor %s',
                $animal->name,
                $animal->species,
                $animal->breed,
                $animal->age_months,
                $animal->size_category->value,
                $animal->activity_level->value,
                $animal->location_city,
                $animal->score,
            ))
            ->implode("\n");

        return "Preferensi adopter: {$criteria}.\nKandidat hewan:\n{$candidates}\n\n"
            .'Tulis 2 kalimat: alasan kandidat teratas cocok dan satu saran praktis. Jangan mengarang data di luar daftar.';
    }
}
