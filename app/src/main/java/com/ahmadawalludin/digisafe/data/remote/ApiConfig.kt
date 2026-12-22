package com.ahmadawalludin.digisafe.data.remote

/**
 * Pengaturan alamat server API DIGI SAFE.
 *
 * CARA MENGGANTI ALAMAT: ubah SATU baris `BASE_URL` di bawah ini, lalu jalankan ulang aplikasi.
 *
 *  - Emulator Android Studio : EMULATOR_BASE_URL (10.0.2.2 = laptop Anda, JANGAN pakai localhost)
 *  - HP asli (satu Wi-Fi)    : PHONE_BASE_URL, isi IP laptop Anda (cek dengan `ipconfig`)
 *  - Server online (nanti)   : alamat https://... milik hosting Anda
 *
 * Jika Apache XAMPP Anda memakai port selain 80 (misalnya 8080), tulis portnya,
 * contoh: "http://192.168.100.7/digi_safe_api/v1/".
 */
object ApiConfig {

    /** Untuk emulator Android Studio. */
    const val EMULATOR_BASE_URL = "http://10.0.2.2/digi_safe_api/v1/"

    /** Untuk HP asli. Ganti 192.168.1.10 dengan IP laptop Anda. Alamat ini juga harus ditambahkan
     *  di app/src/debug/res/xml/network_security_config.xml agar HTTP diizinkan. */
    const val PHONE_BASE_URL = "http://192.168.100.7/digi_safe_api/v1/"

    /** Alamat yang dipakai aplikasi sekarang. */
    const val BASE_URL = PHONE_BASE_URL

    /** Batas waktu jaringan (detik). */
    const val CONNECT_TIMEOUT_SECONDS = 15L
    const val READ_TIMEOUT_SECONDS = 20L
    const val WRITE_TIMEOUT_SECONDS = 20L

    /** Retrofit mewajibkan alamat dasar diakhiri "/". Fungsi ini memastikannya. */
    fun normalizeBaseUrl(url: String): String {
        val clean = url.trim()
        require(clean.startsWith("http://") || clean.startsWith("https://")) {
            "Alamat server harus diawali http:// atau https://"
        }
        return if (clean.endsWith("/")) clean else "$clean/"
    }
}
