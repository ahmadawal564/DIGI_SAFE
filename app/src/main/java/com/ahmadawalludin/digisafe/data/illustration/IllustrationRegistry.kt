package com.ahmadawalludin.digisafe.data.illustration

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.ahmadawalludin.digisafe.R

/** Satu ilustrasi: gambar vektor lokal dan teks alternatifnya. */
data class Illustration(@DrawableRes val drawableRes: Int, @StringRes val descriptionRes: Int)

/** Peta id materi / id skenario ke ilustrasinya. Semua gambar ada di dalam aplikasi (tanpa internet). */
object IllustrationRegistry {

    private val materials: Map<String, Illustration> = mapOf(
        "phishing_1" to Illustration(R.drawable.illus_materi_phishing_1_apa_itu_phishing, R.string.illus_alt_materi_phishing_1),
        "phishing_2" to Illustration(R.drawable.illus_materi_phishing_2_ciri_pesan_phishing, R.string.illus_alt_materi_phishing_2),
        "phishing_3" to Illustration(R.drawable.illus_materi_phishing_3_langkah_terlanjur_klik, R.string.illus_alt_materi_phishing_3),
        "akun_1" to Illustration(R.drawable.illus_materi_akun_1_verifikasi_dua_langkah, R.string.illus_alt_materi_akun_1),
        "akun_2" to Illustration(R.drawable.illus_materi_akun_2_perangkat_dan_wifi_publik, R.string.illus_alt_materi_akun_2),
        "akun_3" to Illustration(R.drawable.illus_materi_akun_3_akun_diretas, R.string.illus_alt_materi_akun_3),
        "data_1" to Illustration(R.drawable.illus_materi_data_1_data_pribadi, R.string.illus_alt_materi_data_1),
        "data_2" to Illustration(R.drawable.illus_materi_data_2_privasi_media_sosial, R.string.illus_alt_materi_data_2),
        "data_3" to Illustration(R.drawable.illus_materi_data_3_berbagi_data_aman, R.string.illus_alt_materi_data_3),
        "password_1" to Illustration(R.drawable.illus_materi_password_1_kata_sandi_kuat, R.string.illus_alt_materi_password_1),
        "password_2" to Illustration(R.drawable.illus_materi_password_2_passphrase_pengelola, R.string.illus_alt_materi_password_2),
        "password_3" to Illustration(R.drawable.illus_materi_password_3_kesalahan_kata_sandi, R.string.illus_alt_materi_password_3),
        "penipuan_1" to Illustration(R.drawable.illus_materi_penipuan_1_penipuan_chat_telepon, R.string.illus_alt_materi_penipuan_1),
        "penipuan_2" to Illustration(R.drawable.illus_materi_penipuan_2_belanja_online_investasi, R.string.illus_alt_materi_penipuan_2),
        "penipuan_3" to Illustration(R.drawable.illus_materi_penipuan_3_cek_informasi_lapor, R.string.illus_alt_materi_penipuan_3),
    )

    private val scenarios: Map<String, Illustration> = mapOf(
        "phishing_sms" to Illustration(R.drawable.illus_simulasi_phishing_sms, R.string.illus_alt_sim_phishing_sms),
        "phishing_email" to Illustration(R.drawable.illus_simulasi_phishing_email, R.string.illus_alt_sim_phishing_email),
        "otp_login" to Illustration(R.drawable.illus_simulasi_otp_login, R.string.illus_alt_sim_otp_login),
        "otp_call" to Illustration(R.drawable.illus_simulasi_otp_call, R.string.illus_alt_sim_otp_call),
        "wifi_cafe" to Illustration(R.drawable.illus_simulasi_wifi_cafe, R.string.illus_alt_sim_wifi_cafe),
        "wifi_portal" to Illustration(R.drawable.illus_simulasi_wifi_portal, R.string.illus_alt_sim_wifi_portal),
        "palsu_teman" to Illustration(R.drawable.illus_simulasi_palsu_teman, R.string.illus_alt_sim_palsu_teman),
        "palsu_penjual" to Illustration(R.drawable.illus_simulasi_palsu_penjual, R.string.illus_alt_sim_palsu_penjual),
        "data_sosmed" to Illustration(R.drawable.illus_simulasi_data_sosmed, R.string.illus_alt_sim_data_sosmed),
        "data_ktp" to Illustration(R.drawable.illus_simulasi_data_ktp, R.string.illus_alt_sim_data_ktp),
    )

    fun forMaterial(materialId: String?): Illustration? = materials[materialId]

    fun forScenario(scenarioId: String?): Illustration? = scenarios[scenarioId]
}
