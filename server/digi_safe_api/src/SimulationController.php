<?php
declare(strict_types=1);

final class SimulationController
{
    public static function create(): never
    {
        $me = Auth::require();
        $in = Request::json();
        $scenarios = Content::all()['scenarios'];

        $uuid = Validate::uuid($in['clientUuid'] ?? null);
        $scenarioId = $in['scenarioId'] ?? null;
        if (!is_string($scenarioId) || !isset($scenarios[$scenarioId])) {
            throw new HttpException(422, 'Data tidak valid', ['scenarioId' => 'Skenario tidak dikenal']);
        }
        $stepOptions = $scenarios[$scenarioId]['options'];
        $steps = count($stepOptions);

        $score = Validate::int($in['score'] ?? null, 'score', 0, 100);
        $safe = Validate::int($in['safe'] ?? null, 'safe', 0, $steps);
        $fair = Validate::int($in['fair'] ?? null, 'fair', 0, $steps);
        $risky = Validate::int($in['risky'] ?? null, 'risky', 0, $steps);
        if ($safe + $fair + $risky !== $steps) {
            throw new HttpException(422, 'Data tidak valid', ['safe' => "Jumlah aman + cukup + berisiko harus $steps"]);
        }
        $takenAtMs = Validate::takenAtMs($in['takenAtMs'] ?? null);

        $choices = $in['choices'] ?? null;
        if (!is_array($choices) || !array_is_list($choices) || count($choices) !== $steps) {
            throw new HttpException(422, 'Data tidak valid', ['choices' => "Harus berisi $steps pilihan"]);
        }
        foreach ($choices as $i => $c) {
            Validate::int($c, 'choices', 0, $stepOptions[$i] - 1);
        }

        $existing = self::findByUuid($me['id'], $uuid);
        if ($existing !== null) {
            Response::send(200, 'Sudah tersimpan', ['attempt' => self::load($me['id'], $existing)]);
        }

        try {
            $id = Database::transaction(function (PDO $pdo) use ($me, $uuid, $scenarioId, $score, $safe, $fair, $risky, $takenAtMs, $choices): int {
                $pdo->prepare(
                    'INSERT INTO simulation_attempts
                       (user_id, client_uuid, scenario_id, score, safe_count, fair_count, risky_count, taken_at_ms)
                     VALUES (?, ?, ?, ?, ?, ?, ?, ?)'
                )->execute([$me['id'], $uuid, $scenarioId, $score, $safe, $fair, $risky, $takenAtMs]);
                $attemptId = (int) $pdo->lastInsertId();
                $ins = $pdo->prepare('INSERT INTO simulation_attempt_choices (attempt_id, step_no, choice_index) VALUES (?, ?, ?)');
                foreach ($choices as $step => $choice) {
                    $ins->execute([$attemptId, $step, $choice]);
                }
                return $attemptId;
            });
        } catch (PDOException $e) {
            if (Database::isDuplicate($e) && ($again = self::findByUuid($me['id'], $uuid)) !== null) {
                Response::send(200, 'Sudah tersimpan', ['attempt' => self::load($me['id'], $again)]);
            }
            throw $e;
        }
        Response::send(201, 'Hasil simulasi tersimpan', ['attempt' => self::load($me['id'], $id)]);
    }

    public static function list(): never
    {
        $me = Auth::require();
        $st = Database::pdo()->prepare(
            'SELECT id FROM simulation_attempts WHERE user_id = ? ORDER BY taken_at_ms DESC, id DESC LIMIT 500'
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
        $attempt = self::load($me['id'], (int) $id);
        if ($attempt === null) {
            throw new HttpException(404, 'Riwayat tidak ditemukan');
        }
        Response::send(200, 'OK', ['attempt' => $attempt]);
    }

    private static function findByUuid(int $userId, string $uuid): ?int
    {
        $st = Database::pdo()->prepare('SELECT id FROM simulation_attempts WHERE user_id = ? AND client_uuid = ?');
        $st->execute([$userId, $uuid]);
        $id = $st->fetchColumn();
        return $id === false ? null : (int) $id;
    }

    private static function load(int $userId, ?int $id): ?array
    {
        if ($id === null || $id <= 0) {
            return null;
        }
        $pdo = Database::pdo();
        $st = $pdo->prepare(
            'SELECT id, client_uuid, scenario_id, score, safe_count, fair_count, risky_count, taken_at_ms
               FROM simulation_attempts WHERE id = ? AND user_id = ?'
        );
        $st->execute([$id, $userId]);
        $r = $st->fetch();
        if (!$r) {
            return null;
        }
        $cs = $pdo->prepare('SELECT choice_index FROM simulation_attempt_choices WHERE attempt_id = ? ORDER BY step_no');
        $cs->execute([$id]);
        return [
            'id'         => (int) $r['id'],
            'clientUuid' => (string) $r['client_uuid'],
            'scenarioId' => (string) $r['scenario_id'],
            'score'      => (int) $r['score'],
            'safe'       => (int) $r['safe_count'],
            'fair'       => (int) $r['fair_count'],
            'risky'      => (int) $r['risky_count'],
            'takenAtMs'  => (int) $r['taken_at_ms'],
            'choices'    => array_map('intval', $cs->fetchAll(PDO::FETCH_COLUMN)),
        ];
    }
}
