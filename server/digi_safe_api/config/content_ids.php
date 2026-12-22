<?php
// DIHASILKAN OTOMATIS dari kode aplikasi ZIP 11 (LearningContent, QuizContent, SimulationContent).
// Jangan ubah manual. Jika konten aplikasi berubah, daftar ini harus dibuat ulang.
declare(strict_types=1);

return [
    'materials' => [
        'phishing_1' => 'phishing',
        'phishing_2' => 'phishing',
        'phishing_3' => 'phishing',
        'akun_1' => 'akun',
        'akun_2' => 'akun',
        'akun_3' => 'akun',
        'data_1' => 'data',
        'data_2' => 'data',
        'data_3' => 'data',
        'password_1' => 'password',
        'password_2' => 'password',
        'password_3' => 'password',
        'penipuan_1' => 'penipuan',
        'penipuan_2' => 'penipuan',
        'penipuan_3' => 'penipuan',
    ],
    // kuis: id kuis (sama dengan id kategori materi) => daftar id soal berurutan; tiap soal punya 4 pilihan
    'quizzes' => [
        'phishing' => ['phishing_q1', 'phishing_q2', 'phishing_q3', 'phishing_q4'],
        'akun' => ['akun_q1', 'akun_q2', 'akun_q3', 'akun_q4'],
        'data' => ['data_q1', 'data_q2', 'data_q3', 'data_q4'],
        'password' => ['password_q1', 'password_q2', 'password_q3', 'password_q4'],
        'penipuan' => ['penipuan_q1', 'penipuan_q2', 'penipuan_q3', 'penipuan_q4'],
    ],
    // skenario simulasi: id => jumlah pilihan pada tiap tahap (urut)
    'scenarios' => [
        'phishing_sms' => ['category' => 'phishing', 'options' => [3, 3, 3]],
        'phishing_email' => ['category' => 'phishing', 'options' => [3, 3, 3]],
        'otp_login' => ['category' => 'otp', 'options' => [3, 3, 3]],
        'otp_call' => ['category' => 'otp', 'options' => [3, 3, 3]],
        'wifi_cafe' => ['category' => 'wifi', 'options' => [3, 3, 3]],
        'wifi_portal' => ['category' => 'wifi', 'options' => [3, 3, 3]],
        'palsu_teman' => ['category' => 'palsu', 'options' => [3, 3, 3]],
        'palsu_penjual' => ['category' => 'palsu', 'options' => [3, 3, 3]],
        'data_sosmed' => ['category' => 'data', 'options' => [3, 3, 3]],
        'data_ktp' => ['category' => 'data', 'options' => [3, 3, 3]],
    ],
];
