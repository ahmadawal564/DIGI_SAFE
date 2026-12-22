-- ============================================================
-- 04 - TABEL CATATAN LOGIN GAGAL (untuk batas percobaan login) - ZIP 12C-1
-- Tabel users dan 6 tabel ZIP 12A TIDAK diubah. Aman dijalankan ulang.
-- Yang disimpan: email yang dicoba, alamat IP, dan waktu, HANYA untuk login yang GAGAL.
-- Kata sandi tidak pernah disimpan. Baris lebih tua dari 15 menit dihapus otomatis oleh API.
-- ============================================================
USE digi_safe;

CREATE TABLE IF NOT EXISTS login_attempts (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  email        VARCHAR(150) NOT NULL,
  ip           VARCHAR(45)  NOT NULL,
  attempted_at DATETIME     NOT NULL,   -- waktu UTC
  PRIMARY KEY (id),
  KEY idx_email_ip_time (email, ip, attempted_at),
  KEY idx_ip_time (ip, attempted_at),
  KEY idx_time (attempted_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Hasil: harus tampil 8 tabel (users + 6 tabel 12A + login_attempts)
SHOW TABLES;
