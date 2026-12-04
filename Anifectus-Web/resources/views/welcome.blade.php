<!DOCTYPE html>
<html lang="{{ str_replace('_', '-', app()->getLocale()) }}" class="scroll-smooth">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Anifectus — Temukan Sahabat Barumu</title>
    <meta name="description" content="Anifectus menghubungkan calon adopter dengan anabul yang tepat lewat rekomendasi pintar, verifikasi aman, dan komunikasi langsung dengan pemilik.">
    @vite(['resources/css/app.css', 'resources/js/app.js'])
</head>
<body class="bg-[#FFF8F5] font-sans text-[#1C1917] antialiased">
    <header class="sticky top-0 z-50 border-b border-[#FFDBCA]/60 bg-[#FFF8F5]/90 backdrop-blur">
        <nav class="mx-auto flex max-w-7xl items-center justify-between gap-4 px-6 py-4">
            <a href="/" class="flex items-center gap-3">
                <img src="/images/anifectus-logo.png" alt="Logo Anifectus" class="h-11 w-11 rounded-full ring-1 ring-[#FFDBCA]">
                <span class="text-xl font-bold tracking-tight">Anifectus</span>
            </a>

            <div class="hidden items-center gap-8 text-sm font-medium text-[#635D5C] md:flex">
                <a href="#fitur" class="transition hover:text-[#F97316]">Fitur</a>
                <a href="#cara-kerja" class="transition hover:text-[#F97316]">Cara Kerja</a>
                <a href="#tentang" class="transition hover:text-[#F97316]">Tentang</a>
            </div>

            <a href="/admin" class="rounded-full bg-[#F97316] px-5 py-2.5 text-sm font-semibold text-white shadow-sm shadow-[#F97316]/20 transition hover:bg-[#EA580C]">
                Masuk Panel Admin
            </a>
        </nav>
    </header>

    <main>
        <section class="relative overflow-hidden">
<div class="pointer-events-none absolute -right-24 -top-24 h-96 w-96 rounded-full bg-gradient-to-tr from-[#FFDBCA]/80 via-[#F97316]/20 to-[#FCF2EB]/80 blur-3xl"></div>
<div class="pointer-events-none absolute -bottom-32 -left-24 h-80 w-80 rounded-full bg-gradient-to-br from-[#FCF2EB]/90 via-[#FFF8F5]/60 to-[#F97316]/30 blur-3xl"></div>

            <div class="mx-auto grid max-w-7xl items-center gap-14 px-6 py-20 lg:grid-cols-2 lg:py-28">
                <div>
                    <span class="inline-flex items-center gap-2 rounded-full border border-[#FFDBCA] bg-white px-4 py-1.5 text-xs font-semibold text-[#F97316]">
                        <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18Zm0-13.5v4.5m0 3h.008v.008H12V15Z" />
                        </svg>
                        Platform Adopsi Hewan
                    </span>

                    <h1 class="mt-6 text-4xl font-bold leading-[1.1] tracking-tight sm:text-5xl lg:text-6xl">
                        Temukan <span class="text-[#F97316]">Sahabat Baru</span> untuk Selamanya
                    </h1>

                    <p class="mt-5 max-w-xl text-base leading-relaxed text-[#635D5C] sm:text-lg">
                        Anifectus mempertemukan calon adopter dengan anabul yang tepat lewat rekomendasi pintar, verifikasi adopsi yang aman, dan komunikasi langsung dengan pemilik.
                    </p>

                    <div class="mt-8 flex flex-wrap gap-3">
                        <a href="/admin" class="inline-flex items-center gap-2 rounded-full bg-[#F97316] px-7 py-4 text-lg font-bold text-white shadow-lg shadow-[#F97316]/25 ring-2 ring-[#FFDBCA] transition hover:bg-[#EA580C] hover:scale-105">
                            Masuk Panel Admin
                            <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M13.5 4.5 21 12m0 0-7.5 7.5M21 12H3" />
                            </svg>
                        </a>
                        <a href="#fitur" class="inline-flex items-center gap-2 rounded-full border border-[#FFDBCA] bg-[#FCF2EB] px-6 py-3 text-sm font-semibold text-[#F97316] transition hover:bg-[#FFDBCA]/40">
                            Pelajari Fitur
                        </a>
                    </div>

                    <dl class="mt-10 grid max-w-md grid-cols-3 gap-4">
                        <div class="rounded-2xl bg-white p-4 text-center shadow-sm shadow-[#F97316]/5">
                            <dt class="text-lg font-bold text-[#F97316]">100%</dt>
                            <dd class="mt-1 text-xs text-[#635D5C]">Gratis</dd>
                        </div>
                        <div class="rounded-2xl bg-white p-4 text-center shadow-sm shadow-[#F97316]/5">
                            <dt class="text-lg font-bold text-[#F97316]">Aman</dt>
                            <dd class="mt-1 text-xs text-[#635D5C]">Terverifikasi</dd>
                        </div>
                        <div class="rounded-2xl bg-white p-4 text-center shadow-sm shadow-[#F97316]/5">
                            <dt class="text-lg font-bold text-[#F97316]">Real-time</dt>
                            <dd class="mt-1 text-xs text-[#635D5C]">Chat Langsung</dd>
                        </div>
                    </dl>
                </div>

                <div class="relative mx-auto w-full max-w-md">
                    <div class="absolute inset-0 -rotate-3 rounded-[2.5rem] bg-[#FCF2EB]"></div>
