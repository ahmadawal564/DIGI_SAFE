<?php
// DIGI SAFE API - pintu masuk semua permintaan dari aplikasi.
declare(strict_types=1);

foreach (['Core', 'AuthController', 'ProgressController', 'QuizController', 'SimulationController', 'ProfileController', 'RateLimiter'] as $f) {
    require_once __DIR__ . '/src/' . $f . '.php';
}

ini_set('display_errors', '0');
date_default_timezone_set('UTC');
header('X-Content-Type-Options: nosniff');

// Daftar alamat: [metode, pola alamat, fungsi yang dijalankan]
$routes = [
    ['GET',  '#^/health$#',                         fn() => Response::send(200, 'OK', ['service' => 'digi-safe-api', 'version' => 'v1', 'php' => PHP_VERSION])],
    ['GET',  '#^/health/db$#',                      function () {
        Database::pdo()->query('SELECT 1 FROM users LIMIT 1');
        Database::pdo()->query('SELECT 1 FROM login_attempts LIMIT 1'); // ZIP 12C-1
        Response::send(200, 'Database terhubung, tabel users dan login_attempts terbaca');
    }],
    ['POST', '#^/auth/register$#',                  fn() => AuthController::register()],
    ['POST', '#^/auth/login$#',                     fn() => AuthController::login()],
    ['POST', '#^/auth/logout$#',                    fn() => AuthController::logout()],
    ['GET',  '#^/me$#',                             fn() => AuthController::me()],
    ['GET',  '#^/progress/materials$#',             fn() => ProgressController::list()],
    ['PUT',  '#^/progress/materials/([a-z0-9_]{1,40})$#', fn($m) => ProgressController::set($m[1])],
    ['POST', '#^/quiz/attempts$#',                  fn() => QuizController::create()],
    ['GET',  '#^/quiz/attempts$#',                  fn() => QuizController::list()],
    ['GET',  '#^/quiz/attempts/(\d{1,18})$#',       fn($m) => QuizController::show($m[1])],
    ['GET',  '#^/quiz/summary$#',                   fn() => QuizController::summary()],
    ['POST', '#^/simulation/attempts$#',            fn() => SimulationController::create()],
    ['GET',  '#^/simulation/attempts$#',            fn() => SimulationController::list()],
    ['GET',  '#^/simulation/attempts/(\d{1,18})$#', fn($m) => SimulationController::show($m[1])],
    ['GET',  '#^/profile/summary$#',                fn() => ProfileController::summary()],
];

try {
    $path = (string) parse_url($_SERVER['REQUEST_URI'] ?? '/', PHP_URL_PATH);
    if (!preg_match('#/v1(/[^?]*)?$#', $path, $pm)) {
        throw new HttpException(404, 'Alamat tidak ditemukan');
    }
    $route = rtrim($pm[1] ?? '/', '/');
    $route = $route === '' ? '/' : $route;
    $method = $_SERVER['REQUEST_METHOD'] ?? 'GET';

    $pathMatched = false;
    foreach ($routes as [$verb, $pattern, $handler]) {
        if (preg_match($pattern, $route, $m)) {
            $pathMatched = true;
            if ($verb === $method) {
                $handler($m);
            }
        }
    }
    throw new HttpException($pathMatched ? 405 : 404, $pathMatched ? 'Metode tidak diizinkan' : 'Alamat tidak ditemukan');
} catch (HttpException $e) {
    Response::send($e->status, $e->getMessage(), null, $e->errors);
} catch (Throwable $e) {
    error_log('[DIGI SAFE API] ' . get_class($e) . ': ' . $e->getMessage() . ' di ' . $e->getFile() . ':' . $e->getLine());
    $detail = Config::get('debug') ? ['detail' => get_class($e) . ': ' . $e->getMessage()] : [];
    Response::send(500, 'Terjadi kesalahan pada server', null, $detail);
}
