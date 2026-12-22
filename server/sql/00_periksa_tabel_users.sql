-- ============================================================
-- 00 - PERIKSA tabel users (hanya MEMBACA, tidak mengubah apa pun)
-- Jalankan di phpMyAdmin: pilih database digi_safe > tab SQL > tempel > Kirim.
-- Jalankan satu per satu bila phpMyAdmin hanya menampilkan hasil terakhir.
-- ============================================================
USE digi_safe;

-- 1) Struktur lengkap tabel users
SHOW CREATE TABLE users;

-- 2) Mesin tabel (HARUS InnoDB agar relasi/foreign key bisa dibuat)
SELECT TABLE_NAME, ENGINE, TABLE_COLLATION
  FROM information_schema.TABLES
 WHERE TABLE_SCHEMA = 'digi_safe' AND TABLE_NAME = 'users';

-- 3) Tipe kolom id (harus: int, bertanda -> "int(11)" atau "int")
SELECT COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_KEY, EXTRA
  FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = 'digi_safe' AND TABLE_NAME = 'users'
 ORDER BY ORDINAL_POSITION;

-- 4) Jumlah akun yang sudah ada
SELECT COUNT(*) AS jumlah_akun FROM users;

-- 5) Versi MySQL/MariaDB
SELECT VERSION() AS versi_database;
