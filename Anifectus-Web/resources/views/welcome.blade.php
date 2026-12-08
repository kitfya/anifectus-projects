<!DOCTYPE html>
<html lang="id" class="scroll-smooth">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Anifectus — Adopsi Hewan dengan Rekomendasi Cerdas</title>
    <meta name="description" content="Temukan anabul yang paling cocok lewat SPK, berdiskusi di forum pecinta hewan, dan adopsi dengan aman. Unduh aplikasi Anifectus.">
    <meta property="og:title" content="Anifectus — Adopsi Hewan dengan Rekomendasi Cerdas">
    <meta property="og:description" content="SPK, forum komunitas, dan adopsi terverifikasi dalam satu aplikasi.">
    <meta property="og:type" content="website">
    <meta property="og:image" content="{{ asset('images/anifectus-logo.png') }}">
    @fonts(['inter', 'inter-tight'])
    @vite(['resources/css/app.css', 'resources/js/app.js'])
</head>
<body class="bg-cream font-inter text-body antialiased">
    <a href="#konten" class="sr-only focus:not-sr-only focus:absolute focus:left-4 focus:top-4 focus:z-[60] focus:rounded-full focus:bg-paper-white focus:px-4 focus:py-2 focus:text-sm focus:text-ink focus:shadow-lift">
        Lewati ke konten
    </a>

    <header class="sticky top-0 z-50 border-b border-line/60 bg-paper-white/90 backdrop-blur">
        <nav class="mx-auto flex h-16 max-w-[1200px] items-center justify-between gap-4 px-6" aria-label="Navigasi utama">
            <a href="/" class="flex items-center gap-2.5" aria-label="Anifectus, kembali ke beranda">
                <img src="{{ asset('images/anifectus-logo.png') }}" alt="" class="h-9 w-9 rounded-full ring-1 ring-line/60">
                <span class="font-inter-tight text-[19px] tracking-[-0.03em] text-ink">Anifectus</span>
            </a>

            <div class="hidden items-center gap-7 text-sm text-muted md:flex">
                <a href="#fitur" class="transition hover:text-orange">Fitur</a>
                <a href="#cara-kerja" class="transition hover:text-orange">Cara kerja</a>
                <a href="#forum" class="transition hover:text-orange">Forum</a>
                <a href="#unduh" class="transition hover:text-orange">Unduh</a>
            </div>

            <div class="flex items-center gap-3">
                <a href="/admin" class="hidden text-sm font-medium text-muted transition hover:text-orange sm:inline">Masuk</a>
                <a href="#unduh" class="inline-flex items-center gap-2 rounded-full bg-orange px-4 py-2 text-sm font-medium text-white shadow-[0_6px_18px_rgba(249,115,22,0.25)] transition hover:bg-orange-deep focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-orange">
                    <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M12 3v12m0 0 4.5-4.5M12 15l-4.5-4.5M4.5 20.25h15" />
                    </svg>
                    Unduh
                </a>
            </div>
        </nav>
    </header>

    <main id="konten">
        <section class="relative overflow-hidden px-6 pb-16 pt-20 sm:pt-24">
            <div class="pointer-events-none absolute left-1/2 top-0 -z-10 h-[420px] w-[720px] -translate-x-1/2 rounded-full bg-peach/30 blur-3xl"></div>

            <div class="mx-auto max-w-[820px] text-center">
                <span class="inline-flex items-center gap-2 rounded-full bg-peach-soft px-3.5 py-1.5 text-xs text-ink shadow-lift">
                    <svg class="h-3.5 w-3.5 text-orange" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M12 3v2.25m6.364.386-1.591 1.591M21 12h-2.25m-.386 6.364-1.591-1.591M12 18.75V21m-4.773-4.227-1.591 1.591M5.25 12H3m4.227-4.773L5.636 5.636M15.75 12a3.75 3.75 0 1 1-7.5 0 3.75 3.75 0 0 1 7.5 0Z" />
                    </svg>
                    Platform adopsi hewan dengan rekomendasi cerdas
                </span>

                <h1 class="mt-7 text-balance font-inter-tight text-[42px] font-normal leading-[0.95] tracking-[-2.02px] text-ink sm:text-[56px] lg:text-[64px]">
                    Temukan sahabat yang tepat, dengan lebih yakin.
                </h1>

                <p class="mx-auto mt-6 max-w-[580px] text-base leading-[1.38] text-muted sm:text-lg">
                    Anifectus memakai SPK untuk mencocokkan anabul dengan rumah dan gaya hidupmu, lalu menghubungkanmu dengan pemilik lewat forum dan chat yang aman.
                </p>

                <div class="mt-8 flex flex-col items-center justify-center gap-3 sm:flex-row">
                    <a href="#unduh" class="inline-flex items-center gap-2 rounded-full bg-orange px-6 py-3 text-sm font-medium text-white shadow-[0_10px_30px_-8px_rgba(249,115,22,0.35)] transition hover:bg-orange-deep focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-orange">
                        Unduh aplikasi
                        <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M13.5 4.5 21 12m0 0-7.5 7.5M21 12H3" />
                        </svg>
                    </a>
                    <a href="#fitur" class="inline-flex items-center gap-1.5 rounded-full px-4 py-3 text-sm font-medium text-ink transition hover:text-orange focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-orange">
                        Lihat fitur
                        <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
                            <path stroke-linecap="round" stroke-linejoin="round" d="m19.5 8.25-7.5 7.5-7.5-7.5" />
                        </svg>
                    </a>
                </div>
            </div>

            <div class="relative mx-auto mt-16 w-[292px] sm:w-[320px]" aria-hidden="true">
                <div class="absolute inset-0 -z-10 rounded-[64px] bg-peach/30 blur-2xl"></div>
                <div class="rounded-[40px] bg-ink p-[7px] shadow-lift">
                    <div class="overflow-hidden rounded-[34px] bg-cream">
                        <div class="flex items-center justify-between px-5 pt-3 text-[10px] font-medium text-muted">
                            <span>9:41</span>
                            <span class="flex items-center gap-1">
                                <span class="h-1.5 w-1.5 rounded-full bg-muted"></span>
                                <span class="h-1.5 w-1.5 rounded-full bg-muted"></span>
                                <span class="h-1.5 w-1.5 rounded-full bg-muted"></span>
                            </span>
                        </div>

                        <div class="px-4 pb-4 pt-3">
                            <div class="flex items-center justify-between">
                                <div>
                                    <p class="font-inter-tight text-[15px] text-ink">Halo, Rani</p>
                                    <p class="text-[10px] text-muted">Cari anabul yang cocok?</p>
                                </div>
                                <div class="flex h-8 w-8 items-center justify-center rounded-full bg-paper-white text-sm">🐾</div>
                            </div>

                            <div class="mt-3 rounded-[24px] bg-paper-white p-3.5 shadow-[0_1px_2px_rgba(37,36,41,0.06)]">
                                <div class="flex items-center justify-between">
                                    <span class="text-[9px] font-medium uppercase tracking-[0.14em] text-muted">Rekomendasi SPK</span>
                                    <span class="rounded-full bg-success/10 px-2 py-0.5 text-[9px] font-medium text-success">92% cocok</span>
                                </div>

                                <div class="mt-3 flex items-center gap-3">
                                    <div class="flex h-16 w-16 items-center justify-center rounded-[16px] bg-sand text-[34px]">🐈</div>
                                    <div>
                                        <p class="font-inter-tight text-[17px] leading-none text-ink">Mochi</p>
                                        <p class="mt-1.5 text-[10px] text-muted">Domestic Shorthair · 1 th</p>
                                        <p class="mt-1 text-[10px] text-muted">Bandung · Siap diadopsi</p>
                                    </div>
                                </div>

                                <div class="mt-3 h-1.5 overflow-hidden rounded-full bg-line/50">
                                    <div class="h-full w-[92%] rounded-full bg-linear-to-r from-orange/80 via-[#fb923c]/80 to-peach/80"></div>
                                </div>

                                <div class="mt-2.5 flex flex-wrap gap-1.5 text-[9px] text-muted">
                                    <span class="rounded-full bg-sand px-2 py-1">Ramah anak</span>
                                    <span class="rounded-full bg-sand px-2 py-1">Cocok apartemen</span>
                                    <span class="rounded-full bg-sand px-2 py-1">Aktif</span>
                                </div>
                            </div>

                            <div class="mt-3 rounded-[24px] bg-paper-white p-3.5">
                                <div class="flex items-center gap-2">
                                    <div class="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-sand text-[10px]">R</div>
                                    <p class="rounded-[16px] rounded-tl-[4px] bg-sand px-3 py-2 text-[10px] leading-[1.3] text-body">Halo, Mochi masih tersedia?</p>
                                </div>
                                <div class="mt-2 flex justify-end">
                                    <p class="rounded-[16px] rounded-tr-[4px] bg-orange px-3 py-2 text-[10px] leading-[1.3] text-white">Masih! Mau kenalan?</p>
                                </div>
                                <div class="mt-3 flex items-center justify-between rounded-full bg-cream px-3 py-2 text-[10px] text-muted">
                                    <span>Tulis pesan...</span>
                                    <span class="flex h-5 w-5 items-center justify-center rounded-full bg-orange text-white">↑</span>
                                </div>
                            </div>

                            <div class="mx-1 mt-3 flex items-center justify-between rounded-full bg-paper-white px-4 py-2.5 text-[10px] text-muted">
                                <span>Forum: tips merawat anak kucing</span>
                                <span class="text-orange">→</span>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </section>

        <section class="px-6 py-20">
            <div class="mx-auto grid max-w-[1200px] gap-10 lg:grid-cols-2 lg:items-end">
                <p class="max-w-[480px] font-inter-tight text-[24px] font-normal leading-[1.18] tracking-[-0.045em] text-ink">
                    Adopsi bukan sekadar memilih foto. 🌿 Anifectus membantumu memahami kebutuhan anabul dan rumah yang bisa kamu berikan.
                </p>
                <p class="max-w-[480px] text-base leading-[1.38] text-body">
                    Kami percaya keputusan yang baik lahir dari informasi yang cukup. Setiap rekomendasi menjelaskan alasan kecocokan, dan setiap percakapan terjadi di ruang yang aman.
                </p>
            </div>
        </section>

        <section id="fitur" class="px-6 py-20">
            <div class="mx-auto max-w-[1200px]">
                <div class="mx-auto max-w-[640px] text-center">
                    <p class="text-xs font-medium uppercase tracking-[0.2em] text-orange">Fitur utama</p>
                    <h2 class="mt-4 font-inter-tight text-[32px] font-normal leading-[1.05] tracking-[-0.99px] text-ink sm:text-[40px]">Semua yang kamu butuhkan untuk adopsi yang lebih tenang.</h2>
                    <p class="mt-4 text-base leading-[1.38] text-muted">Dari mencari hingga serah terima, setiap langkah dibuat jelas dan manusiawi.</p>
                </div>

                <div class="mt-12 grid gap-4 md:grid-cols-3">
                    <article class="rounded-card bg-paper-white p-6 shadow-[0_1px_2px_rgba(37,36,41,0.04)] transition duration-300 hover:-translate-y-1 hover:shadow-lift">
                        <span class="flex h-12 w-12 items-center justify-center rounded-2xl bg-sand text-orange">
                            <svg class="h-6 w-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" aria-hidden="true">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M10.5 6h9.75M10.5 6a1.5 1.5 0 1 1-3 0m3 0a1.5 1.5 0 1 0-3 0M3.75 6H7.5m3 12h9.75m-9.75 0a1.5 1.5 0 0 1-3 0m3 0a1.5 1.5 0 0 0-3 0m-3.75 0H7.5m5.25-6h6.75m-6.75 0a1.5 1.5 0 0 1-3 0m3 0a1.5 1.5 0 0 0-3 0m-3.75 0h3.75" />
                            </svg>
                        </span>
                        <h3 class="mt-5 font-inter-tight text-[20px] font-normal tracking-[-0.036em] text-ink">Rekomendasi SPK</h3>
                        <p class="mt-2 text-sm leading-[1.5] text-body">Jawab preferensi tentang rumah, waktu, dan aktivitas. Metode SPK menghitung kecocokan, bukan sekadar urutan unggulan.</p>
                    </article>

                    <article class="rounded-card bg-paper-white p-6 shadow-[0_1px_2px_rgba(37,36,41,0.04)] transition duration-300 hover:-translate-y-1 hover:shadow-lift">
                        <span class="flex h-12 w-12 items-center justify-center rounded-2xl bg-sand text-orange">
                            <svg class="h-6 w-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" aria-hidden="true">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M7.5 8.25h9m-9 3H12m-8.25 3.75c0 4.142 3.358 7.5 7.5 7.5h3.75l3.75 2.25v-2.25a7.5 7.5 0 0 0 3.75-6.488V11.25a7.5 7.5 0 0 0-7.5-7.5h-3.75a7.5 7.5 0 0 0-7.5 7.5v3.75Z" />
                            </svg>
                        </span>
                        <h3 class="mt-5 font-inter-tight text-[20px] font-normal tracking-[-0.036em] text-ink">Forum &amp; chat</h3>
                        <p class="mt-2 text-sm leading-[1.5] text-body">Tanya pemilik dan sesama pecinta hewan. Diskusikan perawatan, minta tips, lalu lanjutkan percakapan secara langsung.</p>
                    </article>

                    <article class="rounded-card bg-paper-white p-6 shadow-[0_1px_2px_rgba(37,36,41,0.04)] transition duration-300 hover:-translate-y-1 hover:shadow-lift">
                        <span class="flex h-12 w-12 items-center justify-center rounded-2xl bg-sand text-orange">
                            <svg class="h-6 w-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" aria-hidden="true">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M9 12.75 11.25 15 15 9.75m-3-7.036A11.96 11.96 0 0 1 3.6 6c-.6 3.6.6 9.6 8.4 13.5 7.8-3.9 9-9.9 8.4-13.5A11.96 11.96 0 0 1 12 2.714Z" />
                            </svg>
                        </span>
                        <h3 class="mt-5 font-inter-tight text-[20px] font-normal tracking-[-0.036em] text-ink">Adopsi terverifikasi</h3>
                        <p class="mt-2 text-sm leading-[1.5] text-body">Adopter dan hewan melewati verifikasi admin. Pantau pengajuan, vaksinasi, dan serah terima dalam satu tempat.</p>
                    </article>
                </div>
            </div>
        </section>

        <section id="cara-kerja" class="px-6 py-20">
            <div class="mx-auto max-w-[1200px]">
                <div class="rounded-section bg-paper-white px-6 py-12 shadow-lift sm:px-12 sm:py-16">
                    <div class="mx-auto max-w-[640px] text-center">
                        <p class="text-xs font-medium uppercase tracking-[0.2em] text-orange">Cara kerja</p>
                        <h2 class="mt-4 font-inter-tight text-[32px] font-normal leading-[1.05] tracking-[-0.99px] text-ink sm:text-[40px]">Tiga langkah, tanpa drama.</h2>
                    </div>

                    <ol class="mt-12 grid gap-10 md:grid-cols-3">
                        <li>
                            <span class="font-inter-tight text-[48px] font-normal leading-none tracking-[-0.05em] text-peach">01</span>
                            <h3 class="mt-4 font-inter-tight text-[20px] font-normal tracking-[-0.036em] text-ink">Ceritakan rumahmu</h3>
                            <p class="mt-2 text-sm leading-[1.5] text-body">Isi preferensi singkat: jenis hewan, ukuran, tingkat aktivitas, dan waktu yang bisa kamu luangkan.</p>
                        </li>
                        <li>
                            <span class="font-inter-tight text-[48px] font-normal leading-none tracking-[-0.05em] text-peach">02</span>
                            <h3 class="mt-4 font-inter-tight text-[20px] font-normal tracking-[-0.036em] text-ink">Lihat rekomendasi</h3>
                            <p class="mt-2 text-sm leading-[1.5] text-body">SPK menampilkan anabul yang paling cocok, lengkap dengan skor dan alasan kecocokannya.</p>
                        </li>
                        <li>
                            <span class="font-inter-tight text-[48px] font-normal leading-none tracking-[-0.05em] text-peach">03</span>
                            <h3 class="mt-4 font-inter-tight text-[20px] font-normal tracking-[-0.036em] text-ink">Kenalan dan adopsi</h3>
                            <p class="mt-2 text-sm leading-[1.5] text-body">Chat pemilik, ajukan adopsi, lalu selesaikan serah terima dengan aman.</p>
                        </li>
                    </ol>
                </div>
            </div>
        </section>

        <section id="forum" class="px-6 py-20">
            <div class="mx-auto max-w-[1200px]">
                <div class="grid gap-10 rounded-section bg-sand px-6 py-12 sm:px-12 sm:py-16 lg:grid-cols-2 lg:items-center">
                    <div>
                        <p class="text-xs font-medium uppercase tracking-[0.2em] text-orange">Forum komunitas</p>
                        <h2 class="mt-4 font-inter-tight text-[32px] font-normal leading-[1.05] tracking-[-0.99px] text-ink sm:text-[40px]">Tempat bertanya tanpa takut dihakimi.</h2>
                        <p class="mt-4 max-w-[460px] text-base leading-[1.38] text-body">
                            Forum Anifectus mempertemukan calon adopter, pemilik, dan pecinta hewan. Diskusikan perawatan, bagikan pengalaman, atau cari teman untuk bertanya.
                        </p>

                        <ul class="mt-6 space-y-3 text-sm text-body">
                            <li class="flex items-start gap-2.5">
                                <svg class="mt-0.5 h-4 w-4 shrink-0 text-success" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                                    <path stroke-linecap="round" stroke-linejoin="round" d="m4.5 12.75 6 6 9-13.5" />
                                </svg>
                                Diskusi perawatan dan pengalaman adopsi
                            </li>
                            <li class="flex items-start gap-2.5">
                                <svg class="mt-0.5 h-4 w-4 shrink-0 text-success" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                                    <path stroke-linecap="round" stroke-linejoin="round" d="m4.5 12.75 6 6 9-13.5" />
                                </svg>
                                Chat langsung dengan pemilik anabul
                            </li>
                            <li class="flex items-start gap-2.5">
                                <svg class="mt-0.5 h-4 w-4 shrink-0 text-success" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                                    <path stroke-linecap="round" stroke-linejoin="round" d="m4.5 12.75 6 6 9-13.5" />
                                </svg>
                                Komunitas yang saling menjaga
                            </li>
                        </ul>
                    </div>

                    <div class="rounded-card bg-paper-white p-4 shadow-lift sm:p-5">
                        <div class="flex items-center justify-between border-b border-line/60 pb-3">
                            <div class="flex items-center gap-2.5">
                                <span class="flex h-8 w-8 items-center justify-center rounded-full bg-peach/30 text-sm">🐾</span>
                                <div>
                                    <p class="text-sm font-medium text-ink">Tips merawat anak kucing baru</p>
                                    <p class="text-[11px] text-muted">Forum · 24 balasan</p>
                                </div>
                            </div>
                            <span class="text-xs font-medium text-orange">Ikuti</span>
                        </div>

                        <div class="mt-4 space-y-3">
                            <div class="flex gap-2.5">
                                <span class="flex h-7 w-7 shrink-0 items-center justify-center rounded-full bg-sand text-[10px] font-medium text-ink">D</span>
                                <p class="rounded-2xl rounded-tl-sm bg-sand px-3 py-2 text-xs leading-[1.45] text-body">Anak kucingku baru 3 bulan. Vaksin apa yang wajib dulu, ya?</p>
                            </div>
                            <div class="flex gap-2.5">
                                <span class="flex h-7 w-7 shrink-0 items-center justify-center rounded-full bg-peach/30 text-[10px] font-medium text-orange">S</span>
                                <p class="rounded-2xl rounded-tl-sm bg-sand px-3 py-2 text-xs leading-[1.45] text-body">Mulai dari vaksin inti dulu. Setelah itu baru vaksin tambahan sesuai anjuran dokter hewan.</p>
                            </div>
                            <div class="flex justify-end">
                                <p class="rounded-2xl rounded-tr-sm bg-orange px-3 py-2 text-xs leading-[1.45] text-white">Makasih tipsnya! 🙌</p>
                            </div>
                        </div>

                        <div class="mt-4 flex items-center justify-between rounded-full bg-cream px-4 py-2.5 text-xs text-muted">
                            <span>Tulis balasan...</span>
                            <span class="flex h-6 w-6 items-center justify-center rounded-full bg-orange text-[10px] text-white">↑</span>
                        </div>
                    </div>
                </div>
            </div>
        </section>

        <section class="px-6 py-20">
            <div class="mx-auto max-w-[1200px]">
                <div class="mx-auto max-w-[640px] text-center">
                    <p class="text-xs font-medium uppercase tracking-[0.2em] text-orange">Cerita komunitas</p>
                    <h2 class="mt-4 font-inter-tight text-[32px] font-normal leading-[1.05] tracking-[-0.99px] text-ink sm:text-[40px]">Mereka sudah menemukan sahabatnya.</h2>
                </div>

                <div class="mt-12 grid gap-4 md:grid-cols-3">
                    <figure class="rounded-card bg-paper-white p-6">
                        <div class="flex items-center justify-between">
                            <span class="text-sm tracking-[0.18em] text-orange" aria-label="5 dari 5 bintang">★★★★★</span>
                            <span class="text-xs font-medium text-success">Terverifikasi</span>
                        </div>
                        <blockquote class="mt-4 text-sm leading-[1.5] text-body">“Rekomendasi SPK-nya membantu banget. Aku jadi tahu kucing yang cocok untuk apartemen kecil, bukan cuma yang fotonya lucu.”</blockquote>
                        <figcaption class="mt-5 flex items-center gap-3">
                            <span class="flex h-9 w-9 items-center justify-center rounded-full bg-sand text-xs font-medium text-ink">R</span>
                            <span>
                                <span class="block text-sm font-medium text-ink">Rani</span>
                                <span class="block text-xs text-muted">Adopter kucing</span>
                            </span>
                        </figcaption>
                    </figure>

                    <figure class="rounded-card bg-paper-white p-6">
                        <div class="flex items-center justify-between">
                            <span class="text-sm tracking-[0.18em] text-orange" aria-label="5 dari 5 bintang">★★★★★</span>
                            <span class="text-xs font-medium text-success">Terverifikasi</span>
                        </div>
                        <blockquote class="mt-4 text-sm leading-[1.5] text-body">“Chat dengan pemilik bikin proses tanya-tanya jauh lebih nyaman. Semua pertanyaanku dijawab sebelum aku mengajukan adopsi.”</blockquote>
                        <figcaption class="mt-5 flex items-center gap-3">
                            <span class="flex h-9 w-9 items-center justify-center rounded-full bg-sand text-xs font-medium text-ink">D</span>
                            <span>
                                <span class="block text-sm font-medium text-ink">Dimas</span>
                                <span class="block text-xs text-muted">Adopter anjing</span>
                            </span>
                        </figcaption>
                    </figure>

                    <figure class="rounded-card bg-paper-white p-6">
                        <div class="flex items-center justify-between">
                            <span class="text-sm tracking-[0.18em] text-orange" aria-label="5 dari 5 bintang">★★★★★</span>
                            <span class="text-xs font-medium text-success">Terverifikasi</span>
                        </div>
                        <blockquote class="mt-4 text-sm leading-[1.5] text-body">“Forumnya ramai dan suportif. Aku belajar banyak soal vaksin dan perawatan sebelum membawa pulang anabul.”</blockquote>
                        <figcaption class="mt-5 flex items-center gap-3">
                            <span class="flex h-9 w-9 items-center justify-center rounded-full bg-sand text-xs font-medium text-ink">S</span>
                            <span>
                                <span class="block text-sm font-medium text-ink">Sari</span>
                                <span class="block text-xs text-muted">Pecinta hewan</span>
                            </span>
                        </figcaption>
                    </figure>
                </div>
            </div>
        </section>

        <section id="unduh" class="px-6 pb-20 pt-4">
            <div class="mx-auto max-w-[1200px]">
                <div class="relative overflow-hidden rounded-section bg-paper-white px-6 py-14 shadow-lift sm:px-12 sm:py-20">
                    <div class="pointer-events-none absolute left-1/2 top-0 h-48 w-[520px] -translate-x-1/2 rounded-full bg-peach/30 blur-3xl"></div>

                    <div class="relative mx-auto max-w-[620px] text-center">
                        <img src="{{ asset('images/anifectus-logo.png') }}" alt="Logo Anifectus" class="mx-auto h-16 w-16 rounded-full ring-1 ring-line/60">
                        <h2 class="mt-6 font-inter-tight text-[32px] font-normal leading-[1.05] tracking-[-0.99px] text-ink sm:text-[40px]">Siap menemukan sahabatmu?</h2>
                        <p class="mt-3 text-base leading-[1.38] text-muted">Unduh Anifectus dan mulai dari langkah kecil: mengenal dirimu, lalu mengenal mereka.</p>

                        <div class="mt-8 flex flex-col items-center justify-center gap-3 sm:flex-row">
                            <span class="inline-flex w-full items-center justify-center gap-3 rounded-full bg-ink px-6 py-3 text-left text-white sm:w-auto">
                                <svg class="h-6 w-6" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                                    <path d="M3.6 2.4c-.4.4-.6 1-.6 1.8v15.6c0 .8.2 1.4.6 1.8l.1.1 8.7-8.7v-.2L3.6 2.4Z" />
                                    <path d="m15.2 15.9-2.8-2.8v-.2l2.8-2.8.1.1 3.4 1.9c1 .5 1 1.4 0 2l-3.4 1.9-.1-.1Z" />
                                    <path d="m15.3 15.8-2.9-2.9-8.8 8.8c.4.4 1 .4 1.7 0l10-5.9" />
                                    <path d="M15.3 8.2 5.3 2.3c-.7-.4-1.3-.4-1.7 0l8.8 8.8 2.9-2.9Z" />
                                </svg>
                                <span>
                                    <span class="block text-[10px] uppercase tracking-[0.12em] text-white/70">Segera hadir di</span>
                                    <span class="block text-sm font-medium">Google Play</span>
                                </span>
                            </span>

                            <span class="inline-flex w-full items-center justify-center gap-3 rounded-full bg-ink px-6 py-3 text-left text-white sm:w-auto">
                                <svg class="h-6 w-6" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
                                    <path d="M16.365 1.43c.07 1.08-.33 2.06-1.01 2.84-.72.83-1.87 1.47-2.96 1.39-.13-1.05.38-2.15 1.04-2.9.75-.85 2.02-1.46 2.93-1.33ZM20.5 17.1c-.48 1.1-.71 1.59-1.33 2.56-.86 1.35-2.07 3.03-3.57 3.04-1.33.01-1.67-.87-3.48-.86-1.81.01-2.18.88-3.51.87-1.5-.01-2.64-1.53-3.5-2.88-2.4-3.79-2.65-8.24-1.17-10.6 1.05-1.68 2.71-2.66 4.27-2.66 1.59 0 2.59.88 3.9.88 1.27 0 2.04-.88 3.88-.88 1.39 0 2.86.76 3.9 2.08-3.43 1.88-2.87 6.77.61 8.45Z" />
                                </svg>
                                <span>
                                    <span class="block text-[10px] uppercase tracking-[0.12em] text-white/70">Segera hadir di</span>
                                    <span class="block text-sm font-medium">App Store</span>
                                </span>
                            </span>
                        </div>

                        <p class="mt-4 text-xs text-muted">Gratis. Dibuat untuk adopter dan pecinta hewan di Indonesia.</p>
                    </div>
                </div>
            </div>
        </section>
    </main>

    <footer class="border-t border-line/60 bg-paper-white">
        <div class="mx-auto flex max-w-[1200px] flex-col gap-6 px-6 py-10 sm:flex-row sm:items-center sm:justify-between">
            <div class="flex items-center gap-2.5">
                <img src="{{ asset('images/anifectus-logo.png') }}" alt="" class="h-8 w-8 rounded-full ring-1 ring-line/60">
                <span class="font-inter-tight text-[17px] tracking-[-0.03em] text-ink">Anifectus</span>
            </div>

            <nav class="flex flex-wrap gap-x-5 gap-y-2 text-sm text-muted" aria-label="Navigasi footer">
                <a href="#fitur" class="transition hover:text-orange">Fitur</a>
                <a href="#cara-kerja" class="transition hover:text-orange">Cara kerja</a>
                <a href="#forum" class="transition hover:text-orange">Forum</a>
                <a href="#unduh" class="transition hover:text-orange">Unduh</a>
                <a href="/admin" class="transition hover:text-orange">Masuk admin</a>
            </nav>

            <p class="text-xs text-muted">&copy; {{ date('Y') }} Anifectus. Dibuat dengan hati untuk anabul.</p>
        </div>
    </footer>
</body>
</html>
