package com.ahmadawalludin.digisafe.data.learning

import com.ahmadawalludin.digisafe.R

/**
 * ISI MATERI (data lokal terstruktur). Struktur ini sengaja dibuat mirip JSON
 * agar nanti mudah diganti dengan data dari API pada tahap backend.
 */
internal object LearningContent {

    val categories: List<LearningCategory> = listOf(
        LearningCategory(
            id = "phishing",
            name = "Phishing",
            description = "Pesan, email, atau situs palsu yang berusaha memancing kamu menyerahkan data.",
            iconRes = R.drawable.ic_cat_phishing
        ),
        LearningCategory(
            id = "akun",
            name = "Keamanan Akun",
            description = "Cara menjaga akun email, media sosial, dan aplikasi agar tidak diambil alih orang lain.",
            iconRes = R.drawable.ic_cat_account
        ),
        LearningCategory(
            id = "data",
            name = "Perlindungan Data Pribadi",
            description = "Mengenali data yang perlu dijaga dan cara membagikannya dengan hati-hati.",
            iconRes = R.drawable.ic_cat_data
        ),
        LearningCategory(
            id = "password",
            name = "Password yang Kuat",
            description = "Membuat dan mengelola kata sandi yang sulit ditebak tetapi tetap bisa diingat.",
            iconRes = R.drawable.ic_cat_password
        ),
        LearningCategory(
            id = "penipuan",
            name = "Penipuan Digital",
            description = "Modus penipuan yang sering muncul lewat chat, telepon, dan toko online.",
            iconRes = R.drawable.ic_warning
        )
    )

