-- ============================================================
-- 02 - BUAT AKUN DATABASE KHUSUS UNTUK API (bukan root)
-- WAJIB: ganti GANTI_DENGAN_KATA_SANDI_ANDA di DUA tempat di bawah dengan
-- kata sandi baru buatan Anda (bukan kata sandi akun DIGI SAFE), lalu tulis
-- kata sandi yang SAMA di config/config.php pada bagian 'pass'.
-- Akun ini hanya boleh membaca/menulis data, tidak boleh membuat/menghapus tabel.
-- ============================================================
CREATE USER IF NOT EXISTS 'digi_safe_app'@'localhost'  IDENTIFIED BY 'GANTI_DENGAN_KATA_SANDI_ANDA';
CREATE USER IF NOT EXISTS 'digi_safe_app'@'127.0.0.1' IDENTIFIED BY 'GANTI_DENGAN_KATA_SANDI_ANDA';

GRANT SELECT, INSERT, UPDATE, DELETE ON digi_safe.* TO 'digi_safe_app'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON digi_safe.* TO 'digi_safe_app'@'127.0.0.1';
FLUSH PRIVILEGES;
