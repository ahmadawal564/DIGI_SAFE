-- ============================================================
-- 05 - LIHAT CATATAN LOGIN GAGAL (hanya membaca) - berguna saat menguji
-- ============================================================
USE digi_safe;
SELECT email, ip, attempted_at, TIMESTAMPDIFF(SECOND, attempted_at, UTC_TIMESTAMP()) AS detik_lalu
  FROM login_attempts ORDER BY attempted_at DESC;
SELECT email, ip, COUNT(*) AS gagal_dalam_15_menit
  FROM login_attempts
 WHERE attempted_at >= UTC_TIMESTAMP() - INTERVAL 900 SECOND
 GROUP BY email, ip;
-- Untuk MENGULANG uji dari nol (menghapus catatan percobaan saja, bukan akun):
-- DELETE FROM login_attempts;
