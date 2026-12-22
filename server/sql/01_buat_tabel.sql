-- ============================================================
-- 01 - BUAT 6 TABEL BARU (tabel users TIDAK diubah dan TIDAK dihapus)
-- Jalankan SETELAH 00_periksa_tabel_users.sql menunjukkan ENGINE = InnoDB
-- dan kolom id bertipe int.
-- Aman dijalankan ulang: tabel yang sudah ada tidak dibuat dua kali.
-- ============================================================
USE digi_safe;

-- Sesi login. Yang disimpan hanya hash SHA-256 token, bukan token aslinya.
CREATE TABLE IF NOT EXISTS auth_tokens (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id      INT NOT NULL,
  token_hash   CHAR(64) NOT NULL,
  created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expires_at   DATETIME NOT NULL,
  last_used_at DATETIME NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_token_hash (token_hash),
  KEY idx_tokens_user (user_id),
  KEY idx_tokens_expires (expires_at),
  CONSTRAINT fk_tokens_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Materi yang sudah ditandai selesai (satu baris = satu materi per akun)
CREATE TABLE IF NOT EXISTS material_progress (
  user_id      INT NOT NULL,
  material_id  VARCHAR(30) NOT NULL,
  completed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, material_id),
  CONSTRAINT fk_progress_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Setiap pengerjaan kuis
CREATE TABLE IF NOT EXISTS quiz_attempts (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id     INT NOT NULL,
  client_uuid CHAR(36) NOT NULL,
  quiz_id     VARCHAR(30) NOT NULL,
  score       TINYINT UNSIGNED NOT NULL,
  correct     TINYINT UNSIGNED NOT NULL,
  total       TINYINT UNSIGNED NOT NULL,
  taken_at_ms BIGINT NOT NULL,
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_quiz_user_uuid (user_id, client_uuid),
  KEY idx_quiz_user_time (user_id, taken_at_ms),
  CONSTRAINT fk_quiz_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Jawaban per soal. selected_index NULL = tidak dijawab (di aplikasi: -1)
CREATE TABLE IF NOT EXISTS quiz_attempt_answers (
  attempt_id     BIGINT UNSIGNED NOT NULL,
  position       TINYINT UNSIGNED NOT NULL,
  question_id    VARCHAR(30) NOT NULL,
  selected_index TINYINT UNSIGNED NULL,
  PRIMARY KEY (attempt_id, position),
  UNIQUE KEY uq_answer_question (attempt_id, question_id),
  CONSTRAINT fk_answers_attempt FOREIGN KEY (attempt_id) REFERENCES quiz_attempts (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Setiap simulasi yang selesai
CREATE TABLE IF NOT EXISTS simulation_attempts (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id     INT NOT NULL,
  client_uuid CHAR(36) NOT NULL,
  scenario_id VARCHAR(30) NOT NULL,
  score       TINYINT UNSIGNED NOT NULL,
  safe_count  TINYINT UNSIGNED NOT NULL,
  fair_count  TINYINT UNSIGNED NOT NULL,
  risky_count TINYINT UNSIGNED NOT NULL,
  taken_at_ms BIGINT NOT NULL,
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_sim_user_uuid (user_id, client_uuid),
  KEY idx_sim_user_time (user_id, taken_at_ms),
  CONSTRAINT fk_sim_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Pilihan per tahap simulasi (step_no mulai dari 0)
CREATE TABLE IF NOT EXISTS simulation_attempt_choices (
  attempt_id   BIGINT UNSIGNED NOT NULL,
  step_no      TINYINT UNSIGNED NOT NULL,
  choice_index TINYINT UNSIGNED NOT NULL,
  PRIMARY KEY (attempt_id, step_no),
  CONSTRAINT fk_choices_attempt FOREIGN KEY (attempt_id) REFERENCES simulation_attempts (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Hasil: harus tampil 7 tabel (users + 6 tabel baru)
SHOW TABLES;
