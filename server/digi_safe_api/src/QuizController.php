<?php
declare(strict_types=1);

final class QuizController
{
    public static function create(): never
    {
        $me = Auth::require();
        $in = Request::json();
        $quizzes = Content::all()['quizzes'];

        $uuid = Validate::uuid($in['clientUuid'] ?? null);
        $quizId = $in['quizId'] ?? null;
        if (!is_string($quizId) || !isset($quizzes[$quizId])) {
            throw new HttpException(422, 'Data tidak valid', ['quizId' => 'Kuis tidak dikenal']);
        }
        $questionIds = $quizzes[$quizId];
        $total = count($questionIds);

        $score = Validate::int($in['score'] ?? null, 'score', 0, 100);
        $correct = Validate::int($in['correct'] ?? null, 'correct', 0, $total);
        if (Validate::int($in['total'] ?? null, 'total', 0, 255) !== $total) {
            throw new HttpException(422, 'Data tidak valid', ['total' => "Kuis ini berisi $total soal"]);
        }
        $takenAtMs = Validate::takenAtMs($in['takenAtMs'] ?? null);

        $answers = $in['answers'] ?? null;
        if (!is_array($answers) || !array_is_list($answers) || count($answers) !== $total) {
            throw new HttpException(422, 'Data tidak valid', ['answers' => "Harus berisi $total jawaban"]);
        }
        $rows = [];
        $answered = 0;
        foreach ($answers as $pos => $a) {
            if (!is_array($a) || ($a['questionId'] ?? null) !== $questionIds[$pos]) {
                throw new HttpException(422, 'Data tidak valid', ['answers' => 'ID soal atau urutan soal tidak sesuai']);
            }
            $sel = $a['selectedIndex'] ?? null;
            if ($sel !== null) {
                $sel = Validate::int($sel, 'answers', 0, 3);
                $answered++;
            }
            $rows[] = [$pos, $questionIds[$pos], $sel];
        }
        if ($correct > $answered) {
            throw new HttpException(422, 'Data tidak valid', ['correct' => 'Jumlah benar melebihi jumlah soal yang dijawab']);
        }

        $pdo = Database::pdo();
        $existing = self::findByUuid($me['id'], $uuid);
        if ($existing !== null) {
            Response::send(200, 'Sudah tersimpan', ['attempt' => self::load($me['id'], $existing)]);
        }

        try {
            $id = Database::transaction(function (PDO $pdo) use ($me, $uuid, $quizId, $score, $correct, $total, $takenAtMs, $rows): int {
                $pdo->prepare(
                    'INSERT INTO quiz_attempts (user_id, client_uuid, quiz_id, score, correct, total, taken_at_ms)
                     VALUES (?, ?, ?, ?, ?, ?, ?)'
                )->execute([$me['id'], $uuid, $quizId, $score, $correct, $total, $takenAtMs]);
                $attemptId = (int) $pdo->lastInsertId();
                $ins = $pdo->prepare(
                    'INSERT INTO quiz_attempt_answers (attempt_id, position, question_id, selected_index) VALUES (?, ?, ?, ?)'
                );
                foreach ($rows as [$pos, $qid, $sel]) {
                    $ins->execute([$attemptId, $pos, $qid, $sel]);
                }
                return $attemptId;
            });
        } catch (PDOException $e) {
            // Dua pengiriman yang sama bersamaan: yang kedua dianggap sudah tersimpan
            if (Database::isDuplicate($e) && ($again = self::findByUuid($me['id'], $uuid)) !== null) {
                Response::send(200, 'Sudah tersimpan', ['attempt' => self::load($me['id'], $again)]);
            }
            throw $e;
        }
        Response::send(201, 'Hasil kuis tersimpan', ['attempt' => self::load($me['id'], $id)]);
    }

    public static function list(): never
    {
        $me = Auth::require();
        $pdo = Database::pdo();
        $st = $pdo->prepare(
            'SELECT id FROM quiz_attempts WHERE user_id = ? ORDER BY taken_at_ms DESC, id DESC LIMIT 500'
        );
        $st->execute([$me['id']]);
        $items = [];
        foreach ($st->fetchAll(PDO::FETCH_COLUMN) as $id) {
            $items[] = self::load($me['id'], (int) $id);
        }
        Response::send(200, 'OK', ['attempts' => $items]);
    }

    public static function show(string $id): never
    {
        $me = Auth::require();
        $attempt = self::load($me['id'], (int) $id);   // hanya milik akun ini
        if ($attempt === null) {
            throw new HttpException(404, 'Riwayat tidak ditemukan');
        }
        Response::send(200, 'OK', ['attempt' => $attempt]);
    }

    public static function summary(): never
    {
        $me = Auth::require();
        $pdo = Database::pdo();
        $st = $pdo->prepare(
            'SELECT a.quiz_id,
                    COUNT(*)      AS attempts,
                    MAX(a.score)  AS best_score,
                    (SELECT b.score FROM quiz_attempts b
                      WHERE b.user_id = a.user_id AND b.quiz_id = a.quiz_id
                      ORDER BY b.taken_at_ms DESC, b.id DESC LIMIT 1) AS last_score
               FROM quiz_attempts a WHERE a.user_id = ? GROUP BY a.user_id, a.quiz_id ORDER BY a.quiz_id'
        );
        $st->execute([$me['id']]);
        $out = [];
        foreach ($st->fetchAll() as $r) {
            $out[] = [
                'quizId'    => (string) $r['quiz_id'],
                'attempts'  => (int) $r['attempts'],
                'bestScore' => (int) $r['best_score'],
                'lastScore' => (int) $r['last_score'],
            ];
        }
        Response::send(200, 'OK', ['quizzes' => $out]);
    }

    private static function findByUuid(int $userId, string $uuid): ?int
    {
        $st = Database::pdo()->prepare('SELECT id FROM quiz_attempts WHERE user_id = ? AND client_uuid = ?');
        $st->execute([$userId, $uuid]);
        $id = $st->fetchColumn();
        return $id === false ? null : (int) $id;
    }

    /** Satu pengerjaan lengkap dengan jawabannya; null jika tidak ada atau bukan milik $userId. */
    private static function load(int $userId, ?int $id): ?array
    {
        if ($id === null || $id <= 0) {
            return null;
        }
        $pdo = Database::pdo();
        $st = $pdo->prepare(
            'SELECT id, client_uuid, quiz_id, score, correct, total, taken_at_ms
               FROM quiz_attempts WHERE id = ? AND user_id = ?'
        );
        $st->execute([$id, $userId]);
        $r = $st->fetch();
        if (!$r) {
            return null;
        }
        $as = $pdo->prepare('SELECT question_id, selected_index FROM quiz_attempt_answers WHERE attempt_id = ? ORDER BY position');
        $as->execute([$id]);
        $answers = array_map(fn($a) => [
            'questionId'    => (string) $a['question_id'],
            'selectedIndex' => $a['selected_index'] === null ? null : (int) $a['selected_index'],
        ], $as->fetchAll());
        return [
            'id'         => (int) $r['id'],
            'clientUuid' => (string) $r['client_uuid'],
            'quizId'     => (string) $r['quiz_id'],
            'score'      => (int) $r['score'],
            'correct'    => (int) $r['correct'],
            'total'      => (int) $r['total'],
            'takenAtMs'  => (int) $r['taken_at_ms'],
            'answers'    => $answers,
        ];
    }
}
