<?php
// ================================================================
// PENGATURAN DIGI SAFE API  (edit file ini, lalu simpan)
// File ini berisi kata sandi database. JANGAN dikirim ke GitHub atau orang lain.
// ================================================================
declare(strict_types=1);

return [
    'db' => [
        'host' => '127.0.0.1',
        'port' => 3306,
        'name' => 'digi_safe',
        'user' => 'digi_safe_app',
        // Ganti dengan kata sandi yang SAMA dengan yang Anda tulis di 02_buat_akun_database.sql
        'pass' => 'GANTI_DENGAN_KATA_SANDI_ANDA',
    ],
    // Masa berlaku token login (hari). Server yang memeriksanya, bukan aplikasi.
    'token_days' => 30,
    // true = pesan kesalahan teknis ikut ditampilkan (hanya untuk belajar/uji di laptop sendiri)
    'debug' => false,
];
