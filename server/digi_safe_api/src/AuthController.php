<?php
declare(strict_types=1);

final class AuthController
{
    /** Hash pembanding agar waktu proses login sama, baik email terdaftar maupun tidak. */
    private const DUMMY_HASH = '$2y$10$Gn4Gfr2KgJa.jQtDYnd4xOLX4kAp9JYUUJAt4ShtqHP86CoRTP3k6';

    public static function register(): never
    {
        $in = Request::json();
        $name = Validate::name($in['name'] ?? null);
        $email = Validate::email($in['email'] ?? null);
        $password = Validate::newPassword($in['password'] ?? null);

        $hash = password_hash($password, PASSWORD_DEFAULT); // bcrypt, kata sandi asli tidak disimpan
        $pdo = Database::pdo();
        try {
            $pdo->prepare('INSERT INTO users (nama, email, password) VALUES (?, ?, ?)')
                ->execute([$name, $email, $hash]);
        } catch (PDOException $e) {
            if (Database::isDuplicate($e)) {
                throw new HttpException(409, 'Email sudah terdaftar', ['email' => 'Email sudah terdaftar']);
            }
            throw $e;
        }
        Response::send(201, 'Pendaftaran berhasil', [
            'user' => ['id' => (int) $pdo->lastInsertId(), 'name' => $name, 'email' => $email],
        ]);
    }

    public static function login(): never
    {
        $in = Request::json();
        $email = Validate::email($in['email'] ?? null);
        $password = is_string($in['password'] ?? null) ? $in['password'] : '';

        // ZIP 12C-1: batas percobaan login. Diperiksa SEBELUM kata sandi dicek.
        $ip = RateLimiter::clientIp();
        RateLimiter::assertAllowed($email, $ip);

        $pdo = Database::pdo();
        $user = false;
        $valid = false;
        if ($password !== '' && mb_strlen($password, 'UTF-8') <= 64) {
            $st = $pdo->prepare('SELECT id, nama, email, password FROM users WHERE email = ?');
            $st->execute([$email]);
            $user = $st->fetch();
            $valid = password_verify($password, $user ? (string) $user['password'] : self::DUMMY_HASH);
        }
        if (!$user || !$valid) {
            RateLimiter::recordFailure($email, $ip);
            // Pesan sama untuk email tidak terdaftar dan kata sandi salah
            throw new HttpException(401, 'Email atau kata sandi salah');
        }
        RateLimiter::clear($email, $ip);

        $userId = (int) $user['id'];
        if (password_needs_rehash((string) $user['password'], PASSWORD_DEFAULT)) {
            $pdo->prepare('UPDATE users SET password = ? WHERE id = ?')
                ->execute([password_hash($password, PASSWORD_DEFAULT), $userId]);
        }

        $token = bin2hex(random_bytes(32));      // 64 karakter hex, dikirim ke aplikasi sekali ini saja
        $days = (int) Config::get('token_days');
        $expiresAt = Database::transaction(function (PDO $pdo) use ($userId, $token, $days): string {
            $pdo->prepare('DELETE FROM auth_tokens WHERE user_id = ? AND expires_at <= UTC_TIMESTAMP()')
                ->execute([$userId]);                               // bersihkan token lama yang kedaluwarsa
            $pdo->prepare(
                'INSERT INTO auth_tokens (user_id, token_hash, expires_at)
                 VALUES (?, ?, UTC_TIMESTAMP() + INTERVAL ' . $days . ' DAY)'
            )->execute([$userId, hash('sha256', $token)]);          // hanya hash yang disimpan
            $st = $pdo->prepare('SELECT expires_at FROM auth_tokens WHERE token_hash = ?');
            $st->execute([hash('sha256', $token)]);
            return (string) $st->fetchColumn();
        });

        Response::send(200, 'Berhasil masuk', [
            'token'     => $token,
            'expiresAt' => str_replace(' ', 'T', $expiresAt) . 'Z',
            'user'      => ['id' => $userId, 'name' => (string) $user['nama'], 'email' => (string) $user['email']],
        ]);
    }

    public static function logout(): never
    {
        $me = Auth::require();
        Database::pdo()->prepare('DELETE FROM auth_tokens WHERE token_hash = ?')->execute([$me['tokenHash']]);
        Response::send(200, 'Berhasil keluar');
    }

    public static function me(): never
    {
        $me = Auth::require();
        Response::send(200, 'OK', ['user' => ['id' => $me['id'], 'name' => $me['name'], 'email' => $me['email']]]);
    }
}
