-- ============================================================
-- 00a - REFERENSI: tabel users (hanya jika Anda memulai dari database kosong)
-- Dibuat mengikuti kolom yang dipakai kode API (AuthController.php):
-- id, nama, email (UNIQUE), password (hash), created_at.
-- Di proyek asli, tabel users sudah dibuat lebih dulu secara manual.
-- Jalankan SEBELUM 01_buat_tabel.sql. Aman diulang (IF NOT EXISTS).
-- ============================================================
CREATE DATABASE IF NOT EXISTS digi_safe CHARACTER SET utf8mb4;
USE digi_safe;

CREATE TABLE IF NOT EXISTS users (
  id         INT NOT NULL AUTO_INCREMENT,
  nama       VARCHAR(100) NOT NULL,
  email      VARCHAR(150) NOT NULL,
  password   VARCHAR(255) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
