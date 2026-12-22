package com.ahmadawalludin.digisafe.ui.learn

import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.ahmadawalludin.digisafe.R

const val ARG_MATERIAL_ID = "materialId"

/**
 * Membuka halaman detail materi dari Beranda, Belajar, atau dari detail materi lain.
 * [replaceCurrent] = true mengganti detail yang sedang tampil, sehingga tombol Kembali
 * tetap menuju daftar (bukan menumpuk detail demi detail).
 */
fun Fragment.openMaterial(materialId: String, replaceCurrent: Boolean = false) {
    val nav = findNavController()
    val current = nav.currentDestination?.id
    val allowed = if (replaceCurrent) {
        current == R.id.materialDetailFragment
    } else {
        // Cegah ketukan ganda: hanya dari Beranda atau Belajar
        current == R.id.homeFragment || current == R.id.learnFragment
    }
    if (!allowed) return

    val options = NavOptions.Builder()
        .setEnterAnim(R.anim.ds_slide_in_right)
        .setExitAnim(R.anim.ds_slide_out_left)
        .setPopEnterAnim(R.anim.ds_slide_in_left)
        .setPopExitAnim(R.anim.ds_slide_out_right)
    if (replaceCurrent) options.setPopUpTo(R.id.materialDetailFragment, true)

    nav.navigate(R.id.materialDetailFragment, bundleOf(ARG_MATERIAL_ID to materialId), options.build())
}
