<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Reset Kata Sandi - Anifectus</title>
    <style>
        body { font-family: system-ui, sans-serif; background: #FFF8F5; color: #292524; display: flex; min-height: 100vh; align-items: center; justify-content: center; margin: 0; }
        .card { background: #fff; padding: 32px; border-radius: 16px; box-shadow: 0 10px 30px rgba(0,0,0,.08); width: 100%; max-width: 420px; }
        h1 { color: #F97316; font-size: 24px; margin-top: 0; }
        label { display: block; font-size: 14px; font-weight: 600; margin: 14px 0 6px; }
        input { width: 100%; box-sizing: border-box; padding: 10px 12px; border: 1px solid #e7e5e4; border-radius: 10px; font-size: 14px; }
        button { width: 100%; margin-top: 20px; padding: 12px; border: 0; border-radius: 10px; background: #F97316; color: #fff; font-weight: 700; font-size: 15px; cursor: pointer; }
        .error { background: #fef2f2; color: #b91c1c; padding: 10px 12px; border-radius: 10px; font-size: 13px; }
        .status { background: #f0fdf4; color: #15803d; padding: 10px 12px; border-radius: 10px; font-size: 13px; }
        p.hint { color: #78716c; font-size: 13px; }
    </style>
</head>
<body>
<div class="card">
    <h1>Reset Kata Sandi</h1>
    <p class="hint">Masukkan kata sandi baru untuk akun Anifectus Anda.</p>

    @if ($errors->any())
        <div class="error">{{ $errors->first() }}</div>
    @endif

    @if (session('status'))
        <div class="status">{{ session('status') }}</div>
    @endif

    <form method="POST" action="{{ route('password.update') }}">
        @csrf
        <input type="hidden" name="token" value="{{ $token }}">

        <label for="email">Email</label>
        <input id="email" type="email" name="email" value="{{ old('email', $email) }}" required readonly>

        <label for="password">Kata Sandi Baru</label>
        <input id="password" type="password" name="password" minlength="8" required autofocus>

        <label for="password_confirmation">Ulangi Kata Sandi Baru</label>
        <input id="password_confirmation" type="password" name="password_confirmation" minlength="8" required>

        <button type="submit">Simpan Kata Sandi Baru</button>
    </form>
</div>
</body>
</html>
