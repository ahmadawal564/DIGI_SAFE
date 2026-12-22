package com.ahmadawalludin.digisafe.data.simulation

import com.ahmadawalludin.digisafe.R

/**
 * ISI SIMULASI (data lokal terstruktur). Semua nama bank, situs, nomor, dan orang di sini
 * adalah REKAAN untuk pembelajaran, bukan data nyata. Urutan pilihan sudah diacak tetap
 * (pilihan paling aman tidak selalu di posisi yang sama).
 */
internal object SimulationContent {

    val categories: List<SimCategory> = listOf(
        SimCategory(id = "phishing", name = "Phishing", description = "Mengenali pesan dan tautan palsu yang memancing datamu.", iconRes = R.drawable.ic_cat_phishing),
        SimCategory(id = "otp", name = "Pencurian OTP dan Keamanan Akun", description = "Menjaga kode OTP dan akun dari pengambilalihan.", iconRes = R.drawable.ic_cat_password),
        SimCategory(id = "wifi", name = "Wi-Fi Publik", description = "Berinternet di tempat umum tanpa membuka pintu bagi penyadap.", iconRes = R.drawable.ic_sim_wifi),
        SimCategory(id = "palsu", name = "Akun Palsu dan Penipuan Digital", description = "Menghadapi akun tiruan, penjual palsu, dan modus bujuk rayu.", iconRes = R.drawable.ic_warning),
        SimCategory(id = "data", name = "Perlindungan Data Pribadi", description = "Menjaga identitas, dokumen, dan jejak digitalmu.", iconRes = R.drawable.ic_cat_data)
    )

