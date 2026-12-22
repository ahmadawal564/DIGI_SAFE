# DIGI SAFE

Aplikasi Android edukasi keamanan digital: belajar materi, mengerjakan kuis, dan mencoba simulasi kasus
(phishing, keamanan akun/OTP, Wi-Fi publik, akun palsu/penipuan, perlindungan data pribadi).
Dibuat sebagai proyek mata kuliah **Project Mobile 1**.

- **Nama:** Ahmad Awalludin (kelas 4D, NPM 2459201046)
- **Kampus:** Universitas Muhammadiyah Kotabumi, program Sistem dan Teknologi Informasi

## Fitur
- Registrasi, login, dan logout dengan akun di server (kata sandi disimpan server hanya sebagai hash)
- Beranda, katalog **materi** (5 kategori, dengan ilustrasi), penanda materi selesai
- **Kuis** pilihan ganda (5 kategori) dengan pembahasan, nilai 0-100, riwayat, detail, dan rekap
- **Simulasi kasus** interaktif (10 skenario) dengan skor, penjelasan, riwayat, detail, dan rekap
- Profil dan pencapaian (badge) yang dihitung dari aktivitas belajar
- **Sinkronisasi ke server:** progres materi, riwayat kuis, dan riwayat simulasi tersimpan per akun dan
  dipulihkan saat login di perangkat lain. Tetap bisa dipakai tanpa internet; data dikirim saat online lagi.

## Teknologi
**Android:** Kotlin, XML Views (ViewBinding), MVVM sederhana, satu Activity + Fragment, Navigation Component 2.9.8,
Material Components 1.14.0, Retrofit 3.0.0, OkHttp 4.12.0, Gson, DataStore Preferences.
minSdk 24, compile/target SDK 37, AGP 9.4.1, Gradle 9.6.0.

**Server:** PHP 8.1+ (native, PDO), MySQL/MariaDB, dijalankan dengan XAMPP. Folder: [`server/`](server/).

## Struktur repository
```
app/          kode aplikasi Android
server/
  digi_safe_api/   REST API PHP (v1)
  sql/             skrip pembuat tabel database
```

## Cara menjalankan

### 1. Server (XAMPP)
1. Pasang XAMPP, jalankan **Apache** dan **MySQL**.
2. Salin folder `server/digi_safe_api` ke `C:\xampp\htdocs\digi_safe_api`.
3. Di phpMyAdmin, jalankan skrip dari folder `server/sql` berurutan:
   `00a` (hanya jika database `digi_safe` belum ada), `01`, `02`, `04`.
   Pada `02_buat_akun_database.sql`, ganti `GANTI_DENGAN_KATA_SANDI_ANDA` (2 tempat) dengan kata sandi buatan Anda.
4. Salin `config/config.example.php` menjadi `config/config.php`, lalu isi `'pass'` dengan kata sandi yang sama
   (sesuaikan juga `'port'` bila MySQL Anda bukan 3306). **`config.php` tidak diunggah ke GitHub.**
5. Uji di browser: `http://localhost/digi_safe_api/v1/health` harus menampilkan JSON dengan `"success":true`.

### 2. Aplikasi Android
1. Buka folder proyek ini di Android Studio, tunggu Gradle sync selesai.
2. Alamat server ada di `app/src/main/java/com/ahmadawalludin/digisafe/data/remote/ApiConfig.kt`:
   - **Emulator:** `http://10.0.2.2/digi_safe_api/v1/` (10.0.2.2 = komputer Anda)
   - **HP asli (satu Wi-Fi):** isi `PHONE_BASE_URL` dengan IP komputer Anda (`ipconfig`), lalu arahkan `BASE_URL` ke sana.
3. Jalankan (Run) di emulator atau HP. Daftar akun baru lalu login.

## Endpoint API (`/digi_safe_api/v1`)
| Method | Path | Fungsi |
|---|---|---|
| GET | `/health`, `/health/db` | Cek server dan database |
| POST | `/auth/register`, `/auth/login`, `/auth/logout` | Akun dan sesi (token) |
| GET | `/me` | Data akun yang login |
| GET / PUT | `/progress/materials`, `/progress/materials/{id}` | Progres materi |
| POST / GET | `/quiz/attempts`, `/quiz/attempts/{id}`, `/quiz/summary` | Riwayat kuis |
| POST / GET | `/simulation/attempts`, `/simulation/attempts/{id}` | Riwayat simulasi |
| GET | `/profile/summary` | Ringkasan profil |

Semua endpoint selain register/login/health memakai token (`Authorization: Bearer ...`). Pemilik data ditentukan
server dari token, aplikasi tidak pernah mengirim `user_id`. Setiap pengerjaan kuis/simulasi memiliki `clientUuid`
agar pengiriman ulang tidak membuat data ganda.

## Keamanan
- Kata sandi disimpan sebagai hash di server; aplikasi tidak menyimpan kata sandi.
- Token disimpan di DataStore, dan di server hanya hash token yang disimpan.
- Batas percobaan login (5 gagal/15 menit per email+IP, 20 gagal/15 menit per IP).
- `config/config.php` (kata sandi database) tidak termasuk di repository ini.
- Alamat `http://` biasa hanya untuk uji lokal; pemakaian sungguhan memerlukan HTTPS.

## Status
Diuji di emulator Pixel 4 (API 29). Penilaian di server memercayai skor dari aplikasi (tidak ada kunci jawaban di server),
sehingga nilai bukan bukti anti-curang.
