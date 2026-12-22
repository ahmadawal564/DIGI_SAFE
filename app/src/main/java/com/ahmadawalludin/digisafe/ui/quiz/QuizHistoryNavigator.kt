package com.ahmadawalludin.digisafe.ui.quiz

import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.ahmadawalludin.digisafe.R

const val ARG_ATTEMPT_ID = "attemptId"

private fun slide(): NavOptions = NavOptions.Builder()
    .setEnterAnim(R.anim.ds_slide_in_right)
    .setExitAnim(R.anim.ds_slide_out_left)
    .setPopEnterAnim(R.anim.ds_slide_in_left)
    .setPopExitAnim(R.anim.ds_slide_out_right)
    .build()

/** Dari Katalog Kuis ke Riwayat Kuis. */
fun Fragment.openQuizHistory() {
    val nav = findNavController()
    if (nav.currentDestination?.id != R.id.quizCatalogFragment) return
    nav.navigate(R.id.quizHistoryFragment, null, slide())
}

/** Dari Katalog Kuis ke Rekap Hasil Kuis. */
fun Fragment.openQuizRecap() {
    val nav = findNavController()
    if (nav.currentDestination?.id != R.id.quizCatalogFragment) return
    nav.navigate(R.id.quizRecapFragment, null, slide())
}

/** Dari Riwayat Kuis ke detail satu pengerjaan. */
fun Fragment.openAttemptDetail(attemptId: Long) {
    val nav = findNavController()
    if (nav.currentDestination?.id != R.id.quizHistoryFragment) return
    nav.navigate(R.id.quizHistoryDetailFragment, bundleOf(ARG_ATTEMPT_ID to attemptId), slide())
}
