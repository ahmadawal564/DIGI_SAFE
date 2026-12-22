package com.ahmadawalludin.digisafe.data.quiz

/**
 * ISI KUIS (data lokal terstruktur). Kuncinya adalah ID kategori materi.
 * Urutan pilihan jawaban sudah diacak tetap (bukan selalu A).
 */
internal object QuizContent {

    val questionsByCategory: Map<String, List<QuizQuestion>> = mapOf(
        "phishing" to listOf(
            QuizQuestion(
                id = "phishing_q1",
                text = "Kamu menerima SMS: \"Akun Anda akan diblokir hari ini. Verifikasi sekarang lewat tautan ini.\" Apa langkah yang paling tepat?",
                options = listOf(
                    "Tidak menekan tautan, lalu membuka aplikasi atau situs resmi lewat jalur sendiri untuk memeriksa",
                    "Mengisi data di tautan dulu, memeriksanya belakangan",
                    "Membalas SMS untuk menanyakan apakah pesan itu benar",
                    "Menekan tautan secepatnya agar akun tidak diblokir"
                ),
                correctIndex = 0,
                explanation = "Pesan yang mendesak adalah ciri khas phishing. Periksa lewat aplikasi atau situs resmi yang kamu buka sendiri, bukan lewat tautan di pesan."
            ),
            QuizQuestion(
                id = "phishing_q2",
                text = "Manakah yang merupakan tanda umum pesan phishing?",
                options = listOf(
                    "Tidak memuat tautan apa pun",
                    "Mendesak bertindak cepat dan meminta data rahasia atau menyuruh menekan tautan",
                    "Dikirim pada siang hari",
                    "Ditulis dengan bahasa yang sopan"
                ),
                correctIndex = 1,
                explanation = "Phishing biasanya mendesak, mengancam atau menggiurkan, lalu meminta data rahasia atau menyuruh menekan tautan. Bahasa sopan atau waktu pengiriman tidak bisa dijadikan patokan."
            ),
            QuizQuestion(
                id = "phishing_q3",
                text = "Di HP, bagaimana cara melihat alamat tujuan sebuah tautan sebelum membukanya?",
                options = listOf(
                    "Menekan tautan cepat-cepat lalu segera menutupnya",
                    "Membalas pengirim dan menanyakan alamatnya",
                    "Melihat apakah warna tautannya biru",
                    "Menekan dan menahan tautan untuk melihat alamat lengkapnya"
                ),
                correctIndex = 3,
                explanation = "Tekan dan tahan tautan untuk melihat alamat lengkap, lalu periksa apakah nama situsnya benar-benar sama dengan lembaga yang diklaim."
            ),
            QuizQuestion(
                id = "phishing_q4",
                text = "Kamu terlanjur memasukkan kata sandi di situs yang ternyata palsu. Apa langkah pertama yang tepat?",
                options = listOf(
                    "Menunggu beberapa hari untuk melihat apakah ada masalah",
                    "Segera mengganti kata sandi lewat situs atau aplikasi resmi dan mengaktifkan verifikasi dua langkah",
                    "Mengganti nama akun saja",
                    "Hanya menghapus pesan tadi"
                ),
                correctIndex = 1,
                explanation = "Semakin cepat kata sandi diganti, semakin kecil peluang akun disalahgunakan. Ganti juga kata sandi di akun lain yang memakai kata sandi sama."
            )
        ),
        "akun" to listOf(
            QuizQuestion(
                id = "akun_q1",
                text = "Apa fungsi verifikasi dua langkah (2FA)?",
                options = listOf(
                    "Membuat kata sandi otomatis menjadi sangat panjang",
                    "Menghilangkan kebutuhan kata sandi",
                    "Menambah langkah pembuktian kedua selain kata sandi saat masuk",
                    "Mempercepat koneksi internet"
                ),
                correctIndex = 2,
                explanation = "2FA meminta bukti kedua, misalnya kode dari aplikasi autentikator, sehingga akun tetap terlindungi walau kata sandi bocor."
            ),
            QuizQuestion(
                id = "akun_q2",
                text = "Akun mana yang sebaiknya diamankan lebih dulu dengan 2FA?",
                options = listOf(
                    "Akun yang sudah tidak dipakai bertahun-tahun",
                    "Email utama, karena dipakai untuk memulihkan akun lain",
                    "Akun permainan lama yang tidak pernah dibuka",
                    "Akun yang hanya dipakai untuk membaca promo"
                ),
                correctIndex = 1,
                explanation = "Email utama adalah kunci pemulihan banyak akun lain. Jika email diambil alih, akun lain ikut terancam."
            ),
            QuizQuestion(
                id = "akun_q3",
                text = "Setelah selesai memakai komputer lab, apa yang sebaiknya kamu lakukan?",
                options = listOf(
                    "Mematikan layar monitor saja",
                    "Menyimpan kata sandi di peramban agar besok cepat",
                    "Keluar (logout) dari semua akun dan menutup peramban",
                    "Cukup menutup satu tab"
                ),
                correctIndex = 2,
                explanation = "Akun yang masih terbuka bisa dipakai orang berikutnya. Selalu logout dan jangan menyimpan kata sandi di perangkat bersama."
            ),
            QuizQuestion(
                id = "akun_q4",
                text = "Manakah yang merupakan tanda akunmu mungkin diretas?",
                options = listOf(
                    "Aplikasi diperbarui otomatis",
                    "Ada notifikasi masuk dari perangkat atau lokasi yang tidak kamu kenal",
                    "Foto profil terlihat sedikit buram",
                    "Kamu menerima ucapan selamat ulang tahun"
                ),
                correctIndex = 1,
                explanation = "Notifikasi masuk dari perangkat atau lokasi asing adalah tanda kuat. Segera ganti kata sandi dan keluarkan semua sesi."
            )
        ),
        "data" to listOf(
            QuizQuestion(
                id = "data_q1",
                text = "Manakah yang termasuk data pribadi?",
                options = listOf(
                    "Harga barang di toko online",
                    "Jam buka perpustakaan",
                    "Nomor KTP",
                    "Judul lagu yang sedang populer"
                ),
                correctIndex = 2,
                explanation = "Nomor KTP mengenali dirimu secara langsung. Data seperti ini harus dijaga dan dibagikan seperlunya."
            ),
            QuizQuestion(
                id = "data_q2",
                text = "Sebelum mengunggah foto liburan, hal apa yang bijak dilakukan?",
                options = listOf(
                    "Memastikan foto tidak menampilkan alamat, dokumen, atau tanda rumah sedang kosong",
                    "Menandai lokasi persis tempat menginap",
                    "Mengunggah secara publik agar dilihat banyak orang",
                    "Menambahkan foto tiket lengkap dengan kode batangnya"
                ),
                correctIndex = 0,
                explanation = "Unggahan publik bisa dipakai orang yang berniat jahat. Batasi informasi yang memberi petunjuk lokasi atau kebiasaanmu."
            ),
            QuizQuestion(
                id = "data_q3",
                text = "Sebuah aplikasi permainan meminta akses kontak, pesan, dan lokasi tanpa alasan jelas. Apa yang sebaiknya dilakukan?",
                options = listOf(
                    "Mengizinkan semuanya agar permainan lancar",
                    "Mengabaikan permintaan itu dan mengizinkan nanti",
                    "Mengunduh ulang aplikasi berkali-kali",
                    "Menolak izin yang tidak berhubungan dengan fungsi aplikasi"
                ),
                correctIndex = 3,
                explanation = "Izin sebaiknya sesuai fungsi aplikasi. Permintaan yang berlebihan adalah tanda untuk berhati-hati."
            ),
            QuizQuestion(
                id = "data_q4",
                text = "Kamu harus mengirim foto KTP untuk pendaftaran. Cara yang lebih aman adalah...",
                options = listOf(
                    "Mengirimnya tanpa keterangan ke nomor mana saja",
                    "Memberi keterangan tujuan pada foto dan mengirim lewat saluran resmi",
                    "Mengirimnya ke grup chat agar cepat diproses",
                    "Mengunggahnya di media sosial sebagai bukti"
                ),
                correctIndex = 1,
                explanation = "Keterangan tujuan menyulitkan penyalahgunaan, dan saluran resmi mengurangi risiko data jatuh ke pihak lain."
            )
        ),
        "password" to listOf(
            QuizQuestion(
                id = "password_q1",
                text = "Faktor apa yang paling menentukan kekuatan kata sandi?",
                options = listOf(
                    "Dipakai di semua akun supaya tidak lupa",
                    "Panjang dan tidak dipakai di akun lain",
                    "Memakai tanggal lahir",
                    "Berisi nama sendiri agar mudah diingat"
                ),
                correctIndex = 1,
                explanation = "Kata sandi yang panjang dan unik sulit ditebak serta tidak merambat ke akun lain bila satu situs bocor."
            ),
            QuizQuestion(
                id = "password_q2",
                text = "Mengapa memakai kata sandi yang sama di banyak akun berbahaya?",
                options = listOf(
                    "Jika satu situs bocor, penyerang bisa mencoba kata sandi itu di akun lain",
                    "Karena akun akan terkunci otomatis",
                    "Sebenarnya tidak berpengaruh apa-apa",
                    "Karena memori HP cepat penuh"
                ),
                correctIndex = 0,
                explanation = "Penyerang sering mencoba kata sandi yang bocor di layanan lain. Setiap akun sebaiknya punya kata sandi berbeda."
            ),
            QuizQuestion(
                id = "password_q3",
                text = "Apa yang dimaksud dengan passphrase?",
                options = listOf(
                    "Kutipan terkenal dari sebuah buku",
                    "Satu kata pendek yang diberi simbol",
                    "Nama hewan peliharaan ditambah angka",
                    "Rangkaian beberapa kata acak yang panjang tetapi mudah diingat"
                ),
                correctIndex = 3,
                explanation = "Passphrase seperti \"kopi-hujan-sepeda-biru\" panjang sehingga sulit ditebak, tetapi tetap mudah diingat."
            ),
            QuizQuestion(
                id = "password_q4",
                text = "Bagaimana cara aman menyimpan banyak kata sandi?",
                options = listOf(
                    "Mengirimkannya ke grup chat sebagai arsip",
                    "Menempel kertas catatan di meja belajar",
                    "Memakai pengelola kata sandi yang dilindungi satu kata sandi utama yang kuat",
                    "Menulisnya di catatan HP tanpa kunci"
                ),
                correctIndex = 2,
                explanation = "Pengelola kata sandi menyimpan semuanya terenkripsi. Cukup jaga satu kata sandi utama dan aktifkan 2FA."
            )
        ),
        "penipuan" to listOf(
            QuizQuestion(
                id = "penipuan_q1",
                text = "Seseorang menelepon mengaku petugas bank dan meminta kode OTP untuk \"membatalkan transaksi\". Apa yang harus dilakukan?",
                options = listOf(
                    "Mengikuti semua arahan penelepon",
                    "Memberikan OTP agar transaksi dibatalkan",
                    "Menutup telepon dan menghubungi bank lewat nomor resmi",
                    "Menyebutkan PIN saja, bukan OTP"
                ),
                correctIndex = 2,
                explanation = "Bank asli tidak meminta OTP lewat telepon. OTP justru dipakai penipu untuk menguras akun."
            ),
            QuizQuestion(
                id = "penipuan_q2",
                text = "Toko online menjual HP dengan harga separuh pasaran dan meminta transfer ke rekening pribadi. Sikap yang tepat?",
                options = listOf(
                    "Transfer separuh dulu sebagai tanda jadi",
                    "Percaya karena ada banyak testimoni di chat",
                    "Curiga, tidak transfer, dan memilih pembayaran yang dilindungi platform",
                    "Segera transfer sebelum kehabisan"
                ),
                correctIndex = 2,
                explanation = "Harga terlalu murah dan permintaan transfer ke rekening pribadi adalah tanda bahaya. Gunakan metode pembayaran yang dilindungi."
            ),
            QuizQuestion(
                id = "penipuan_q3",
                text = "Sebuah tawaran investasi menjanjikan untung besar, cepat, dan tanpa risiko. Itu berarti...",
                options = listOf(
                    "Pasti aman jika diikuti banyak orang",
                    "Tanda bahwa investasinya terpercaya",
                    "Tanda bahaya, sehingga legalitas dan izin penyelenggara harus diperiksa dulu",
                    "Aman jika mencoba dengan jumlah kecil dulu"
                ),
                correctIndex = 2,
                explanation = "Keuntungan tinggi selalu disertai risiko tinggi. Janji untung besar tanpa risiko adalah ciri investasi bodong."
            ),
            QuizQuestion(
                id = "penipuan_q4",
                text = "Kamu terlanjur mentransfer uang ke penipu. Langkah yang tepat?",
                options = listOf(
                    "Segera menghubungi bank, menyimpan bukti, dan melapor lewat kanal resmi",
                    "Memviralkan di media sosial tanpa melapor",
                    "Menunggu seminggu sampai keadaan tenang",
                    "Menghapus semua percakapan agar tidak terlihat"
                ),
                correctIndex = 0,
                explanation = "Semakin cepat bank dan pihak resmi dihubungi, semakin besar peluang dana tertahan. Bukti seperti tangkapan layar sangat membantu."
            )
        )
    )
}
