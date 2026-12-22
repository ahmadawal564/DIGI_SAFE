<?php
declare(strict_types=1);

final class ProgressController
{
    public static function list(): never
    {
        $me = Auth::require();
        $st = Database::pdo()->prepare('SELECT material_id FROM material_progress WHERE user_id = ? ORDER BY material_id');
        $st->execute([$me['id']]);
        $ids = array_values(array_filter(
            $st->fetchAll(PDO::FETCH_COLUMN),
            fn($id) => isset(Content::all()['materials'][$id])
        ));
        Response::send(200, 'OK', ['completed' => $ids]);
    }

    public static function set(string $materialId): never
    {
        $me = Auth::require();
        if (!isset(Content::all()['materials'][$materialId])) {
            throw new HttpException(404, 'Materi tidak dikenal');
        }
        $in = Request::json();
        if (!isset($in['completed']) || !is_bool($in['completed'])) {
            throw new HttpException(422, 'Data tidak valid', ['completed' => 'Harus true atau false']);
        }
        $pdo = Database::pdo();
        if ($in['completed']) {
            $pdo->prepare('INSERT IGNORE INTO material_progress (user_id, material_id) VALUES (?, ?)')
                ->execute([$me['id'], $materialId]);
        } else {
            $pdo->prepare('DELETE FROM material_progress WHERE user_id = ? AND material_id = ?')
                ->execute([$me['id'], $materialId]);
        }
        Response::send(200, 'OK', ['materialId' => $materialId, 'completed' => $in['completed']]);
    }
}
