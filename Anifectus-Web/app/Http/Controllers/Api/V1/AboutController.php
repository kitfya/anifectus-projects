<?php

namespace App\Http\Controllers\Api\V1;

use App\Http\Controllers\Controller;
use Illuminate\Http\JsonResponse;

class AboutController extends Controller
{
    public function index(): JsonResponse
    {
        return response()->json([
            'data' => [
                'name' => 'Anifectus',
                'tagline' => 'Platform Adopsi Hewan Terpercaya & Non-Komersial',
                'version' => '1.0.0',
                'description' => 'Anifectus adalah platform digital yang memfasilitasi proses adopsi hewan peliharaan secara aman, terverifikasi, dan transparan antara Pemilik Hewan (Pet Owner) dan Calon Adopter.',
                'principles' => [
                    'non_commercial' => 'Seluruh proses adopsi bersifat murni non-komersial tanpa transaksi jual beli hewan.',
                    'verified_community' => 'Setiap akun diverifikasi oleh admin untuk memastikan keamanan dan kelayakan lingkungan adopsi.',
                    'health_transparency' => 'Memastikan transparansi riwayat medis dan konfirmasi bukti foto vaksinasi sebelum serah terima hewan.',
                    'decision_support' => 'Sistem Pendukung Keputusan (SPK) berbasis pembobotan objektif untuk rekomendasi hewan yang paling sesuai.',
                ],
                'contact' => [
                    'email' => 'support@anifectus.id',
                    'website' => 'https://anifectus.id',
                    'organization' => 'Politeknik Negeri Lampung',
                ],
                'faq' => [
                    [
                        'question' => 'Apakah adopsi di Anifectus dipungut biaya?',
                        'answer' => 'Tidak. Anifectus berkomitmen pada prinsip non-komersial. Dilarang melakukan transaksi jual-beli hewan di dalam platform.',
                    ],
                    [
                        'question' => 'Mengapa akun saya harus diverifikasi?',
                        'answer' => 'Verifikasi identitas diperlukan demi keselamatan hewan dan mencegah penipuan atau penelantaran.',
                    ],
                    [
                        'question' => 'Kapan bukti vaksinasi harus diunggah?',
                        'answer' => 'Pemilik hewan wajib mengunggah bukti vaksinasi setelah permohonan adopsi disetujui, dan dikonfirmasi oleh adopter sebelum serah terima rampung.',
                    ],
                ],
            ],
        ]);
    }
}