    val scenarios: List<SimScenario> = listOf(
        SimScenario(
            id = "phishing_sms", categoryId = "phishing",
            title = "SMS Rekening Diblokir", difficulty = SimDifficulty.MUDAH,
            intro = "Siang hari di kantin kampus, ponselmu bergetar. Sebuah SMS masuk dari nomor yang tidak kamu simpan.",
            steps = listOf(
                SimStep(
                    channel = "SMS", sender = "BK-INFO (nomor tidak dikenal)",
                    message = "[BankKita] Rekening Anda DIBLOKIR karena aktivitas mencurigakan. Verifikasi dalam 1 jam di http://bankkita-verifikasi.example atau rekening ditutup permanen.",
                    situation = "Kamu memang punya rekening di BankKita dan belum pernah mendapat pesan seperti ini sebelumnya.",
                    question = "Apa yang kamu lakukan?",
                    options = listOf(
                        SimOption(text = "Tidak menekan tautan. Buka aplikasi BankKita resmi atau hubungi nomor di kartu ATM untuk memeriksa.", level = SimChoice.SAFE,
                            response = "Aplikasi resmi menunjukkan rekeningmu normal dan tidak ada pemberitahuan pemblokiran. Pesan tadi hanya mencoba membuatmu panik.",
                            explanation = "Pesan yang mengancam dengan batas waktu adalah ciri khas phishing. Memeriksa lewat aplikasi atau kontak resmi yang kamu buka sendiri adalah cara paling aman."),
                        SimOption(text = "Mengabaikan SMS itu dan tidak memeriksa apa pun.", level = SimChoice.FAIR,
                            response = "Kamu tidak terjebak, tetapi tidak tahu apakah rekeningmu aman. Pesan serupa mungkin datang lagi dan suatu hari kamu bisa lengah.",
                            explanation = "Mengabaikan sudah mencegah kerugian. Namun memeriksa lewat jalur resmi dan melaporkan pesan penipuan lebih baik, agar orang lain tidak menjadi korban."),
                        SimOption(text = "Menekan tautan agar rekening tidak ditutup.", level = SimChoice.RISKY,
                            response = "Halaman yang terbuka mirip situs BankKita dan meminta nomor rekening serta PIN. Itu halaman palsu yang dibuat untuk mengambil datamu.",
                            explanation = "Tautan dalam pesan yang mendesak bisa mengarah ke situs tiruan. Data yang diketik di sana langsung jatuh ke tangan penipu.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Temanmu, Dimas, melihat SMS itu dan berkata ia menerima pesan yang sama tadi pagi, lalu sudah mengisi datanya di tautan tersebut.",
                    question = "Dimas mulai cemas. Apa saran terbaikmu?",
                    options = listOf(
                        SimOption(text = "Bilang bahwa itu hanya pesan iklan dan tidak perlu dikhawatirkan.", level = SimChoice.RISKY,
                            response = "Dimas tenang, tetapi dua hari kemudian ada transaksi yang tidak ia kenal di rekeningnya.",
                            explanation = "Meremehkan data yang sudah bocor memberi pelaku waktu untuk menguras rekening. Tindakan cepat sangat menentukan."),
                        SimOption(text = "Menyarankan Dimas segera menghubungi bank lewat nomor resmi, mengganti PIN dan kata sandi, serta memantau mutasi rekening.", level = SimChoice.SAFE,
                            response = "Pihak bank menandai rekening Dimas untuk dipantau dan membantu mengamankannya sebelum ada transaksi mencurigakan.",
                            explanation = "Menghubungi bank lewat jalur resmi, mengganti kredensial, dan memantau mutasi adalah rangkaian langkah yang tepat saat data terlanjur diberikan."),
                        SimOption(text = "Menyarankan Dimas mengganti PIN, lalu menunggu apakah ada masalah.", level = SimChoice.FAIR,
                            response = "PIN baru membantu, tetapi pelaku mungkin sudah menyimpan data lain dan sempat mencoba masuk ke akun Dimas.",
                            explanation = "Mengganti PIN adalah langkah awal yang baik, tetapi belum cukup. Bank perlu diberi tahu agar bisa memantau dan mengamankan rekening.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Kamu ingin teman-temanmu tidak mengalami hal yang sama.",
                    question = "Apa yang kamu lakukan dengan pesan penipuan itu?",
                    options = listOf(
                        SimOption(text = "Menghapus SMS dan tidak melakukan apa-apa lagi.", level = SimChoice.FAIR,
                            response = "Kamu aman, tetapi nomor penipu itu tetap aktif dan terus mengirim pesan kepada orang lain.",
                            explanation = "Menghapus pesan melindungi dirimu. Melaporkan akan lebih membantu agar pelaku bisa ditindak."),
                        SimOption(text = "Meneruskan SMS lengkap dengan tautannya ke grup kelas agar semua waspada.", level = SimChoice.RISKY,
                            response = "Beberapa teman yang kurang teliti menekan tautan itu karena mengira pesannya penting. Niat baikmu justru menyebarkan jebakan.",
                            explanation = "Jangan meneruskan tautan berbahaya apa adanya. Gunakan tangkapan layar dan beri peringatan jelas supaya tidak ada yang menekannya."),
                        SimOption(text = "Melaporkan nomor pengirim ke bank atau layanan aduan, lalu memberi tahu teman cara mengenali pesan seperti ini tanpa menyebar tautannya.", level = SimChoice.SAFE,
                            response = "Nomor itu dilaporkan, dan teman-temanmu belajar mengenali ciri pesan palsu tanpa risiko menekan tautan.",
                            explanation = "Melapor dan mengedukasi tanpa menyebarkan tautan membantu orang lain sekaligus mencegah penyebaran penipuan.")
                    )
                )
            )
        ),
        SimScenario(
            id = "phishing_email", categoryId = "phishing",
            title = "Email Tagihan Mendadak", difficulty = SimDifficulty.SEDANG,
            intro = "Malam hari kamu membuka email dan menemukan pesan yang tampak resmi tentang tagihan internet rumahmu.",
            steps = listOf(
                SimStep(
                    channel = "Email", sender = "tagihan@netkita-layanan.example",
                    message = "Subjek: TAGIHAN JATUH TEMPO, layanan diputus 24 jam. Pelanggan Yth, tagihan Rp 487.000 belum dibayar. Unduh rincian (Tagihan_Bulan_Ini.zip) dan bayar lewat tautan di bawah ini.",
                    situation = "Keluargamu memang berlangganan NetKita, tetapi biasanya tagihan dikirim lewat aplikasi, bukan email berlampiran.",
                    question = "Apa tindakan pertamamu?",
                    options = listOf(
                        SimOption(text = "Mengunduh lampiran untuk melihat rincian tagihan.", level = SimChoice.RISKY,
                            response = "Berkas terbuka tanpa isi yang jelas, lalu laptop menjadi lambat dan muncul jendela aneh. Lampiran itu kemungkinan program berbahaya.",
                            explanation = "Lampiran dari sumber tidak jelas dapat memasang malware. Jangan dibuka sebelum pengirimnya terverifikasi."),
                        SimOption(text = "Tidak membuka lampiran maupun tautan. Cek tagihan lewat aplikasi atau situs resmi NetKita yang kamu buka sendiri.", level = SimChoice.SAFE,
                            response = "Di aplikasi resmi, tagihanmu sudah lunas dan tidak ada tunggakan. Email tadi palsu.",
                            explanation = "Ancaman pemutusan layanan dan lampiran berkas terkompresi dari pengirim asing adalah tanda penipuan. Verifikasi lewat sumber resmi tanpa memakai tautan di email."),
                        SimOption(text = "Bertanya kepada anggota keluarga yang mengurus langganan sebelum bertindak.", level = SimChoice.FAIR,
                            response = "Ibumu bilang tagihan sudah dibayar lewat aplikasi. Kamu tidak jadi membayar, tetapi email dan lampirannya masih ada di kotak masukmu.",
                            explanation = "Bertanya dulu adalah langkah bijak. Yang paling aman tetap memeriksa lewat aplikasi resmi dan tidak menyentuh lampiran.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Kamu memperhatikan alamat pengirim: netkita-layanan.example, padahal alamat resmi NetKita berakhiran netkita.example.",
                    question = "Cara mana yang paling dapat diandalkan untuk menilai keaslian sebuah email?",
                    options = listOf(
                        SimOption(text = "Menilai dari tata bahasa: jika tidak ada salah ketik, berarti email asli.", level = SimChoice.FAIR,
                            response = "Email itu ditulis rapi, sehingga kamu nyaris percaya. Kamu baru ragu setelah melihat alamat pengirimnya.",
                            explanation = "Salah ketik bisa menjadi petunjuk, tetapi penipu kini sering menulis dengan rapi. Periksa juga alamat pengirim dan tujuan tautan."),
                        SimOption(text = "Percaya jika logo, warna, dan tanda tangan email mirip aslinya.", level = SimChoice.RISKY,
                            response = "Kamu hampir yakin, padahal tampilan seperti itu sangat mudah ditiru oleh penipu.",
                            explanation = "Logo dan desain mudah disalin. Jangan jadikan tampilan sebagai satu-satunya bukti keaslian."),
                        SimOption(text = "Memeriksa alamat lengkap pengirim dan menahan tautan untuk melihat alamat tujuan sebenarnya, tanpa menekannya.", level = SimChoice.SAFE,
                            response = "Alamat tujuan tautan ternyata situs asing yang tidak berhubungan dengan NetKita. Kamu pun yakin ini penipuan.",
                            explanation = "Alamat pengirim dan alamat tujuan tautan adalah petunjuk teknis yang paling sulit dipalsukan dengan sempurna. Periksa keduanya tanpa menekan tautan.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Adikmu mengaku tadi sempat menekan tautan di email itu dan memasukkan kata sandi emailnya di halaman yang tampak seperti halaman masuk.",
                    question = "Apa langkah yang paling tepat sekarang?",
                    options = listOf(
                        SimOption(text = "Mengganti kata sandi dari perangkat yang aman, mengaktifkan verifikasi dua langkah, memeriksa aktivitas masuk, lalu mengeluarkan semua sesi lain.", level = SimChoice.SAFE,
                            response = "Sesi pelaku terputus dan akun adikmu terkunci rapat. Kamu juga menemukan dan menghapus aturan penerusan email yang mencurigakan.",
                            explanation = "Pemulihan akun yang lengkap mencakup kata sandi baru, verifikasi dua langkah, pemeriksaan aktivitas, dan memutus semua sesi lain."),
                        SimOption(text = "Menunggu beberapa hari untuk melihat apakah ada kejanggalan.", level = SimChoice.RISKY,
                            response = "Dalam dua hari, kontak adikmu menerima email penipuan dari akunnya dan akun media sosial yang terhubung ikut terkunci.",
                            explanation = "Menunda penanganan memberi waktu bagi pelaku untuk mengambil alih akun lain yang terhubung ke email tersebut."),
                        SimOption(text = "Mengganti kata sandi email, tanpa memeriksa hal lain.", level = SimChoice.FAIR,
                            response = "Kata sandi lama tidak berlaku lagi, tetapi sesi yang sudah dibuka pelaku mungkin masih aktif dan pengaturan penerusan email belum dicek.",
                            explanation = "Mengganti kata sandi itu perlu, tetapi sesi lama dan pengaturan tersembunyi (seperti penerusan email) juga harus diperiksa.")
                    )
                )
            )
        ),
        SimScenario(
            id = "otp_login", categoryId = "otp",
            title = "Notifikasi Login Tak Dikenal", difficulty = SimDifficulty.MUDAH,
            intro = "Sore hari, ponselmu menerima pemberitahuan keamanan dari layanan media sosial yang kamu pakai.",
            steps = listOf(
                SimStep(
                    channel = "Notifikasi keamanan", sender = "Keamanan SosmedKu",
                    message = "Login baru terdeteksi dari perangkat yang tidak dikenal di kota lain pukul 15.42. Jika ini bukan kamu, amankan akunmu sekarang.",
                    situation = "Kamu tidak sedang memakai perangkat lain dan tidak sedang bepergian.",
                    question = "Apa yang kamu lakukan?",
                    options = listOf(
                        SimOption(text = "Mengabaikannya karena mengira itu hanya notifikasi biasa.", level = SimChoice.RISKY,
                            response = "Beberapa jam kemudian teman-temanmu menerima pesan aneh dari akunmu. Akunmu sudah dipakai orang lain.",
                            explanation = "Notifikasi login asing adalah peringatan dini. Mengabaikannya memberi pelaku waktu untuk menyalahgunakan akunmu."),
                        SimOption(text = "Mengganti kata sandi, tetapi tidak memeriksa perangkat yang sedang masuk.", level = SimChoice.FAIR,
                            response = "Kata sandi lama tidak bisa dipakai lagi, tetapi sesi lama yang masih terbuka mungkin tetap aktif di perangkat asing.",
                            explanation = "Mengganti kata sandi itu perlu. Keluarkan juga semua perangkat asing agar sesi lama benar-benar terputus."),
                        SimOption(text = "Membuka aplikasi resmi (bukan lewat tautan di pesan), mengganti kata sandi, dan mengeluarkan semua sesi perangkat lain.", level = SimChoice.SAFE,
                            response = "Daftar perangkat menampilkan satu sesi asing. Kamu mengeluarkannya, dan kata sandi baru membuat pelaku tidak bisa masuk lagi.",
                            explanation = "Membuka aplikasi resmi sendiri menghindari tautan palsu, dan memutus semua sesi memastikan pelaku benar-benar keluar.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Kamu sedang memilih kata sandi baru untuk akunmu.",
                    question = "Kata sandi baru mana yang paling baik?",
                    options = listOf(
                        SimOption(text = "Frasa sandi panjang yang unik (beberapa kata acak tak berhubungan) dan hanya dipakai untuk akun ini.", level = SimChoice.SAFE,
                            response = "Kata sandi panjang itu sulit ditebak dan, karena unik, kebocoran di tempat lain tidak ikut membahayakan akun ini.",
                            explanation = "Panjang dan keunikan lebih penting daripada simbol rumit. Jangan memakai kata sandi yang sama untuk beberapa akun."),
                        SimOption(text = "Tanggal lahirmu agar tidak lupa.", level = SimChoice.RISKY,
                            response = "Kata sandi itu mudah diingat, sekaligus mudah ditebak. Informasi tanggal lahir sering terlihat di profil.",
                            explanation = "Data pribadi seperti tanggal lahir mudah ditebak atau ditemukan. Hindari memakainya sebagai kata sandi."),
                        SimOption(text = "Kata sandi lama dengan tambahan angka di belakangnya.", level = SimChoice.FAIR,
                            response = "Kata sandi itu diterima, tetapi pola seperti ini mudah ditebak oleh orang yang sudah mengetahui kata sandi lamamu.",
                            explanation = "Variasi kecil dari kata sandi lama masih mudah ditebak. Buat kata sandi yang benar-benar baru.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Layanan itu menawarkan verifikasi dua langkah untuk akunmu.",
                    question = "Apa yang kamu pilih?",
                    options = listOf(
                        SimOption(text = "Melewatkannya karena dianggap merepotkan.", level = SimChoice.RISKY,
                            response = "Akunmu tetap hanya dijaga satu kata sandi. Jika kata sandi bocor lagi, tidak ada lapisan perlindungan kedua.",
                            explanation = "Verifikasi dua langkah menambah lapisan pengaman. Merepotkan sedikit jauh lebih baik daripada akun diambil alih."),
                        SimOption(text = "Mengaktifkan verifikasi dua langkah dengan aplikasi autentikator dan menyimpan kode cadangan di tempat aman.", level = SimChoice.SAFE,
                            response = "Kini pelaku butuh kata sandi sekaligus kode dari ponselmu. Kode cadangan membantumu jika ponsel hilang.",
                            explanation = "Aplikasi autentikator plus kode cadangan memberi perlindungan kuat sekaligus jalan keluar bila perangkat hilang."),
                        SimOption(text = "Mengaktifkannya lewat SMS saja.", level = SimChoice.FAIR,
                            response = "Akunmu lebih aman dari sebelumnya, tetapi kode SMS masih bisa diincar lewat penipuan yang meminta kode atau pengalihan nomor.",
                            explanation = "Verifikasi lewat SMS jauh lebih baik daripada tanpa verifikasi, namun aplikasi autentikator lebih tahan terhadap pencurian kode.")
                    )
                )
            )
        ),
        SimScenario(
            id = "otp_call", categoryId = "otp",
            title = "Telepon dari Petugas Bank", difficulty = SimDifficulty.SULIT,
            intro = "Kamu sedang mengerjakan tugas ketika ponselmu berdering dari nomor tidak dikenal. Penelepon menyebut namamu dengan sopan dan cepat.",
            steps = listOf(
                SimStep(
                    channel = "Panggilan telepon", sender = "+62 8xx-xxxx-0231 (tidak dikenal)",
                    message = "Selamat sore, Kak. Saya Rani dari BankKita. Ada transaksi Rp 4.850.000 ke luar kota atas nama Kakak. Kalau bukan Kakak, mohon sebutkan kode yang baru masuk ke ponsel agar transaksi bisa kami batalkan.",
                    situation = "Tepat saat itu, ponselmu menerima SMS berisi kode 6 digit (OTP) dari BankKita.",
                    question = "Apa yang kamu lakukan?",
                    options = listOf(
                        SimOption(text = "Tidak menyebutkan kode, menutup telepon, lalu menghubungi bank lewat nomor resmi di kartu atau aplikasi.", level = SimChoice.SAFE,
                            response = "Pihak bank memastikan tidak ada transaksi mencurigakan dan tidak ada petugas yang menghubungimu. Panggilan tadi penipuan.",
                            explanation = "Jangan pernah membagikan OTP kepada siapa pun. Menutup telepon lalu menghubungi bank lewat jalur resmi adalah cara memastikan kebenarannya."),
                        SimOption(text = "Menutup telepon tanpa menyebut kode, tetapi tidak memeriksa apa pun.", level = SimChoice.FAIR,
                            response = "Kamu selamat dari transaksi itu, tetapi tidak tahu apakah penipu sudah memiliki data lain tentangmu.",
                            explanation = "Tidak membagikan kode sudah tepat. Memeriksa ke bank dan melaporkan nomor penipu akan melengkapi langkahmu."),
                        SimOption(text = "Menyebutkan kode itu karena takut uangnya hilang.", level = SimChoice.RISKY,
                            response = "Beberapa detik kemudian muncul notifikasi bahwa saldo terpotong. Kode OTP itu ternyata persetujuan transaksi yang dilakukan penipu.",
                            explanation = "OTP adalah kunci persetujuan transaksi. Bank tidak pernah meminta OTP lewat telepon.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Penelepon menghubungimu lagi dan mendesak: tinggal dua menit sebelum transaksi diproses.",
                    question = "Bagaimana kamu menanggapi?",
                    options = listOf(
                        SimOption(text = "Menjawab bahwa kamu tidak percaya, lalu terus berdebat lewat telepon.", level = SimChoice.FAIR,
                            response = "Kamu tidak memberi kode, tetapi percakapan panjang memberi penipu kesempatan mencoba berbagai bujukan.",
                            explanation = "Berdebat membuatmu tetap berada dalam kendali percakapan penipu. Lebih baik langsung memutus komunikasi."),
                        SimOption(text = "Tidak menanggapi, memblokir nomor itu, dan tetap memverifikasi lewat saluran resmi bank.", level = SimChoice.SAFE,
                            response = "Nomor terblokir dan tidak ada gangguan lagi. Pihak bank mencatat laporanmu.",
                            explanation = "Tekanan waktu adalah senjata penipu. Memutus kontak dan memverifikasi sendiri mematahkan taktik itu."),
                        SimOption(text = "Menyebut tanggal lahir dan nama ibu kandung agar identitasmu terkonfirmasi.", level = SimChoice.RISKY,
                            response = "Penipu mencatat datamu dan memakainya untuk mencoba memulihkan akun dan membuat permohonan atas namamu.",
                            explanation = "Tanggal lahir dan nama ibu kandung sering dipakai sebagai data verifikasi. Jangan berikan kepada penelepon yang menghubungimu lebih dulu.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Situasi sudah aman, dan kamu ingin memastikan hal serupa tidak terulang.",
                    question = "Langkah mana yang paling tepat?",
                    options = listOf(
                        SimOption(text = "Menyimpan nomor penelepon dan menelepon balik besok untuk menanyakan siapa dia.", level = SimChoice.RISKY,
                            response = "Menelepon balik membuat pelaku tahu nomormu aktif dan memberinya kesempatan mencoba lagi.",
                            explanation = "Jangan menghubungi balik nomor penipu. Gunakan saluran resmi bank saja."),
                        SimOption(text = "Mengganti PIN saja, tanpa melaporkan nomor penelepon.", level = SimChoice.FAIR,
                            response = "PIN baru menambah keamanan, tetapi nomor penipu tetap bebas menghubungi orang lain.",
                            explanation = "Mengganti PIN itu baik. Melaporkan nomor penipu membantu mencegah korban lain."),
                        SimOption(text = "Mengingat bahwa OTP selalu rahasia, melaporkan nomor penelepon ke bank, dan mengaktifkan notifikasi transaksi.", level = SimChoice.SAFE,
                            response = "Bank mencatat nomor itu dan notifikasi transaksi membuatmu langsung tahu bila ada aktivitas janggal.",
                            explanation = "Kebiasaan menjaga OTP, pelaporan, dan pemantauan transaksi bersama-sama membentuk pertahanan yang kuat.")
                    )
                )
            )
        ),
        SimScenario(
            id = "wifi_cafe", categoryId = "wifi",
            title = "Wi-Fi Gratis di Kafe", difficulty = SimDifficulty.MUDAH,
            intro = "Kamu mengerjakan tugas di kafe dekat kampus dan kuota internetmu hampir habis. Ada beberapa jaringan Wi-Fi yang muncul di ponselmu.",
            steps = listOf(
                SimStep(
                    channel = "Daftar Wi-Fi", sender = "Pengaturan Wi-Fi",
                    message = "KafeSenja_WiFi (berkunci, kata sandi di struk)  |  KafeSenja_Free (terbuka)  |  FreeWiFi_Fast (terbuka)",
                    situation = "Kamu ingin tersambung secepatnya untuk mengunggah tugas.",
                    question = "Jaringan mana yang kamu pilih?",
                    options = listOf(
                        SimOption(text = "KafeSenja_Free, karena namanya mirip nama kafe.", level = SimChoice.FAIR,
                            response = "Jaringan itu terbuka tanpa kata sandi. Kamu tidak tahu apakah itu benar milik kafe atau jaringan tiruan.",
                            explanation = "Nama mirip bukan jaminan. Jaringan tiruan sering memakai nama yang menyerupai tempat setempat."),
                        SimOption(text = "Bertanya kepada kasir nama jaringan resmi dan kata sandinya, lalu menyambung ke jaringan itu.", level = SimChoice.SAFE,
                            response = "Kasir menyebut KafeSenja_WiFi beserta kata sandinya. Jaringan itu terenkripsi dan jelas milik kafe.",
                            explanation = "Memastikan nama dan kata sandi langsung dari pengelola tempat adalah cara paling aman memilih Wi-Fi umum."),
                        SimOption(text = "FreeWiFi_Fast, karena terlihat paling cepat dan gratis.", level = SimChoice.RISKY,
                            response = "Jaringan itu tidak mencantumkan pemilik. Siapa pun bisa membuat jaringan seperti itu untuk mengintip lalu lintas data para pengguna.",
                            explanation = "Jaringan terbuka dengan nama menggiurkan bisa dibuat penjahat. Jangan sambungkan ke jaringan yang tidak jelas pemiliknya.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Kamu sudah tersambung. Kamu perlu mengecek saldo dan mentransfer uang iuran kelompok.",
                    question = "Apa yang kamu lakukan?",
                    options = listOf(
                        SimOption(text = "Memakai aplikasi bank resmi lewat Wi-Fi kafe, tetapi tidak memakai browser.", level = SimChoice.FAIR,
                            response = "Aplikasi resmi umumnya mengenkripsi data, jadi risikonya lebih kecil. Namun jaringan bersama tetap bukan tempat terbaik untuk transaksi keuangan.",
                            explanation = "Aplikasi resmi lebih baik daripada browser, tetapi pilihan teraman tetap menunda transaksi sampai jaringanmu tepercaya."),
                        SimOption(text = "Masuk ke internet banking lewat browser di Wi-Fi kafe.", level = SimChoice.RISKY,
                            response = "Transaksi berhasil, tetapi kamu tidak tahu apakah ada yang mengintip. Risiko pencurian data login meningkat di jaringan bersama.",
                            explanation = "Transaksi keuangan di jaringan umum meningkatkan risiko, terutama lewat browser dan halaman login."),
                        SimOption(text = "Menunda transaksi perbankan sampai memakai data seluler atau jaringan tepercaya.", level = SimChoice.SAFE,
                            response = "Kamu mengunggah tugas lebih dulu, lalu melakukan transfer lewat data seluler di perjalanan pulang.",
                            explanation = "Menunda transaksi sensitif sampai memakai jaringan tepercaya menghilangkan risiko yang tidak perlu.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Tugasmu selesai dan kamu bersiap pulang.",
                    question = "Apa yang kamu lakukan sebelum pergi?",
                    options = listOf(
                        SimOption(text = "Memutuskan sambungan, memilih Lupakan jaringan, dan keluar dari akun yang tidak perlu.", level = SimChoice.SAFE,
                            response = "Ponselmu tidak lagi tersambung otomatis ke jaringan itu, dan akun yang tidak perlu sudah keluar.",
                            explanation = "Melupakan jaringan dan keluar dari akun yang tidak dipakai menutup celah setelah selesai memakai Wi-Fi umum."),
                        SimOption(text = "Mematikan layar ponsel saja.", level = SimChoice.FAIR,
                            response = "Ponselmu tetap mengingat jaringan itu dan bisa tersambung lagi tanpa kamu sadari.",
                            explanation = "Mematikan layar tidak memutus koneksi. Lupakan jaringan agar tidak tersambung otomatis."),
                        SimOption(text = "Membiarkan ponsel menyambung otomatis ke Wi-Fi terbuka mana pun.", level = SimChoice.RISKY,
                            response = "Di tempat lain, ponselmu tersambung ke jaringan terbuka tanpa kamu tahu.",
                            explanation = "Sambung otomatis ke jaringan terbuka mempermudah penjahat menjebak ponselmu.")
                    )
                )
            )
        ),
        SimScenario(
            id = "wifi_portal", categoryId = "wifi",
            title = "Portal Wi-Fi Stasiun", difficulty = SimDifficulty.SEDANG,
            intro = "Menunggu kereta di stasiun, kamu melihat Wi-Fi bernama Stasiun_Gratis. Setelah tersambung, sebuah halaman masuk otomatis muncul.",
            steps = listOf(
                SimStep(
                    channel = "Halaman masuk Wi-Fi", sender = "Stasiun_Gratis",
                    message = "Untuk internet gratis 2 jam, masukkan nama, nomor ponsel, nomor KTP, dan kode OTP yang kami kirim ke ponselmu.",
                    situation = "Halaman itu meminta data sebelum internet bisa dipakai.",
                    question = "Apa yang kamu lakukan?",
                    options = listOf(
                        SimOption(text = "Mengisi semua data, termasuk nomor KTP dan kode OTP, agar bisa internet gratis.", level = SimChoice.RISKY,
                            response = "Data KTP dan OTP-mu diambil. Beberapa hari kemudian ada upaya membuka akun atas namamu.",
                            explanation = "Wi-Fi gratis tidak memerlukan KTP maupun OTP. Permintaan itu tanda jebakan pengambilan data."),
                        SimOption(text = "Bertanya kepada petugas stasiun apakah Wi-Fi itu resmi, sambil tetap tersambung.", level = SimChoice.FAIR,
                            response = "Petugas bilang stasiun tidak menyediakan Wi-Fi seperti itu. Kamu putus, tetapi sempat tersambung beberapa menit.",
                            explanation = "Bertanya itu baik, tetapi sebaiknya putus dulu dan jangan mengisi apa pun sebelum jelas pemiliknya."),
                        SimOption(text = "Tidak mengisi data apa pun, memutus sambungan, dan memakai data seluler sendiri.", level = SimChoice.SAFE,
                            response = "Kamu tidak kehilangan data apa pun, dan perjalananmu tetap berjalan dengan kuota pribadi.",
                            explanation = "Data sensitif tidak seharusnya diminta untuk akses Wi-Fi. Menolak dan memutus sambungan adalah respons yang aman.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Halaman lain muncul dan meminta kamu memasang aplikasi Pemercepat Wi-Fi dari berkas di luar toko aplikasi resmi.",
                    question = "Apa yang kamu lakukan?",
                    options = listOf(
                        SimOption(text = "Tidak memasangnya. Aplikasi hanya dipasang dari toko aplikasi resmi.", level = SimChoice.SAFE,
                            response = "Tidak ada yang terpasang di ponselmu, dan kamu menutup halaman itu.",
                            explanation = "Aplikasi dari luar toko resmi tidak melalui pemeriksaan keamanan dan bisa berisi program pencuri data."),
                        SimOption(text = "Memasangnya dan memberikan semua izin yang diminta.", level = SimChoice.RISKY,
                            response = "Aplikasi itu meminta akses pesan dan notifikasi. Setelah itu muncul iklan aneh dan kode OTP-mu bisa dibaca pihak lain.",
                            explanation = "Izin akses pesan dan notifikasi dapat dipakai untuk membaca OTP. Jangan berikan izin berlebihan kepada aplikasi tidak dikenal."),
                        SimOption(text = "Memasangnya, lalu menghapusnya setelah selesai memakai internet.", level = SimChoice.FAIR,
                            response = "Aplikasi sempat berjalan di ponselmu. Walau dihapus, ia mungkin sudah sempat membaca data atau memasang komponen tersembunyi.",
                            explanation = "Aplikasi berbahaya bisa bekerja sejak pertama dipasang. Jangan pasang berkas dari sumber tidak resmi, meski hanya sementara.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Perjalanan masih lama dan kamu ingin tetap daring.",
                    question = "Cara mana yang paling aman?",
                    options = listOf(
                        SimOption(text = "Memakai Wi-Fi umum hanya untuk membaca berita, tanpa masuk ke akun apa pun.", level = SimChoice.FAIR,
                            response = "Risikonya jauh lebih kecil karena tidak ada data akun yang dikirim, walau lalu lintas tetap bisa diamati.",
                            explanation = "Hanya membaca di jaringan umum cukup aman, tetapi data seluler pribadi tetap pilihan terbaik."),
                        SimOption(text = "Memakai kuota seluler pribadi atau hotspot dari perangkat yang kamu percaya dengan kata sandi kuat.", level = SimChoice.SAFE,
                            response = "Koneksimu terpisah dari jaringan umum dan tidak bisa diintip pengguna lain di stasiun.",
                            explanation = "Jaringan pribadi yang kamu kendalikan jauh lebih aman daripada jaringan bersama."),
                        SimOption(text = "Memakai Wi-Fi umum itu untuk masuk ke email dan media sosial.", level = SimChoice.RISKY,
                            response = "Kamu tidak tahu siapa yang mengelola jaringannya. Data login-mu berisiko diintip.",
                            explanation = "Masuk ke akun penting lewat jaringan yang tidak jelas pemiliknya mengundang pencurian data.")
                    )
                )
            )
        ),
        SimScenario(
            id = "palsu_teman", categoryId = "palsu",
            title = "Akun Mengaku Teman", difficulty = SimDifficulty.MUDAH,
            intro = "Malam hari, kamu menerima permintaan pertemanan baru dari akun dengan foto dan nama temanmu, Rafi.",
            steps = listOf(
                SimStep(
                    channel = "Pesan media sosial", sender = "Rafi (akun baru)",
                    message = "Bro, ini akun baruku, akun lama kena hack. Boleh pinjam uang Rp 500 ribu dulu? Darurat banget, besok langsung kuganti. Transfer ke rekening ini ya.",
                    situation = "Rafi biasanya menghubungimu lewat akun lamanya, dan kamu tidak mengira ia punya akun lain.",
                    question = "Apa yang kamu lakukan?",
                    options = listOf(
                        SimOption(text = "Tidak mentransfer, lalu menghubungi Rafi lewat nomor atau akun lama yang sudah kamu kenal untuk memastikan.", level = SimChoice.SAFE,
                            response = "Rafi asli menjawab bahwa ia tidak membuat akun baru. Akun itu ternyata tiruan.",
                            explanation = "Memverifikasi lewat jalur lain yang sudah dikenal adalah cara paling andal mengenali akun tiruan."),
                        SimOption(text = "Membalas dengan pertanyaan pribadi di chat yang sama untuk menguji.", level = SimChoice.FAIR,
                            response = "Akun itu menjawab dengan elak. Kamu mulai curiga, tetapi masih berhubungan dengan pelaku.",
                            explanation = "Menguji bisa membantu, tetapi paling aman memverifikasi lewat jalur lain yang sudah kamu kenal."),
                        SimOption(text = "Mentransfer sebagian dulu karena kasihan.", level = SimChoice.RISKY,
                            response = "Uangmu terkirim ke rekening asing dan akun itu meminta lebih banyak lagi.",
                            explanation = "Jangan mentransfer uang sebelum identitas peminta dipastikan lewat jalur lain.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Akun itu membalas mendesak dan mengirim tautan yang katanya untuk membuktikan bahwa ia benar-benar Rafi.",
                    question = "Apa yang kamu lakukan?",
                    options = listOf(
                        SimOption(text = "Berhenti membalas tetapi tidak memblokir atau melaporkan akun itu.", level = SimChoice.FAIR,
                            response = "Kamu aman, tetapi akun itu tetap bebas mengirim pesan serupa ke orang lain.",
                            explanation = "Berhenti membalas itu baik, namun memblokir dan melaporkan akan membantu melindungi orang lain."),
                        SimOption(text = "Berhenti, tidak menekan tautan, lalu memblokir dan melaporkan akun palsu itu.", level = SimChoice.SAFE,
                            response = "Akun itu masuk antrean tinjauan platform dan tidak bisa menghubungimu lagi.",
                            explanation = "Memblokir dan melaporkan memutus kontak sekaligus membantu platform menindak akun tiruan."),
                        SimOption(text = "Menekan tautan itu karena ingin membuktikan siapa dia.", level = SimChoice.RISKY,
                            response = "Tautan itu membuka halaman masuk palsu yang meminta kata sandi akunmu.",
                            explanation = "Tautan dari akun yang belum dipastikan bisa mengarah ke halaman palsu. Jangan tekan.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Rafi yang asli menghubungimu dan membenarkan bahwa akunnya sedang ditiru.",
                    question = "Bagaimana kamu membantu Rafi dan teman lain?",
                    options = listOf(
                        SimOption(text = "Hanya memberi tahu Rafi dan tidak menyebarkan peringatan.", level = SimChoice.FAIR,
                            response = "Rafi tahu, tetapi teman-teman lain belum waspada terhadap akun tiruan itu.",
                            explanation = "Memberi tahu Rafi itu perlu. Memperingatkan teman lain akan mencegah korban baru."),
                        SimOption(text = "Tidak melakukan apa-apa karena kamu sudah tidak tertipu.", level = SimChoice.RISKY,
                            response = "Beberapa teman lain tidak tahu dan salah satunya mentransfer uang kepada akun palsu itu.",
                            explanation = "Menyimpan informasi sendiri membuat orang lain tetap rentan. Berbagi peringatan itu penting."),
                        SimOption(text = "Memberi tahu teman bersama bahwa ada akun tiruan, membantu melaporkannya, dan menyarankan Rafi mengamankan akunnya.", level = SimChoice.SAFE,
                            response = "Teman-temanmu waspada, akun palsu itu dilaporkan banyak orang, dan Rafi mengubah pengaturan privasinya.",
                            explanation = "Memberi tahu lingkaran pertemanan dan melaporkan bersama-sama menghentikan penipuan lebih cepat.")
                    )
                )
            )
        ),
        SimScenario(
            id = "palsu_penjual", categoryId = "palsu",
            title = "Penjual yang Menghindari Aplikasi", difficulty = SimDifficulty.SEDANG,
            intro = "Kamu mencari laptop bekas untuk kuliah dan menemukan iklan dengan harga jauh di bawah pasaran di sebuah lokapasar fiktif bernama TokoCepat.",
            steps = listOf(
                SimStep(
                    channel = "Chat penjual", sender = "Penjual_LaptopMurah",
                    message = "Ready kak, Rp 2,1 juta saja (harga pasar Rp 4 juta). Banyak yang antre, DP dulu ya ke rekening pribadi saya, jangan lewat aplikasi karena kena biaya admin.",
                    situation = "Harga laptop itu setengah dari harga pasar dan penjual langsung mengajakmu mengobrol.",
                    question = "Apa yang kamu lakukan?",
                    options = listOf(
                        SimOption(text = "Transfer uang muka kecil dulu agar barang dipesankan.", level = SimChoice.RISKY,
                            response = "Uang mukamu masuk ke rekening pribadi tanpa jaminan. Setelah itu penjual tidak membalas lagi.",
                            explanation = "Pembayaran di luar aplikasi tidak dilindungi sistem rekening bersama. Uang yang sudah dikirim sulit kembali."),
                        SimOption(text = "Menolak membayar di luar aplikasi. Bertransaksi hanya lewat fitur pembayaran resmi, atau batalkan jika penjual memaksa.", level = SimChoice.SAFE,
                            response = "Penjual langsung berhenti membalas ketika kamu menolak pindah jalur. Kamu tidak kehilangan uang apa pun.",
                            explanation = "Penjual tepercaya tidak keberatan memakai pembayaran resmi. Memaksa pindah jalur adalah tanda penipuan."),
                        SimOption(text = "Meminta foto barang dan nota pembelian dulu, lalu mempertimbangkan uang muka.", level = SimChoice.FAIR,
                            response = "Foto dan nota dikirim cepat, tetapi kamu tidak bisa memastikan keasliannya dan masih diajak membayar di luar aplikasi.",
                            explanation = "Meminta bukti itu baik, tetapi foto mudah dipalsukan. Pembayaran resmi tetap kuncinya.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Penjual mengirim tangkapan layar ulasan pembeli dan foto dirinya memegang laptop sebagai bukti.",
                    question = "Bagaimana kamu menilai kebenarannya?",
                    options = listOf(
                        SimOption(text = "Menilai dari jumlah pengikut akunnya saja.", level = SimChoice.FAIR,
                            response = "Akun itu punya banyak pengikut, tetapi jumlah pengikut bisa dibeli dan tidak membuktikan keaslian toko.",
                            explanation = "Pengikut bukan bukti. Periksa riwayat transaksi dan ulasan di dalam aplikasi resmi."),
                        SimOption(text = "Percaya karena ada banyak ulasan dalam bentuk tangkapan layar.", level = SimChoice.RISKY,
                            response = "Tangkapan layar itu ternyata hasil suntingan. Kamu hampir yakin pada bukti palsu.",
                            explanation = "Tangkapan layar sangat mudah disunting. Ulasan yang dapat dipercaya ada di dalam aplikasi, bukan di gambar kiriman penjual."),
                        SimOption(text = "Memeriksa profil dan riwayat penjual di aplikasi, mencari foto produk lewat pencarian gambar, dan menyadari bahwa ulasan tangkapan layar mudah dipalsukan.", level = SimChoice.SAFE,
                            response = "Foto laptop itu ternyata dipakai di iklan lain dan akun penjual baru dibuat seminggu lalu. Kamu mundur tepat waktu.",
                            explanation = "Riwayat akun dan pencarian gambar adalah cara praktis mengungkap iklan palsu.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Penjual mulai menekan: ada pembeli lain yang akan membayar hari ini, dan ia mengirim foto resi pengiriman.",
                    question = "Apa tindakanmu?",
                    options = listOf(
                        SimOption(text = "Tidak membayar di luar aplikasi, menyimpan bukti percakapan, lalu melaporkan akun lewat fitur pelaporan.", level = SimChoice.SAFE,
                            response = "Bukti percakapan tersimpan dan akun penjual dilaporkan ke tim keamanan aplikasi.",
                            explanation = "Menyimpan bukti dan melaporkan membantu penindakan dan melindungi calon pembeli lain."),
                        SimOption(text = "Menghentikan percakapan tanpa melaporkan.", level = SimChoice.FAIR,
                            response = "Kamu selamat, tetapi iklan itu tetap tayang dan mungkin menjerat orang lain.",
                            explanation = "Menghindar sudah melindungimu. Melaporkan iklan membantu orang lain terhindar dari kerugian."),
                        SimOption(text = "Menuruti karena takut kehilangan harga bagus.", level = SimChoice.RISKY,
                            response = "Kamu mentransfer, tetapi tidak ada barang yang dikirim dan nomor penjual tidak aktif.",
                            explanation = "Rasa takut ketinggalan penawaran adalah pancingan penipu. Penawaran yang sah tidak memaksa.")
                    )
                )
            )
        ),
        SimScenario(
            id = "data_sosmed", categoryId = "data",
            title = "Unggahan yang Membocorkan Data", difficulty = SimDifficulty.MUDAH,
            intro = "Kamu baru mendapat tiket konser dan ingin memamerkannya di media sosial.",
            steps = listOf(
                SimStep(
                    channel = "Draf unggahan", sender = "Aplikasi media sosial",
                    message = "Foto tiket (kode batang terlihat)  |  Lokasi: Perumahan Melati  |  Keterangan: Berangkat Jumat, rumah kosong sampai Senin!",
                    situation = "Foto tiketmu memperlihatkan kode batang dan nomor pemesanan dengan jelas. Keterangan yang kamu siapkan berbunyi: Berangkat Jumat, rumah kosong sampai Senin.",
                    question = "Apa yang kamu lakukan sebelum mengunggah?",
                    options = listOf(
                        SimOption(text = "Menutup kode batang tetapi tetap menulis bahwa rumah kosong sampai Senin.", level = SimChoice.FAIR,
                            response = "Tiketmu aman, tetapi orang asing tahu bahwa rumahmu kosong beberapa hari.",
                            explanation = "Menutup kode batang tepat, tetapi keterangan tentang rumah kosong tetap membuka risiko."),
                        SimOption(text = "Mengunggah apa adanya karena ingin terlihat seru.", level = SimChoice.RISKY,
                            response = "Seseorang menyalin kode tiketmu sebelum kamu sempat menghapusnya, dan tiketmu tidak bisa dipakai di pintu masuk.",
                            explanation = "Kode tiket seperti kode batang dan nomor pemesanan bersifat rahasia seperti kunci."),
                        SimOption(text = "Menutup kode batang dan nomor pemesanan, mematikan tag lokasi rumah, dan tidak menyebut rumah kosong.", level = SimChoice.SAFE,
                            response = "Unggahanmu tetap menarik, tetapi tidak memberi petunjuk apa pun tentang tiket atau rumahmu.",
                            explanation = "Sebelum mengunggah, tanyakan: apakah ada kode, lokasi, atau jadwal yang bisa disalahgunakan?")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Seorang akun asing mengomentari unggahanmu dan menanyakan alamat lengkap dan nama kampusmu untuk dikirimi hadiah.",
                    question = "Apa yang kamu lakukan?",
                    options = listOf(
                        SimOption(text = "Tidak membalas, lalu memblokir dan melaporkan akun itu.", level = SimChoice.SAFE,
                            response = "Akun asing itu tidak bisa lagi menghubungimu dan platform menerima laporannya.",
                            explanation = "Akun asing yang menanyakan data pribadi sebaiknya langsung diblokir dan dilaporkan."),
                        SimOption(text = "Memberikan alamat lengkap agar kamu mendapat hadiah.", level = SimChoice.RISKY,
                            response = "Alamat rumahmu berada di tangan orang yang tidak kamu kenal. Hadiah tidak pernah datang.",
                            explanation = "Jangan membagikan alamat kepada akun asing. Hadiah yang sah tidak memerlukan alamatmu lewat komentar."),
                        SimOption(text = "Hanya menyebutkan nama kampus dan tidak memberi alamat.", level = SimChoice.FAIR,
                            response = "Kamu tidak memberi alamat, tetapi informasi kampus tetap memberi petunjuk tentang aktivitas hariannya.",
                            explanation = "Meski tampak ringan, informasi kecil bisa dirangkai menjadi profil dirimu.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Kamu ingin tahu siapa saja yang sebenarnya bisa melihat unggahanmu.",
                    question = "Apa yang kamu lakukan?",
                    options = listOf(
                        SimOption(text = "Membiarkan akun publik, tetapi menghapus unggahan terbaru saja.", level = SimChoice.FAIR,
                            response = "Unggahan terbaru hilang, tetapi unggahan lama yang membuka banyak informasi tetap bisa dilihat siapa saja.",
                            explanation = "Menghapus satu unggahan tidak cukup. Tinjau seluruh pengaturan privasi dan jejak lama."),
                        SimOption(text = "Memeriksa pengaturan privasi: membatasi ke teman, meninjau tag, dan merapikan unggahan lama yang terlalu terbuka.", level = SimChoice.SAFE,
                            response = "Akunmu hanya terlihat oleh teman, dan tag yang tidak kamu inginkan dihapus.",
                            explanation = "Pengaturan privasi yang diperiksa berkala menjaga kendali atas siapa yang bisa melihat datamu."),
                        SimOption(text = "Membiarkan semuanya publik agar banyak yang melihat.", level = SimChoice.RISKY,
                            response = "Orang asing bebas melihat lokasi, rutinitas, dan fotomu, dan data itu bisa disalahgunakan.",
                            explanation = "Akun yang terbuka lebar memudahkan orang menyusun profil tentangmu, termasuk untuk penipuan.")
                    )
                )
            )
        ),
        SimScenario(
            id = "data_ktp", categoryId = "data",
            title = "Diminta Foto KTP dan Selfie", difficulty = SimDifficulty.SULIT,
            intro = "Kamu melihat iklan lowongan kerja paruh waktu: kerja dari rumah dengan gaji harian. Setelah mengirim pesan, perekrut membalas dengan ramah.",
            steps = listOf(
                SimStep(
                    channel = "Chat perekrut", sender = "HRD_MitraKarya (akun baru)",
                    message = "Selamat, kamu lolos tahap awal! Kirim foto KTP, selfie sambil memegang KTP, dan nomor rekening untuk pendaftaran.",
                    situation = "Perekrut itu memakai akun baru dan belum bisa kamu verifikasi dari sumber lain.",
                    question = "Apa yang kamu lakukan?",
                    options = listOf(
                        SimOption(text = "Belum mengirim apa pun. Memverifikasi perusahaan lewat situs atau kontak resmi yang bisa dicek, dan menanyakan alasan data itu dibutuhkan sebelum bekerja.", level = SimChoice.SAFE,
                            response = "Ternyata perusahaan itu tidak punya situs atau alamat yang bisa diperiksa. Kamu mundur tanpa kehilangan data apa pun.",
                            explanation = "Perusahaan sah tidak meminta KTP dan selfie sebelum ada kontrak jelas. Verifikasi dulu sebelum membagikan dokumen identitas."),
                        SimOption(text = "Mengirim semuanya agar tidak didahului pelamar lain.", level = SimChoice.RISKY,
                            response = "KTP dan selfie-mu sekarang dipegang orang asing yang bisa memakainya untuk mengajukan pinjaman atau membuat akun palsu atas namamu.",
                            explanation = "Dokumen identitas dan selfie bersama KTP sangat bernilai bagi penipu dan bisa dipakai untuk menyamar sebagai kamu."),
                        SimOption(text = "Mengirim foto KTP yang sudah diberi watermark Untuk melamar kerja, tanpa selfie.", level = SimChoice.FAIR,
                            response = "Watermark mengurangi penyalahgunaan, tetapi KTP-mu tetap berada di tangan orang yang belum kamu pastikan kebenarannya.",
                            explanation = "Watermark membantu, tetapi jangan mengirim dokumen identitas sebelum pihak penerima terbukti sah.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Perekrut itu kini meminta biaya pelatihan Rp 150.000 dan kode OTP yang dikirim ke ponselmu untuk aktivasi akun karyawan.",
                    question = "Apa yang kamu lakukan?",
                    options = listOf(
                        SimOption(text = "Membayar dan memberikan kode OTP agar akun cepat aktif.", level = SimChoice.RISKY,
                            response = "Uangmu hilang dan kode OTP itu dipakai untuk mengambil alih salah satu akunmu.",
                            explanation = "OTP adalah kunci akunmu. Jangan berikan kepada siapa pun, apalagi pihak yang baru kamu kenal."),
                        SimOption(text = "Berhenti, tidak membayar, dan tidak memberikan OTP karena lowongan yang sah tidak memungut biaya dan tidak meminta OTP.", level = SimChoice.SAFE,
                            response = "Kamu menutup percakapan. Tidak ada uang atau kode yang berpindah tangan.",
                            explanation = "Permintaan biaya di muka dan OTP adalah dua tanda utama penipuan lowongan kerja."),
                        SimOption(text = "Membayar biaya kecil itu, tetapi tidak memberikan OTP.", level = SimChoice.FAIR,
                            response = "Uangmu hilang dan pelaku menggunakan alasan baru untuk meminta biaya tambahan.",
                            explanation = "Lowongan yang sah tidak memungut biaya. Membayar sedikit pun berarti membiarkan penipu terus meminta.")
                    )
                ),
                SimStep(
                    channel = null, sender = null,
                    message = null,
                    situation = "Seandainya datamu sudah terlanjur terkirim. Kamu ingin membatasi kerusakannya.",
                    question = "Apa langkah yang paling tepat?",
                    options = listOf(
                        SimOption(text = "Berharap tidak terjadi apa-apa dan menunggu.", level = SimChoice.RISKY,
                            response = "Dua minggu kemudian ada tagihan pinjaman online atas namamu yang tidak pernah kamu ajukan.",
                            explanation = "Menunda penanganan memberi waktu bagi pelaku untuk menyalahgunakan identitasmu."),
                        SimOption(text = "Hanya memblokir akun perekrut.", level = SimChoice.FAIR,
                            response = "Pelaku tidak bisa menghubungimu lagi, tetapi datamu tetap dalam penguasaannya dan penyalahgunaan tetap mungkin.",
                            explanation = "Memblokir menghentikan kontak, tetapi tidak menarik kembali data yang sudah terkirim."),
                        SimOption(text = "Menghentikan komunikasi, menyimpan bukti, melaporkan akun, mengamankan akun penting, dan memantau penyalahgunaan identitas.", level = SimChoice.SAFE,
                            response = "Kamu melapor lebih awal dan mengamankan akunmu sehingga penyalahgunaan bisa dikenali dan dihentikan lebih cepat.",
                            explanation = "Langkah cepat dan lengkap, mulai dari bukti, pelaporan, sampai pemantauan, memperkecil dampak kebocoran identitas.")
                    )
                )
            )
        )
    )
}
