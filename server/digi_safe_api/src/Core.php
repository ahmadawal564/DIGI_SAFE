<?php
declare(strict_types=1);

/** Kesalahan yang sengaja dilempar agar menjadi balasan JSON dengan kode HTTP tertentu. */
final class HttpException extends Exception
{
    /** @param array<string,string> $errors */
    public function __construct(
        public readonly int $status,
        string $message,
        public readonly array $errors = []
    ) {
        parent::__construct($message);
    }
}

final class Config
{
    private static ?array $data = null;

    public static function get(string $key): mixed
    {
        self::$data ??= require __DIR__ . '/../config/config.php';
        return self::$data[$key];
    }
}

final class Content
{
    private static ?array $data = null;

    public static function all(): array
    {
        self::$data ??= require __DIR__ . '/../config/content_ids.php';
        return self::$data;
    }
}

final class Database
{
    private static ?PDO $pdo = null;

    public static function pdo(): PDO
    {
        if (self::$pdo !== null) {
            return self::$pdo;
        }
        $c = Config::get('db');
        $dsn = sprintf('mysql:host=%s;port=%d;dbname=%s;charset=utf8mb4', $c['host'], $c['port'], $c['name']);
        $pdo = new PDO($dsn, $c['user'], $c['pass'], [
            PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            PDO::ATTR_EMULATE_PREPARES   => false,
        ]);
        $pdo->exec("SET time_zone = '+00:00'"); // semua waktu disimpan dalam UTC
        self::$pdo = $pdo;
        return $pdo;
    }

    /** Menjalankan $work di dalam transaksi: semua berhasil, atau semua dibatalkan. */
    public static function transaction(callable $work): mixed
    {
        $pdo = self::pdo();
        $pdo->beginTransaction();
        try {
            $result = $work($pdo);
            $pdo->commit();
            return $result;
        } catch (Throwable $e) {
            if ($pdo->inTransaction()) {
                $pdo->rollBack();
            }
            throw $e;
        }
    }

    public static function isDuplicate(PDOException $e): bool
    {
        return ($e->errorInfo[1] ?? 0) === 1062;
    }
}

final class Response
{
    /** @param mixed $data */
    public static function send(int $status, string $message, mixed $data = null, array $errors = []): never
    {
        http_response_code($status);
        header('Content-Type: application/json; charset=utf-8');
        header('Cache-Control: no-store');
        $body = ['success' => $status < 400, 'message' => $message];
        if ($status < 400) {
            $body['data'] = $data ?? new stdClass();
        } elseif ($errors) {
            $body['errors'] = $errors;
        }
        echo json_encode($body, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES | JSON_PARTIAL_OUTPUT_ON_ERROR);
        exit;
    }
}

final class Request
{
    /** Isi JSON dari aplikasi. Wajib berupa objek JSON. */
    public static function json(): array
    {
        $raw = file_get_contents('php://input', false, null, 0, 65537);
        if ($raw === false || strlen($raw) > 65536) {
            throw new HttpException(413, 'Data terlalu besar');
        }
        if (trim($raw) === '') {
            throw new HttpException(400, 'Isi permintaan kosong');
        }
        $data = json_decode($raw, true);
        if (!is_array($data) || array_is_list($data)) {
            throw new HttpException(400, 'Isi permintaan harus berupa objek JSON');
        }
        return $data;
    }

    public static function bearerToken(): ?string
    {
        $h = $_SERVER['HTTP_AUTHORIZATION'] ?? $_SERVER['REDIRECT_HTTP_AUTHORIZATION'] ?? '';
        if ($h === '' && function_exists('apache_request_headers')) {
            foreach (apache_request_headers() as $k => $v) {
                if (strcasecmp($k, 'Authorization') === 0) {
                    $h = $v;
                }
            }
        }
        if (preg_match('/^Bearer ([a-f0-9]{64})$/', trim($h), $m)) {
            return $m[1];
        }
        return null;
    }
}