    val materials: List<LearningMaterial> = listOf(
        LearningMaterial(
            id = "phishing_1",
            categoryId = "phishing",
            title = "Apa Itu Phishing?",
            summary = "Kenali cara kerja phishing dan mengapa orang bisa tertipu.",
            readMinutes = 4,
            body = listOf(
                "Phishing adalah usaha penipu untuk memancing kamu agar menyerahkan data penting, seperti kata sandi, kode OTP, atau nomor kartu. Nama ini berasal dari kata fishing (memancing): penipu menebar umpan, lalu menunggu ada yang menggigit.",
                "Umpannya bisa datang lewat email, SMS, WhatsApp, pesan di media sosial, atau situs yang tampilannya mirip situs asli, misalnya bank, toko online, atau kampus. Pesan biasanya dibuat terasa mendesak atau menggiurkan supaya kamu bertindak cepat tanpa berpikir.",
                "Phishing berhasil bukan karena korbannya bodoh, tetapi karena penipu pandai memanfaatkan rasa takut, panik, atau senang. Karena itu, kebiasaan berhenti sejenak sebelum menekan tautan adalah pertahanan terbaik."
            ),
            example = "Kamu menerima SMS: \"Akun mobile banking Anda akan DIBLOKIR hari ini. Segera verifikasi di tautan berikut.\" Tautannya mengarah ke situs yang namanya mirip nama bank. Kalau kamu mengisi data di sana, penipu langsung memegang akunmu.",
            tips = listOf(
                "Berhenti sejenak setiap kali ada pesan yang menyuruh bertindak cepat.",
                "Jangan menekan tautan dari pengirim yang tidak kamu kenal.",
                "Buka aplikasi atau situs resmi lewat cara sendiri (ketik alamat atau pakai aplikasi), bukan dari tautan di pesan.",
                "Tanyakan ke orang lain atau hubungi layanan resmi jika ragu."
            ),
            recap = "Phishing adalah umpan palsu untuk mencuri data. Waspadai pesan yang mendesak, jangan tekan tautan sembarangan, dan buka layanan resmi lewat jalur sendiri."
        ),
        LearningMaterial(
            id = "phishing_2",
            categoryId = "phishing",
            title = "Ciri-ciri Pesan dan Tautan Phishing",
            summary = "Tanda-tanda yang bisa kamu periksa dalam hitungan detik.",
            readMinutes = 5,
            body = listOf(
                "Pesan phishing sering punya pola yang mirip. Memahami polanya membuat kamu lebih mudah menyadari ada yang janggal.",
                "Pertama, nada pesan yang mendesak atau mengancam, misalnya akun akan ditutup, ada transaksi mencurigakan, atau hadiah akan hangus. Kedua, pengirim tidak jelas: alamat email aneh, nomor tidak dikenal, atau nama yang mirip tetapi ada huruf yang berbeda. Ketiga, tautan yang tidak cocok dengan lembaga yang diklaim, atau memakai tautan singkat yang menyembunyikan tujuan.",
                "Tanda lain adalah permintaan data yang tidak masuk akal, seperti kode OTP, PIN, atau kata sandi. Lembaga resmi tidak akan meminta data itu lewat chat. Kesalahan ketik, bahasa yang kaku, dan lampiran tak terduga juga patut dicurigai.",
                "Di komputer, kamu bisa mengarahkan kursor ke tautan tanpa menekannya untuk melihat alamat tujuan. Di HP, tekan dan tahan tautan untuk melihat alamat lengkapnya, lalu periksa apakah nama situsnya benar-benar sama."
            ),
            example = "Kamu mendapat email dari \"support@bank-sejahtera-id.com\" yang mengaku dari Bank Sejahtera, minta kamu \"memperbarui data\" dalam 1 jam. Alamat resmi banknya ternyata bank-sejahtera.co.id. Perbedaan kecil di alamat itu adalah petunjuk bahwa email tersebut palsu.",
            tips = listOf(
                "Periksa alamat pengirim dan alamat tujuan tautan, bukan hanya nama yang tampil.",
                "Jangan pernah memberikan OTP, PIN, atau kata sandi kepada siapa pun, termasuk yang mengaku petugas.",
                "Waspadai tautan singkat dan lampiran dari pengirim yang tidak kamu harapkan.",
                "Cari situs atau kontak resmi lembaga itu sendiri untuk memastikan kabarnya."
            ),
            recap = "Ciri utama phishing: mendesak, pengirim janggal, tautan tidak cocok, dan meminta data rahasia. Periksa dulu sebelum menekan."
        ),
        LearningMaterial(
            id = "phishing_3",
            categoryId = "phishing",
            title = "Langkah Jika Terlanjur Menekan Tautan Phishing",
            summary = "Apa yang perlu dilakukan dengan tenang dan berurutan.",
            readMinutes = 5,
            body = listOf(
                "Kalau terlanjur menekan tautan atau mengisi data, tetap tenang. Bertindak cepat dan berurutan sering kali bisa membatasi kerugian.",
                "Jika kamu hanya membuka tautan tanpa mengisi apa pun, tutup halamannya, jangan unduh apa pun, dan hapus pesan tersebut. Jalankan pemindaian keamanan di HP bila ada.",
                "Jika kamu sudah mengisi kata sandi, segera ganti kata sandi akun itu lewat situs atau aplikasi resmi. Ganti juga di akun lain yang memakai kata sandi sama, lalu aktifkan verifikasi dua langkah.",
                "Jika kamu memberikan data perbankan, kode OTP, atau PIN, segera hubungi bank lewat nomor resmi untuk memblokir akses dan memeriksa transaksi. Simpan bukti seperti tangkapan layar pesan dan tautan untuk laporan."
            ),
            example = "Dina menerima pesan \"paket tertahan\" dan mengisi nama, nomor HP, serta kata sandi emailnya di sebuah situs. Beberapa menit kemudian ia sadar itu palsu. Dina langsung mengganti kata sandi emailnya, mengaktifkan verifikasi dua langkah, lalu memeriksa apakah ada email masuk yang mencurigakan.",
            tips = listOf(
                "Tutup halaman dan jangan memasukkan data lagi.",
                "Ganti kata sandi akun yang terdampak dan akun lain dengan kata sandi sama.",
                "Hubungi bank atau penyedia layanan lewat kontak resmi bila data keuangan terlibat.",
                "Simpan bukti, beri tahu orang terdekat, dan laporkan pesan phishing agar korban lain terhindar."
            ),
            recap = "Tenang, ganti kata sandi, amankan akun keuangan lewat jalur resmi, simpan bukti, dan laporkan. Semakin cepat bertindak, semakin kecil dampaknya."
        ),
        LearningMaterial(
            id = "akun_1",
            categoryId = "akun",
            title = "Verifikasi Dua Langkah (2FA)",
            summary = "Lapisan pengaman tambahan agar akun tetap aman walau sandi bocor.",
            readMinutes = 4,
            body = listOf(
                "Verifikasi dua langkah (two-factor authentication atau 2FA) meminta bukti kedua selain kata sandi saat masuk. Jadi, walau kata sandimu diketahui orang lain, ia masih butuh langkah kedua untuk masuk.",
                "Langkah kedua bisa berupa kode dari aplikasi autentikator, notifikasi di HP yang sudah terdaftar, kunci keamanan, atau kode lewat SMS. Aplikasi autentikator dan kunci keamanan umumnya lebih aman daripada SMS.",
                "Aktifkan 2FA lebih dulu pada akun paling penting: email utama, akun media sosial, akun e-wallet atau perbankan, dan akun belajar. Email utama paling penting karena dipakai untuk memulihkan akun lain.",
                "Saat mengaktifkan, simpan kode cadangan (backup codes) di tempat aman, misalnya dicetak atau disimpan di tempat terpisah dari HP."
            ),
            example = "Kata sandi email Andi bocor dari sebuah situs yang diretas. Karena 2FA aktif, orang yang mencoba masuk diminta kode dari HP Andi dan gagal. Andi hanya perlu mengganti kata sandinya.",
            tips = listOf(
                "Aktifkan 2FA di email utama terlebih dahulu.",
                "Pilih aplikasi autentikator bila tersedia, SMS hanya jika tidak ada pilihan lain.",
                "Simpan kode cadangan di tempat aman dan jangan difoto lalu dibagikan.",
                "Jangan membagikan kode 2FA kepada siapa pun, walau dia mengaku petugas."
            ),
            recap = "2FA menambah lapisan pengaman setelah kata sandi. Aktifkan di akun penting dan jaga kode kamu tetap rahasia."
        ),
        LearningMaterial(
            id = "akun_2",
            categoryId = "akun",
            title = "Menjaga Akun di Perangkat dan Wi-Fi Publik",
            summary = "Kebiasaan aman saat memakai HP, laptop bersama, dan Wi-Fi umum.",
            readMinutes = 5,
            body = listOf(
                "Akun aman bukan hanya soal kata sandi. Perangkat yang kamu pakai juga ikut menentukan. HP tanpa kunci layar, aplikasi dari sumber tidak jelas, atau sistem yang jarang diperbarui memberi celah bagi pihak lain.",
                "Pasang kunci layar (PIN, pola, atau sidik jari), perbarui sistem dan aplikasi secara berkala, dan unduh aplikasi hanya dari toko resmi. Periksa izin yang diminta aplikasi: aplikasi senter tidak perlu mengakses kontak.",
                "Wi-Fi publik di kafe atau kampus praktis, tetapi tidak selalu aman karena bisa dipasang pihak lain yang menyamar. Hindari membuka akun penting atau transaksi keuangan di sana. Jika terpaksa, pakai data seluler atau pastikan situs memakai HTTPS.",
                "Di komputer bersama, selalu keluar (logout) setelah selesai, jangan menyimpan kata sandi di peramban, dan pakai mode penyamaran jika perlu."
            ),
            example = "Rani mengerjakan tugas di komputer lab dan lupa logout dari emailnya. Orang berikutnya yang memakai komputer itu bisa membuka emailnya. Sejak itu Rani selalu logout dan menutup peramban sebelum pergi.",
            tips = listOf(
                "Aktifkan kunci layar dan perbarui sistem serta aplikasi.",
                "Unduh aplikasi hanya dari toko resmi dan periksa izinnya.",
                "Hindari transaksi penting lewat Wi-Fi publik.",
                "Selalu logout di perangkat bersama dan jangan simpan kata sandi di sana."
            ),
            recap = "Jaga perangkat dan koneksi sama seriusnya dengan menjaga kata sandi. Kunci layar, pembaruan, aplikasi resmi, dan logout adalah kebiasaan dasarnya."
        ),
        LearningMaterial(
            id = "akun_3",
            categoryId = "akun",
            title = "Mengenali dan Mengatasi Akun yang Diretas",
            summary = "Tanda akun diambil alih dan langkah pemulihannya.",
            readMinutes = 5,
            body = listOf(
                "Akun yang diretas bisa menimbulkan kerugian bila tidak segera ditangani. Karena itu, kenali tanda-tandanya sejak awal.",
                "Tandanya antara lain: ada notifikasi masuk dari perangkat atau lokasi yang tidak kamu kenal, kata sandi tiba-tiba tidak bisa dipakai, ada pesan atau unggahan yang bukan kamu yang kirim, email pengaturan ulang yang tidak kamu minta, atau pengaturan akun berubah.",
                "Langkah awal: jika masih bisa masuk, segera ganti kata sandi, keluarkan semua perangkat yang terhubung (log out dari semua sesi), dan aktifkan 2FA. Jika tidak bisa masuk, pakai fitur pemulihan akun resmi dari penyedia layanan.",
                "Beri tahu teman dan keluarga bila akunmu dipakai untuk meminta uang, agar mereka tidak tertipu. Periksa juga akun lain yang kata sandinya sama, lalu ganti semuanya."
            ),
            example = "Bagas melihat email notifikasi bahwa akun media sosialnya dibuka dari kota lain. Ia segera mengganti kata sandi, memilih keluar dari semua perangkat, mengaktifkan 2FA, lalu memberi tahu temannya agar tidak membalas pesan aneh dari akunnya.",
            tips = listOf(
                "Periksa riwayat masuk dan perangkat terhubung secara berkala.",
                "Segera ganti kata sandi dan keluar dari semua sesi saat ada kejanggalan.",
                "Gunakan fitur pemulihan resmi jika akun sudah tidak bisa dibuka.",
                "Beri tahu kontakmu agar tidak ikut menjadi korban."
            ),
            recap = "Kenali tanda akun diretas, ganti sandi, keluarkan semua sesi, aktifkan 2FA, dan kabari kontakmu."
        ),
        LearningMaterial(
            id = "data_1",
            categoryId = "data",
            title = "Apa Saja yang Termasuk Data Pribadi?",
            summary = "Mengenali data yang perlu dijaga dan alasannya.",
            readMinutes = 4,
            body = listOf(
                "Data pribadi adalah informasi yang bisa mengenali atau menghubungkan ke dirimu. Contohnya nama lengkap, tanggal lahir, alamat, nomor HP, alamat email, nomor KTP, foto wajah, dan data akun.",
                "Ada juga data yang lebih sensitif, seperti data kesehatan, data keuangan, sidik jari, dan lokasi real-time. Kebocoran data jenis ini dampaknya lebih besar karena sulit diganti dan bisa disalahgunakan.",
                "Data yang tampak sepele bisa berbahaya bila digabungkan. Nama, tanggal lahir, dan nama ibu kandung, misalnya, sering dipakai untuk memverifikasi identitas, sehingga penipu bisa menyamar sebagai kamu.",
                "Di Indonesia, perlindungan data pribadi diatur dalam Undang-Undang Pelindungan Data Pribadi (UU PDP) yang memberi hak kepada pemilik data."
            ),
            example = "Seseorang mengunggah foto tiket konser lengkap dengan kode batang dan nama pemilik. Orang lain bisa memakai kode itu, atau memakai namanya untuk menyusun penipuan yang tampak meyakinkan.",
            tips = listOf(
                "Anggap data yang unik bagi kamu sebagai barang berharga.",
                "Bagikan hanya data yang benar-benar diperlukan.",
                "Jangan mengunggah foto KTP, tiket, atau dokumen tanpa menutup bagian sensitifnya.",
                "Hati-hati menggabungkan banyak data dalam satu unggahan publik."
            ),
            recap = "Data pribadi mencakup banyak hal, dan gabungan data kecil bisa dipakai untuk menipu. Bagikan seperlunya."
        ),
        LearningMaterial(
            id = "data_2",
            categoryId = "data",
            title = "Mengatur Privasi di Media Sosial",
            summary = "Pengaturan sederhana agar kamu mengontrol siapa yang melihat unggahanmu.",
            readMinutes = 5,
            body = listOf(
                "Media sosial membuat kita mudah berbagi, tetapi juga mudah terlalu terbuka. Atur dulu siapa yang boleh melihat profil dan unggahanmu: publik, teman saja, atau kelompok tertentu.",
                "Periksa informasi yang tampil di profil, seperti nomor HP, tanggal lahir lengkap, sekolah atau kampus, dan alamat. Tidak semuanya perlu terlihat orang asing. Matikan atau batasi penandaan lokasi pada foto.",
                "Berpikirlah sebelum mengunggah: foto rumah, kendaraan lengkap dengan plat, atau jadwal harian bisa memberi petunjuk bagi orang yang berniat jahat. Unggahan yang sudah tersebar sulit ditarik kembali.",
                "Terima permintaan pertemanan dengan hati-hati. Akun palsu sering dipakai untuk mengumpulkan informasi sebelum menipu."
            ),
            example = "Salsa mengunggah foto liburan dengan tulisan \"rumah kosong seminggu\". Orang yang melihat unggahan publik itu tahu rumahnya sedang kosong. Sejak itu Salsa membatasi unggahan ke teman dekat dan menceritakan liburan setelah pulang.",
            tips = listOf(
                "Pilih pengaturan akun pribadi atau teman saja jika memungkinkan.",
                "Kurangi informasi sensitif di profil.",
                "Matikan lokasi otomatis pada foto dan unggahan.",
                "Hanya terima permintaan pertemanan dari orang yang kamu kenal."
            ),
            recap = "Kontrol siapa yang melihat unggahanmu, kurangi info sensitif di profil, dan pikir dua kali sebelum mengunggah."
        ),
        LearningMaterial(
            id = "data_3",
            categoryId = "data",
            title = "Berbagi Data dengan Aman: Aplikasi, Formulir, dan Dokumen",
            summary = "Cara bijak saat aplikasi atau formulir meminta datamu.",
            readMinutes = 5,
            body = listOf(
                "Banyak aplikasi dan formulir online meminta data. Tidak semua permintaan itu wajar. Biasakan bertanya: untuk apa data ini dibutuhkan, dan siapa yang akan memakainya?",
                "Baca sekilas kebijakan privasi dan izin aplikasi. Jika aplikasi permainan meminta akses kontak, pesan, atau lokasi tanpa alasan jelas, lebih baik ditolak atau jangan dipasang.",
                "Saat harus mengirim foto dokumen seperti KTP, tambahkan keterangan tujuan dan tanggal di foto (misalnya \"Untuk pendaftaran X, 5 Des 2026\") agar tidak mudah dipakai untuk keperluan lain. Kirim hanya lewat saluran resmi.",
                "Waspadai formulir dari tautan yang disebar di grup chat. Pastikan formulir itu benar-benar dari pihak yang kamu kenal, dan jangan isi data yang tidak relevan, seperti PIN atau kode OTP."
            ),
            example = "Ketika mendaftar lomba, Tio diminta mengirim foto KTP lewat chat pribadi panitia. Ia menutup nomor yang tidak diperlukan, menambahkan keterangan \"khusus untuk lomba X\", dan memastikan nomor panitia sama dengan yang tertera di akun resmi penyelenggara.",
            tips = listOf(
                "Tanyakan tujuan setiap permintaan data.",
                "Tolak izin aplikasi yang tidak relevan dengan fungsinya.",
                "Beri keterangan tujuan pada foto dokumen dan kirim lewat jalur resmi.",
                "Jangan mengisi PIN, OTP, atau kata sandi di formulir apa pun."
            ),
            recap = "Bagikan data hanya jika tujuannya jelas dan saluran resminya tepat. Tolak izin dan permintaan yang berlebihan."
        ),
        LearningMaterial(
            id = "password_1",
            categoryId = "password",
            title = "Ciri Kata Sandi yang Kuat",
            summary = "Apa yang membuat kata sandi sulit ditebak.",
            readMinutes = 4,
            body = listOf(
                "Kata sandi kuat adalah kata sandi yang sulit ditebak orang maupun program pencoba. Faktor terpenting adalah panjang. Semakin panjang, semakin banyak kemungkinan yang harus dicoba penyerang.",
                "Gunakan minimal 12 karakter jika memungkinkan, dan hindari informasi pribadi seperti nama, tanggal lahir, atau nomor HP yang mudah ditebak. Hindari juga kata sandi umum seperti 123456, password, atau qwerty.",
                "Menambah huruf besar, angka, dan simbol membantu, tetapi jangan hanya mengganti huruf menjadi angka (misalnya a menjadi 4). Pola semacam itu sudah dikenal penyerang.",
                "Yang tak kalah penting: setiap akun harus punya kata sandi berbeda. Jika satu situs bocor, penyerang akan mencoba kata sandi yang sama di akun lain."
            ),
            example = "Budi memakai \"budi2004\" di semua akunnya. Ketika sebuah forum kecil bocor, penyerang mencoba kata sandi itu di email dan media sosial Budi, dan berhasil masuk. Kalau setiap akun punya kata sandi berbeda, kebocoran itu tidak merambat.",
            tips = listOf(
                "Pakai kata sandi yang panjang, sebaiknya 12 karakter atau lebih.",
                "Jangan memakai nama, tanggal lahir, atau pola mudah.",
                "Gunakan kata sandi berbeda untuk setiap akun.",
                "Ganti kata sandi bila ada kabar kebocoran atau kejanggalan."
            ),
            recap = "Panjang dan unik adalah kunci. Hindari data pribadi dan jangan memakai ulang kata sandi."
        ),
        LearningMaterial(
            id = "password_2",
            categoryId = "password",
            title = "Passphrase dan Pengelola Kata Sandi",
            summary = "Cara mudah mengingat sandi panjang dan menyimpannya dengan aman.",
            readMinutes = 5,
            body = listOf(
                "Passphrase adalah kata sandi berupa rangkaian beberapa kata acak yang mudah diingat tetapi panjang, misalnya \"kopi-hujan-sepeda-biru\". Rangkaian empat kata atau lebih yang benar-benar acak umumnya jauh lebih sulit ditebak daripada satu kata pendek yang dibumbui simbol.",
                "Namun kamu tidak perlu mengingat puluhan kata sandi. Pengelola kata sandi (password manager) menyimpan semua kata sandi dalam brankas terenkripsi yang dibuka dengan satu kata sandi utama. Ia juga bisa membuat kata sandi acak yang kuat untuk setiap akun.",
                "Kata sandi utama itulah yang harus paling kuat dan jangan pernah dibagikan. Aktifkan juga 2FA untuk akun pengelola kata sandimu.",
                "Jika belum memakai pengelola, minimal catat kata sandi di tempat yang aman, bukan di catatan terbuka di HP atau kertas yang ditempel di meja."
            ),
            example = "Maya mulai memakai pengelola kata sandi. Ia hanya menghafal satu passphrase panjang untuk brankasnya, sementara akun lain memakai kata sandi acak yang dibuat otomatis. Sekarang ia tidak perlu lagi memakai sandi yang sama di banyak akun.",
            tips = listOf(
                "Buat passphrase dari 4 kata acak atau lebih, bukan kutipan terkenal.",
                "Pertimbangkan pengelola kata sandi yang terpercaya.",
                "Lindungi kata sandi utama dengan 2FA.",
                "Jangan menyimpan kata sandi di tempat yang mudah dilihat orang lain."
            ),
            recap = "Passphrase panjang mudah diingat. Pengelola kata sandi membuat setiap akun punya sandi unik tanpa harus menghafal semuanya."
        ),
        LearningMaterial(
            id = "password_3",
            categoryId = "password",
            title = "Kesalahan Umum dalam Memakai Kata Sandi",
            summary = "Kebiasaan yang sering dianggap sepele padahal berisiko.",
            readMinutes = 4,
            body = listOf(
                "Beberapa kesalahan sangat sering terjadi. Pertama, memakai kata sandi yang sama di banyak akun. Kedua, memakai kata sandi yang mudah ditebak seperti nama, tanggal lahir, atau urutan angka.",
                "Ketiga, membagikan kata sandi lewat chat, bahkan kepada teman dekat. Pesan chat bisa tersimpan di perangkat lain atau dilihat orang lain. Keempat, menulis kata sandi di tempat terbuka seperti catatan di HP tanpa kunci atau kertas di meja.",
                "Kelima, menyimpan kata sandi di perangkat bersama atau mengisi otomatis di komputer umum. Keenam, mengabaikan notifikasi keamanan dan tidak pernah memeriksa apakah akunnya ada dalam kebocoran data.",
                "Kabar baiknya, semua kesalahan ini mudah diperbaiki. Mulai dari akun terpenting dulu, lalu lanjutkan perlahan satu per satu."
            ),
            example = "Intan meminjamkan kata sandi akun streaming kepada temannya, lalu temannya membagikannya lagi ke orang lain. Akhirnya akun itu dipakai banyak orang dan kata sandinya dipakai juga di akun lain milik Intan. Setelah sadar, Intan mengganti semuanya dan berhenti berbagi kata sandi.",
            tips = listOf(
                "Mulailah mengganti kata sandi dari akun paling penting.",
                "Jangan mengirim kata sandi lewat chat.",
                "Jangan simpan sandi di perangkat bersama.",
                "Perhatikan notifikasi keamanan dari penyedia layanan."
            ),
            recap = "Hindari memakai ulang, membagikan, dan menaruh kata sandi sembarangan. Perbaiki bertahap mulai dari akun terpenting."
        ),
        LearningMaterial(
            id = "penipuan_1",
            categoryId = "penipuan",
            title = "Modus Penipuan Lewat Chat dan Telepon",
            summary = "Pola penipuan yang sering memanfaatkan rasa panik dan rasa senang.",
            readMinutes = 5,
            body = listOf(
                "Penipuan lewat chat dan telepon biasanya memakai satu dari beberapa pola. Pertama, mengaku sebagai pihak berwenang atau petugas bank dan mengatakan ada masalah di akunmu. Kedua, mengabarkan kamu menang hadiah atau undian, lalu meminta biaya administrasi. Ketiga, berpura-pura sebagai keluarga atau teman yang sedang butuh uang mendesak.",
                "Pola lain adalah tawaran kerja paruh waktu dengan imbalan besar yang meminta setoran lebih dulu, atau permintaan mengirim kode OTP dengan alasan \"verifikasi\". Semua pola ini punya kesamaan: membuatmu panik atau tergiur, lalu menyuruhmu bertindak cepat dan merahasiakannya.",
                "Pertahanan terbaik adalah memutus alur yang mereka atur. Tutup telepon, jangan membalas pesan, lalu hubungi pihak yang disebut lewat kontak resmi yang kamu cari sendiri."
            ),
            example = "Seseorang menelepon mengaku petugas bank, mengatakan ada transaksi mencurigakan dan meminta kode OTP untuk \"membatalkannya\". Kode OTP justru dipakai untuk memindahkan uang. Bank asli tidak akan pernah meminta OTP lewat telepon.",
            tips = listOf(
                "Jangan pernah memberikan OTP, PIN, atau kata sandi kepada siapa pun.",
                "Verifikasi dengan menghubungi pihak terkait lewat nomor resmi.",
                "Curigai hadiah atau pekerjaan yang meminta uang di muka.",
                "Jika ada kabar keluarga butuh uang, hubungi langsung orangnya lewat nomor yang kamu simpan."
            ),
            recap = "Penipu mengandalkan rasa panik dan tergiur. Putus alurnya, verifikasi lewat jalur resmi, dan jangan beri kode rahasia."
        ),
        LearningMaterial(
            id = "penipuan_2",
            categoryId = "penipuan",
            title = "Penipuan Belanja Online dan Investasi Bodong",
            summary = "Cara mengenali toko palsu dan tawaran untung besar yang tidak masuk akal.",
            readMinutes = 6,
            body = listOf(
                "Di belanja online, penipu membuat toko palsu atau akun penjual dengan harga jauh di bawah pasaran, lalu menghilang setelah menerima pembayaran. Ada juga modus pembeli palsu yang mengirim bukti transfer palsu agar barang dikirim lebih dulu.",
                "Tanda toko mencurigakan: harga terlalu murah, ulasan sedikit atau terlihat seragam, penjual memaksa pindah ke chat pribadi atau meminta transfer langsung ke rekening pribadi, dan alamat atau kontak tidak jelas. Gunakan metode pembayaran yang dilindungi platform, seperti rekening bersama atau fitur pembayaran resmi marketplace.",
                "Investasi bodong menjanjikan keuntungan besar, cepat, dan tanpa risiko. Itu tidak wajar karena imbal hasil yang tinggi selalu datang bersama risiko tinggi. Periksa apakah pihak penyelenggara terdaftar dan diawasi lembaga resmi sebelum menaruh uang, dan jangan tergiur testimoni di media sosial."
            ),
            example = "Rafi melihat iklan HP baru dengan harga separuh dari toko lain. Penjual meminta transfer langsung ke rekening pribadi dan menolak pakai fitur rekening bersama. Rafi membatalkan pembelian dan mencari toko resmi lain.",
            tips = listOf(
                "Bandingkan harga dan periksa riwayat serta ulasan penjual.",
                "Gunakan pembayaran lewat platform, jangan transfer ke rekening pribadi bila bisa dihindari.",
                "Waspadai janji untung besar, cepat, dan pasti.",
                "Pastikan lembaga investasi terdaftar dan diawasi lembaga resmi sebelum menyetor uang."
            ),
            recap = "Harga terlalu murah dan untung terlalu besar adalah tanda bahaya. Pakai pembayaran yang dilindungi dan periksa legalitas lebih dulu."
        ),
        LearningMaterial(
            id = "penipuan_3",
            categoryId = "penipuan",
            title = "Cara Memeriksa Informasi dan Melapor",
            summary = "Membiasakan cek fakta dan tahu ke mana harus melapor.",
            readMinutes = 5,
            body = listOf(
                "Sebelum percaya atau meneruskan suatu kabar, periksa dulu. Siapa yang menyebarkannya? Apakah ada sumber resmi yang menyampaikan hal serupa? Apakah gambar atau tangkapan layarnya bisa ditelusuri asalnya? Kabar yang heboh dan memancing emosi layak dicurigai.",
                "Untuk pesan yang mengaku dari lembaga, cari kontak lembaga itu sendiri di situs atau aplikasi resminya, jangan memakai nomor atau tautan dari pesan. Hati-hati juga, karena ada situs palsu yang meniru layanan pengaduan resmi, jadi pastikan alamat situs berasal dari lembaga yang sebenarnya.",
                "Jika sudah menjadi korban penipuan keuangan, segera hubungi bank atau penyedia dompet digital agar akun penerima bisa ditindak, dan laporkan ke kanal resmi seperti Indonesia Anti-Scam Centre (IASC) yang dikelola OJK bersama pihak terkait, serta ke kepolisian bila perlu. Siapkan bukti: tangkapan layar, nomor rekening, dan waktu kejadian.",
                "Semakin cepat laporan masuk, semakin besar peluang dana tertahan. Jangan malu melapor, karena laporanmu membantu orang lain terhindar."
            ),
            example = "Sinta menerima pesan berantai tentang bantuan pemerintah dengan tautan pendaftaran. Sebelum meneruskan, ia mencari informasinya di situs resmi instansi terkait dan tidak menemukannya. Sinta tidak meneruskan pesan itu dan memberi tahu grup keluarganya bahwa itu kemungkinan penipuan.",
            tips = listOf(
                "Cek sumber dan cari informasi yang sama di situs resmi sebelum percaya.",
                "Jangan menyebarkan kabar yang belum dipastikan.",
                "Segera hubungi bank atau penyedia layanan bila terlanjur mengirim uang.",
                "Laporkan lewat kanal resmi dan simpan semua bukti."
            ),
            recap = "Cek sebelum percaya dan sebelum membagikan. Jika menjadi korban, bertindak cepat: hubungi bank, kumpulkan bukti, dan laporkan lewat kanal resmi."
        )
    )
}
