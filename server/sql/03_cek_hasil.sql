-- ============================================================
-- 03 - CEK HASIL (hanya membaca)
-- ============================================================
USE digi_safe;

-- Semua relasi (foreign key) yang menuju users / tabel percobaan
SELECT TABLE_NAME, COLUMN_NAME, REFERENCED_TABLE_NAME, REFERENCED_COLUMN_NAME, CONSTRAINT_NAME
  FROM information_schema.KEY_COLUMN_USAGE
 WHERE TABLE_SCHEMA = 'digi_safe' AND REFERENCED_TABLE_NAME IS NOT NULL
 ORDER BY TABLE_NAME;

-- Mesin semua tabel (semua harus InnoDB)
SELECT TABLE_NAME, ENGINE FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'digi_safe' ORDER BY TABLE_NAME;

-- Isi tabel (kosong di awal, kecuali users)
SELECT 'users' AS tabel, COUNT(*) AS baris FROM users
UNION ALL SELECT 'auth_tokens', COUNT(*) FROM auth_tokens
UNION ALL SELECT 'material_progress', COUNT(*) FROM material_progress
UNION ALL SELECT 'quiz_attempts', COUNT(*) FROM quiz_attempts
UNION ALL SELECT 'quiz_attempt_answers', COUNT(*) FROM quiz_attempt_answers
UNION ALL SELECT 'simulation_attempts', COUNT(*) FROM simulation_attempts
UNION ALL SELECT 'simulation_attempt_choices', COUNT(*) FROM simulation_attempt_choices;