/** Aturan input yang sama dengan AuthValidator.kt di aplikasi. Server tetap memeriksa ulang. */
final class Validate
{
    public static function name(mixed $v): string
    {
        $v = is_string($v) ? trim($v) : '';
        $len = mb_strlen($v, 'UTF-8');
        if ($len === 0) {
            throw new HttpException(422, 'Data tidak valid', ['name' => 'Nama wajib diisi']);
        }
        if ($len < 2 || $len > 50 || preg_match('/[\x00-\x1F\x7F]/', $v)) {
            throw new HttpException(422, 'Data tidak valid', ['name' => 'Nama harus 2 sampai 50 karakter']);
        }
        return $v;
    }

    public static function email(mixed $v): string
    {
        $v = is_string($v) ? strtolower(trim($v)) : '';
        if ($v === '') {
            throw new HttpException(422, 'Data tidak valid', ['email' => 'Email wajib diisi']);
        }
        $ok = strlen($v) <= 150
            && !str_contains($v, '..')
            && preg_match('/^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\.[A-Za-z0-9-]+)*\.[A-Za-z]{2,}$/', $v) === 1;
        if (!$ok) {
            throw new HttpException(422, 'Data tidak valid', ['email' => 'Format email tidak valid']);
        }
        return $v;
    }

    public static function newPassword(mixed $v): string
    {
        $v = is_string($v) ? $v : '';
        $len = mb_strlen($v, 'UTF-8');
        if ($len === 0) {
            throw new HttpException(422, 'Data tidak valid', ['password' => 'Kata sandi wajib diisi']);
        }
        if ($len < 8 || $len > 64) {
            throw new HttpException(422, 'Data tidak valid', ['password' => 'Kata sandi harus 8 sampai 64 karakter']);
        }
        if (!preg_match('/\p{L}/u', $v) || !preg_match('/\d/', $v)) {
            throw new HttpException(422, 'Data tidak valid', ['password' => 'Kata sandi harus berisi huruf dan angka']);
        }
        return $v;
    }

    /** Bilangan bulat dalam rentang. Menolak teks, desimal, dan boolean. */
    public static function int(mixed $v, string $field, int $min, int $max): int
    {
        if (!is_int($v) || $v < $min || $v > $max) {
            throw new HttpException(422, 'Data tidak valid', [$field => "Harus bilangan bulat $min sampai $max"]);
        }
        return $v;
    }

    public static function uuid(mixed $v): string
    {
        if (!is_string($v) || !preg_match('/^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$/', $v)) {
            throw new HttpException(422, 'Data tidak valid', ['clientUuid' => 'Harus berupa UUID']);
        }
        return strtolower($v);
    }

    /** Waktu dari aplikasi (milidetik). Tidak boleh sebelum 2020 atau lebih dari 1 hari di masa depan. */
    public static function takenAtMs(mixed $v): int
    {
        $max = (int) (microtime(true) * 1000) + 86_400_000;
        return self::int($v, 'takenAtMs', 1_577_836_800_000, $max);
    }
}

final class Auth
{
    /** @return array{id:int,name:string,email:string,tokenHash:string} */
    public static function require(): array
    {
        $token = Request::bearerToken();
        if ($token === null) {
            throw new HttpException(401, 'Silakan masuk terlebih dahulu');
        }
        $hash = hash('sha256', $token);
        $pdo = Database::pdo();
        $st = $pdo->prepare(
            'SELECT u.id, u.nama, u.email
               FROM auth_tokens t JOIN users u ON u.id = t.user_id
              WHERE t.token_hash = ? AND t.expires_at > UTC_TIMESTAMP()'
        );
        $st->execute([$hash]);
        $row = $st->fetch();
        if (!$row) {
            throw new HttpException(401, 'Sesi berakhir, silakan masuk lagi');
        }
        $pdo->prepare('UPDATE auth_tokens SET last_used_at = UTC_TIMESTAMP() WHERE token_hash = ?')->execute([$hash]);
        return ['id' => (int) $row['id'], 'name' => (string) $row['nama'], 'email' => (string) $row['email'], 'tokenHash' => $hash];
    }
}
