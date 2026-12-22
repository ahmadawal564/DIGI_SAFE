<?php
declare(strict_types=1);

final class ProfileController
{
    /** Angka yang dibutuhkan statistik Profil dan InsightLogic.badges() di aplikasi. */
    public static function summary(): never
    {
        $me = Auth::require();
        $pdo = Database::pdo();
        $content = Content::all();

        $st = $pdo->prepare('SELECT material_id FROM material_progress WHERE user_id = ?');
        $st->execute([$me['id']]);
        $materialsDone = count(array_filter($st->fetchAll(PDO::FETCH_COLUMN), fn($id) => isset($content['materials'][$id])));

        $st = $pdo->prepare('SELECT COUNT(DISTINCT quiz_id), MAX(score), COUNT(*) FROM quiz_attempts WHERE user_id = ?');
        $st->execute([$me['id']]);
        [$quizzesDone, $bestQuiz, $quizAttempts] = $st->fetch(PDO::FETCH_NUM);

        $st = $pdo->prepare('SELECT COUNT(DISTINCT scenario_id), MAX(score), COUNT(*) FROM simulation_attempts WHERE user_id = ?');
        $st->execute([$me['id']]);
        [$simsDone, $bestSim, $simAttempts] = $st->fetch(PDO::FETCH_NUM);

        Response::send(200, 'OK', [
            'user'                 => ['id' => $me['id'], 'name' => $me['name'], 'email' => $me['email']],
            'materialsCompleted'   => $materialsDone,
            'materialsTotal'       => count($content['materials']),
            'quizzesDone'          => (int) $quizzesDone,
            'bestQuizScore'        => $bestQuiz === null ? null : (int) $bestQuiz,
            'quizAttempts'         => (int) $quizAttempts,
            'simulationsDone'      => (int) $simsDone,
            'bestSimulationScore'  => $bestSim === null ? null : (int) $bestSim,
            'simulationAttempts'   => (int) $simAttempts,
        ]);
    }
}
