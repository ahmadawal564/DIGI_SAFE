package com.ahmadawalludin.digisafe.ui.common

import android.content.res.ColorStateList
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import com.ahmadawalludin.digisafe.R

/** ZIP 11: warna aksen per kategori (materi dan simulasi) agar kartu tidak seragam. */
data class Accent(
    @ColorRes val color: Int,
    @DrawableRes val tileBackground: Int,
    @DrawableRes val badgeBackground: Int,
    @ColorRes val badgeText: Int
)

object CategoryStyle {

    private val blue = Accent(R.color.ds_blue, R.drawable.bg_tile_blue, R.drawable.bg_badge_blue, R.color.ds_blue_dark)
    private val green = Accent(R.color.ds_safe, R.drawable.bg_tile_green, R.drawable.bg_badge_safe, R.color.ds_safe_dark)
    private val purple = Accent(R.color.ds_purple, R.drawable.bg_tile_purple, R.drawable.bg_badge_purple, R.color.ds_purple_dark)
    private val orange = Accent(R.color.ds_orange, R.drawable.bg_tile_orange, R.drawable.bg_badge_orange, R.color.ds_orange_dark)
    private val red = Accent(R.color.ds_danger, R.drawable.bg_tile_red, R.drawable.bg_badge_danger, R.color.ds_danger_dark)

    /** Id kategori materi: phishing, akun, data, password, penipuan. Id kategori simulasi: phishing, otp, wifi, palsu, data. */
    fun of(categoryId: String?): Accent = when (categoryId) {
        "phishing" -> blue
        "akun" -> purple
        "data" -> green
        "password" -> orange
        "penipuan" -> red
        "otp" -> orange
        "wifi" -> purple
        "palsu" -> red
        else -> blue
    }

    /** Aksen untuk tingkat kesulitan simulasi: Mudah hijau, Sedang oranye, Sulit merah. */
    fun ofDifficulty(label: String): Accent = when (label) {
        "Mudah" -> green
        "Sedang" -> orange
        else -> red
    }
}

/** Memberi ikon warna aksen: latar tile lembut dan ikon berwarna. */
fun ImageView.applyAccent(accent: Accent) {
    setBackgroundResource(accent.tileBackground)
    imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, accent.color))
}

/** Memberi label (badge) warna aksen. */
fun TextView.applyBadge(accent: Accent) {
    setBackgroundResource(accent.badgeBackground)
    setTextColor(ContextCompat.getColor(context, accent.badgeText))
}
