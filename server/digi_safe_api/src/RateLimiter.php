<?php
declare(strict_types=1);

/**
 * Batas percobaan login (ZIP 12C-1).
 *  - Maksimal 5 login GAGAL dalam 15 menit untuk kombinasi email + IP yang sama.
 *  - Maksimal 20 login GAGAL dalam 15 menit dari IP yang sama (semua email).
 * Jika terlampaui, server membalas 429 SEBELUM memeriksa kata sandi, sehingga kata sandi
 * (bahkan yang benar) tidak bisa dicoba selama masa tunggu. Login berhasil menghapus
 * catatan gagal untuk kombinasi email + IP tersebut.
 * Hanya login gagal yang dicatat; baris lebih tua dari 15 menit dihapus.
 */
final class RateLimiter
{
    public const WINDOW_SECONDS = 900;          // 15 menit
    public const MAX_FAILS_PER_EMAIL_IP = 5;
    public const MAX_FAILS_PER_IP = 20;

    /** Alamat IP penghubung. X-Forwarded-For sengaja TIDAK dipercaya (bisa dipalsukan). */
    public static function clientIp(): string
    {
        $ip = (string) ($_SERVER['REMOTE_ADDR'] ?? '');
        return filter_var($ip, FILTER_VALIDATE_IP) !== false ? $ip : '0.0.0.0';
    }

    /** @throws HttpException 429 bila sudah terlalu banyak percobaan gagal */
    public static function assertAllowed(string $email, string $ip): void
    {
        $pdo = Database::pdo();
        $pdo->exec(sprintf(
            'DELETE FROM login_attempts WHERE attempted_at < UTC_TIMESTAMP() - INTERVAL %d SECOND',
            self::WINDOW_SECONDS
        ));

        $wait = max(
            self::waitSeconds('email = ? AND ip = ?', [$email, $ip], self::MAX_FAILS_PER_EMAIL_IP),
            self::waitSeconds('ip = ?', [$ip], self::MAX_FAILS_PER_IP)
        );
        if ($wait > 0) {
            $minutes = (int) ceil($wait / 60);
            header('Retry-After: ' . $wait);
            throw new HttpException(
                429,
                "Terlalu banyak percobaan masuk. Coba lagi dalam $minutes menit.",
                ['retryAfterSeconds' => (string) $wait]
            );
        }
    }

    public static function recordFailure(string $email, string $ip): void
    {
        Database::pdo()
            ->prepare('INSERT INTO login_attempts (email, ip, attempted_at) VALUES (?, ?, UTC_TIMESTAMP())')
            ->execute([$email, $ip]);
    }

    public static function clear(string $email, string $ip): void
    {
        Database::pdo()
            ->prepare('DELETE FROM login_attempts WHERE email = ? AND ip = ?')
            ->execute([$email, $ip]);
    }

    /**
     * Sisa detik masa tunggu untuk satu aturan (0 = boleh). $where hanya berisi teks tetap dari
     * kode ini (bukan masukan pengguna); nilai pengguna selalu lewat tanda tanya (prepared statement).
     *
     * @param list<string> $params
     */
    private static function waitSeconds(string $where, array $params, int $max): int
    {
        $st = Database::pdo()->prepare(sprintf(
            'SELECT COUNT(*) AS c, TIMESTAMPDIFF(SECOND, MIN(attempted_at), UTC_TIMESTAMP()) AS age
               FROM login_attempts
              WHERE %s AND attempted_at >= UTC_TIMESTAMP() - INTERVAL %d SECOND',
            $where,
            self::WINDOW_SECONDS
        ));
        $st->execute($params);
        $row = $st->fetch();
        if ((int) $row['c'] < $max) {
            return 0;
        }
        return max(1, self::WINDOW_SECONDS - (int) $row['age']);
    }
}
