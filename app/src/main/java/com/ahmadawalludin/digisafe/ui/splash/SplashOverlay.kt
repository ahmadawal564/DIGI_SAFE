package com.ahmadawalludin.digisafe.ui.splash

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import com.ahmadawalludin.digisafe.R

/**
 * Lanjutan splash screen sistem. Hanya dibuat satu kali saat aplikasi dibuka.
 *
 * Urutan: logo (sama dengan splash sistem) -> nama dan tagline muncul ->
 * tahan sebentar -> memudar menampilkan Beranda. Layar bisa disentuh untuk
 * melewati splash.
 */
class SplashOverlay(private val activity: Activity) {

    private var overlay: View? = null

    fun show() {
        if (overlay != null) return

        val view = LayoutInflater.from(activity).inflate(R.layout.view_splash_overlay, null)
        activity.addContentView(
            view,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        overlay = view

        // Nama dan tagline masuk dari bawah sambil memudar masuk
        val brand = view.findViewById<View>(R.id.splash_brand_group)
        brand.alpha = 0f
        brand.translationY = BRAND_OFFSET_DP * activity.resources.displayMetrics.density
        brand.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(BRAND_DELAY_MS)
            .setDuration(BRAND_DURATION_MS)
            .setInterpolator(DecelerateInterpolator())
            .start()

        // Setelah ditahan sebentar, seluruh splash memudar
        fadeOut(HOLD_MS)

        // Sentuh layar untuk melewati splash
        view.setOnClickListener { fadeOut(0L) }
    }

    /** Dipanggil saat Activity dihancurkan agar tidak ada animasi yang tertinggal. */
    fun cancel() {
        overlay?.animate()?.cancel()
        remove()
    }

    private fun fadeOut(startDelayMs: Long) {
        val view = overlay ?: return
        view.animate().cancel()
        view.animate()
            .alpha(0f)
            .setStartDelay(startDelayMs)
            .setDuration(FADE_OUT_MS)
            .withEndAction { remove() }
            .start()
    }

    private fun remove() {
        val view = overlay ?: return
        (view.parent as? ViewGroup)?.removeView(view)
        overlay = null
    }

    private companion object {
        const val BRAND_OFFSET_DP = 16f
        const val BRAND_DELAY_MS = 150L
        const val BRAND_DURATION_MS = 450L
        const val HOLD_MS = 1500L
        const val FADE_OUT_MS = 300L
    }
}