<div class="relative rounded-[2.5rem] border border-[#FFDBCA] bg-white p-8 shadow-2xl shadow-[#F97316]/10 sm:p-10">
                            <img src="/images/anifectus-logo.png" alt="Logo Anifectus" class="mx-auto h-52 w-52 rounded-full border-4 border-[#FFDBCA] shadow-md sm:h-60 sm:w-60" aria-label="Logo Anifectus">


                        <div class="mt-8 rounded-2xl bg-[#FFF8F5] p-4">
                            <div class="flex items-center justify-between gap-3">
                                <div>
                                    <p class="text-sm font-semibold">Rekomendasi Pintar</p>
                                    <p class="text-xs text-[#635D5C]">Sesuai gaya hidupmu</p>
                                </div>
                                <span class="shrink-0 rounded-full bg-[#F97316] px-3 py-1 text-xs font-bold text-white">92% Cocok</span>
                            </div>
                            <div class="mt-3 h-2 w-full overflow-hidden rounded-full bg-[#FFDBCA]">
                                <div class="h-2 w-[92%] rounded-full bg-[#F97316]"></div>
                            </div>
                        </div>

                        <div class="mt-4 flex items-center gap-3 rounded-2xl border border-[#FFDBCA] p-4">
                            <span class="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-[#FCF2EB] text-[#F97316]">
                                <svg class="h-5 w-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                                    <path stroke-linecap="round" stroke-linejoin="round" d="m4.5 12.75 6 6 9-13.5" />
                                </svg>
                            </span>
                            <div>
                                <p class="text-sm font-semibold">Adopsi Terverifikasi</p>
                                <p class="text-xs text-[#635D5C]">Aman untuk adopter dan hewan</p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </section>

        <section id="fitur" class="border-y border-[#FFDBCA]/60 bg-white">
            <div class="mx-auto max-w-7xl px-6 py-20">
                <div class="max-w-2xl">
                    <span class="text-xs font-semibold uppercase tracking-[0.2em] text-[#F97316]">Fitur Utama</span>
                    <h2 class="mt-3 text-3xl font-bold tracking-tight sm:text-4xl">Semua yang dibutuhkan untuk adopsi yang bertanggung jawab</h2>
                    <p class="mt-4 text-base leading-relaxed text-[#635D5C]">
                        Dari pencarian hingga serah terima, setiap langkah dirancang agar adopter dan pemilik anabul merasa aman.
                    </p>
                </div>

                <div class="mt-12 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
                    <article class="rounded-3xl border border-[#FFDBCA]/70 bg-[#FFF8F5] p-6 transition hover:-translate-y-1 hover:shadow-lg hover:shadow-[#F97316]/10">
                        <span class="flex h-12 w-12 items-center justify-center rounded-2xl bg-[#F97316] text-white">
                            <svg class="h-6 w-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M12 3v2.25m6.364.386-1.591 1.591M21 12h-2.25m-.386 6.364-1.591-1.591M12 18.75V21m-4.773-4.227-1.591 1.591M5.25 12H3m4.227-4.773L5.636 5.636M15.75 12a3.75 3.75 0 1 1-7.5 0 3.75 3.75 0 0 1 7.5 0Z" />
                            </svg>
                        </span>
                        <h3 class="mt-5 text-lg font-bold">Rekomendasi Pintar</h3>
                        <p class="mt-2 text-sm leading-relaxed text-[#635D5C]">Sistem pendukung keputusan mencocokkan anabul dengan lingkungan dan gaya hidupmu.</p>
                    </article>

                    <article class="rounded-3xl border border-[#FFDBCA]/70 bg-[#FFF8F5] p-6 transition hover:-translate-y-1 hover:shadow-lg hover:shadow-[#F97316]/10">
                        <span class="flex h-12 w-12 items-center justify-center rounded-2xl bg-[#F97316] text-white">
                            <svg class="h-6 w-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M9 12.75 11.25 15 15 9.75m-3-7.036A11.96 11.96 0 0 1 3.6 6c-.6 3.6.6 9.6 8.4 13.5 7.8-3.9 9-9.9 8.4-13.5A11.96 11.96 0 0 1 12 2.714Z" />
                            </svg>
                        </span>
                        <h3 class="mt-5 text-lg font-bold">Verifikasi Aman</h3>
                        <p class="mt-2 text-sm leading-relaxed text-[#635D5C]">Dokumen adopter dan data hewan diperiksa admin sebelum proses adopsi berjalan.</p>
                    </article>

                    <article class="rounded-3xl border border-[#FFDBCA]/70 bg-[#FFF8F5] p-6 transition hover:-translate-y-1 hover:shadow-lg hover:shadow-[#F97316]/10">
                        <span class="flex h-12 w-12 items-center justify-center rounded-2xl bg-[#F97316] text-white">
                            <svg class="h-6 w-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M8.625 12a.375.375 0 1 1-.75 0 .375.375 0 0 1 .75 0Zm0 0H8.25m4.125 0a.375.375 0 1 1-.75 0 .375.375 0 0 1 .75 0Zm0 0H12m4.125 0a.375.375 0 1 1-.75 0 .375.375 0 0 1 .75 0Zm0 0h-.375M21 12c0 4.556-4.03 8.25-9 8.25a9.76 9.76 0 0 1-2.555-.337A5.972 5.972 0 0 1 5.41 20.97a5.969 5.969 0 0 1-.474-.065 4.48 4.48 0 0 0 .978-2.025c.09-.457-.133-.901-.467-1.226C3.93 16.178 3 14.189 3 12c0-4.556 4.03-8.25 9-8.25s9 3.694 9 8.25Z" />
                            </svg>
                        </span>
                        <h3 class="mt-5 text-lg font-bold">Chat Real-time</h3>
                        <p class="mt-2 text-sm leading-relaxed text-[#635D5C]">Diskusikan kebutuhan anabul langsung dengan pemilik tanpa berpindah aplikasi.</p>
                    </article>

                    <article class="rounded-3xl border border-[#FFDBCA]/70 bg-[#FFF8F5] p-6 transition hover:-translate-y-1 hover:shadow-lg hover:shadow-[#F97316]/10">
                        <span class="flex h-12 w-12 items-center justify-center rounded-2xl bg-[#F97316] text-white">
                            <svg class="h-6 w-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M9 12h3.75M9 15h3.75M9 18h3.75m3 .75H18a2.25 2.25 0 0 0 2.25-2.25V6.108c0-1.135-.845-2.098-1.976-2.192a48.424 48.424 0 0 0-1.123-.08m-5.801 0c-.065.21-.1.433-.1.664 0 .414.336.75.75.75h4.5a.75.75 0 0 0 .75-.75 2.25 2.25 0 0 0-.1-.664m-5.8 0A2.251 2.251 0 0 1 13.5 2.25H15c1.012 0 1.867.668 2.15 1.586m-5.8 0c-.376.023-.75.05-1.124.08C9.095 4.01 8.25 4.973 8.25 6.108V8.25m0 0H4.875c-.621 0-1.125.504-1.125 1.125v11.25c0 .621.504 1.125 1.125 1.125h9.75c.621 0 1.125-.504 1.125-1.125V9.375c0-.621-.504-1.125-1.125-1.125H8.25ZM6.75 12h.008v.008H6.75V12Zm0 3h.008v.008H6.75V15Zm0 3h.008v.008H6.75V18Z" />
                            </svg>
                        </span>
                        <h3 class="mt-5 text-lg font-bold">Adopsi Transparan</h3>
                        <p class="mt-2 text-sm leading-relaxed text-[#635D5C]">Pantau status pengajuan, keputusan pemilik, vaksinasi, hingga serah terima.</p>
                    </article>
                </div>
            </div>
        </section>

        <section id="cara-kerja" class="mx-auto max-w-7xl px-6 py-20">
            <div class="max-w-2xl">
                <span class="text-xs font-semibold uppercase tracking-[0.2em] text-[#F97316]">Cara Kerja</span>
                <h2 class="mt-3 text-3xl font-bold tracking-tight sm:text-4xl">Tiga langkah menuju rumah baru</h2>
            </div>

            <ol class="mt-12 grid gap-8 md:grid-cols-3">
                <li class="relative rounded-3xl bg-white p-8 shadow-sm shadow-[#F97316]/5">
                    <span class="flex h-11 w-11 items-center justify-center rounded-full bg-[#F97316] text-base font-bold text-white">1</span>
                    <h3 class="mt-5 text-lg font-bold">Temukan Anabul</h3>
                    <p class="mt-2 text-sm leading-relaxed text-[#635D5C]">Jelajahi katalog atau isi kuis preferensi untuk mendapatkan rekomendasi yang paling cocok.</p>
                </li>
                <li class="relative rounded-3xl bg-white p-8 shadow-sm shadow-[#F97316]/5">
                    <span class="flex h-11 w-11 items-center justify-center rounded-full bg-[#F97316] text-base font-bold text-white">2</span>
                    <h3 class="mt-5 text-lg font-bold">Ajukan Adopsi</h3>
                    <p class="mt-2 text-sm leading-relaxed text-[#635D5C]">Kirim pengajuan, lengkapi dokumen, dan diskusikan kebutuhan anabul dengan pemilik.</p>
                </li>
                <li class="relative rounded-3xl bg-white p-8 shadow-sm shadow-[#F97316]/5">
                    <span class="flex h-11 w-11 items-center justify-center rounded-full bg-[#F97316] text-base font-bold text-white">3</span>
                    <h3 class="mt-5 text-lg font-bold">Bawa Pulang</h3>
                    <p class="mt-2 text-sm leading-relaxed text-[#635D5C]">Setelah disetujui dan serah terima selesai, mulailah perjalanan baru bersama sahabatmu.</p>
                </li>
            </ol>
        </section>

        <section id="tentang" class="px-6 pb-20">
            <div class="mx-auto max-w-7xl overflow-hidden rounded-[2.5rem] bg-[#F97316] px-8 py-14 text-center text-white sm:px-16">
                <h2 class="mx-auto max-w-2xl text-3xl font-bold tracking-tight sm:text-4xl">Siap menemukan sahabat barumu?</h2>
                <p class="mx-auto mt-4 max-w-xl text-sm leading-relaxed text-white/90 sm:text-base">
                    Bergabunglah dengan Anifectus dan berikan rumah penuh kasih untuk anabul yang menunggu.
                </p>
                <a href="/admin" class="mt-8 inline-flex items-center gap-2 rounded-full bg-white px-7 py-4 text-lg font-bold text-[#F97316] shadow-lg shadow-black/10 ring-2 ring-[#FFDBCA] transition hover:bg-[#FFF8F5] hover:scale-105">
                    Masuk ke Anifectus
                    <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M13.5 4.5 21 12m0 0-7.5 7.5M21 12H3" />
                    </svg>
                </a>
            </div>
        </section>
    </main>

    <footer class="border-t border-[#FFDBCA]/60 bg-[#FFF8F5]">
        <div class="mx-auto flex max-w-7xl flex-col items-center justify-between gap-4 px-6 py-8 text-sm text-[#635D5C] sm:flex-row">
            <div class="flex items-center gap-3">
                <img src="/images/anifectus-logo.png" alt="Logo Anifectus" class="h-8 w-8 rounded-full ring-1 ring-[#FFDBCA]">
                <span class="font-semibold text-[#1C1917]">Anifectus</span>
            </div>
            <p>&copy; {{ date('Y') }} Anifectus. Menghubungkan anabul dengan rumah penuh kasih.</p>
        </div>
    </footer>
</body>
</html>
