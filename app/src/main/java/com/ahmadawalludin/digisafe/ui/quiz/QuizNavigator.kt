package com.ahmadawalludin.digisafe.ui.quiz

import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.quiz.QuizRepository

const val ARG_QUIZ_ID = "quizId"

private fun slideOptions(): NavOptions.Builder = NavOptions.Builder()
    .setEnterAnim(R.anim.ds_slide_in_right)
    .setExitAnim(R.anim.ds_slide_out_left)
    .setPopEnterAnim(R.anim.ds_slide_in_left)
    .setPopExitAnim(R.anim.ds_slide_out_right)

/** Membuka katalog kuis dari Beranda atau Belajar. */
fun Fragment.openQuizCatalog() {
    val nav = findNavController()
    val current = nav.currentDestination?.id
    if (current != R.id.homeFragment && current != R.id.learnFragment) return
    nav.navigate(R.id.quizCatalogFragment, null, slideOptions().build())
}

/** Memulai kuis baru. [fromResult] = true saat menekan "Ulangi Kuis" di halaman hasil. */
fun Fragment.startQuiz(quizId: String, fromResult: Boolean = false) {
    val quiz = QuizRepository.quizById(quizId) ?: return
    val nav = findNavController()
    val current = nav.currentDestination?.id
    val expected = if (fromResult) R.id.quizResultFragment else R.id.quizCatalogFragment
    if (current != expected) return

    ViewModelProvider(requireActivity())[QuizViewModel::class.java].start(quiz)
    val options = slideOptions()
    if (fromResult) options.setPopUpTo(R.id.quizResultFragment, true)
    nav.navigate(R.id.quizFragment, bundleOf(ARG_QUIZ_ID to quizId), options.build())
}

/** Berpindah dari pengerjaan ke hasil. Halaman kuis dikeluarkan dari tumpukan. */
fun Fragment.showQuizResult() {
    val nav = findNavController()
    if (nav.currentDestination?.id != R.id.quizFragment) return
    val options = slideOptions().setPopUpTo(R.id.quizFragment, true).build()
    nav.navigate(R.id.quizResultFragment, null, options)
}
