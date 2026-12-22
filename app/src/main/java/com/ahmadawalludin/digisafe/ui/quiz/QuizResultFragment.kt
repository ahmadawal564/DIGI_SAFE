package com.ahmadawalludin.digisafe.ui.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.quiz.QuizRepository
import com.ahmadawalludin.digisafe.data.quiz.QuizScoring
import com.ahmadawalludin.digisafe.databinding.FragmentQuizResultBinding
import com.ahmadawalludin.digisafe.databinding.ItemQuizReviewBinding

class QuizResultFragment : Fragment() {

    private var _binding: FragmentQuizResultBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuizResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val viewModel = ViewModelProvider(requireActivity())[QuizViewModel::class.java]
        val result = viewModel.result
        val quiz = QuizRepository.quizById(result?.quizId)
        if (result == null || quiz == null) {
            // Hasil hilang (mis. aplikasi dimatikan sistem): kembali ke katalog kuis
            view.post { if (isAdded) backToCatalog() }
            return
        }

        binding.textQuizTitle.text = quiz.title
        binding.textScore.text = result.score.toString()
        binding.textCounts.text = getString(R.string.quiz_result_counts, result.correct, result.wrong)

        val (titleRes, bodyRes) = when (QuizScoring.verdict(result.score)) {
            QuizScoring.Verdict.EXCELLENT ->
                R.string.quiz_verdict_excellent_title to R.string.quiz_verdict_excellent_body
            QuizScoring.Verdict.GOOD ->
                R.string.quiz_verdict_good_title to R.string.quiz_verdict_good_body
            QuizScoring.Verdict.NEEDS_PRACTICE ->
                R.string.quiz_verdict_low_title to R.string.quiz_verdict_low_body
        }
        binding.textVerdictTitle.setText(titleRes)
        binding.textVerdictBody.setText(bodyRes)

        val previousBest = viewModel.previousBest
        binding.textBest.text = when {
            previousBest == null -> getString(R.string.quiz_saved_first, viewModel.savedBest)
            result.score > previousBest -> getString(R.string.quiz_saved_new_best, viewModel.savedBest)
            else -> getString(R.string.quiz_saved_best, viewModel.savedBest)
        }

        bindReview(result)

        binding.buttonRetry.setOnClickListener { startQuiz(quiz.id, fromResult = true) }
        binding.buttonBackCatalog.setOnClickListener { backToCatalog() }
    }

    private fun bindReview(result: com.ahmadawalludin.digisafe.data.quiz.QuizResult) {
        val container = binding.containerReview
        container.removeAllViews()
        for ((index, item) in result.items.withIndex()) {
            val row = ItemQuizReviewBinding.inflate(layoutInflater, container, false)
            val question = item.question
            row.textNumber.text = getString(R.string.quiz_review_number, index + 1)
            row.badgeCorrect.visibility = if (item.isCorrect) View.VISIBLE else View.GONE
            row.badgeWrong.visibility = if (item.isAnswered && !item.isCorrect) View.VISIBLE else View.GONE
            row.badgeBlank.visibility = if (!item.isAnswered) View.VISIBLE else View.GONE
            row.textQuestion.text = question.text

            val yours = if (item.isAnswered) question.options[item.selectedIndex]
            else getString(R.string.quiz_review_not_answered)
            row.textYourAnswer.text = getString(R.string.quiz_review_yours, yours)
            row.textYourAnswer.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (item.isCorrect) R.color.ds_safe_dark else R.color.ds_danger_dark
                )
            )
            if (item.isCorrect) {
                row.textCorrectAnswer.visibility = View.GONE
            } else {
                row.textCorrectAnswer.visibility = View.VISIBLE
                row.textCorrectAnswer.text =
                    getString(R.string.quiz_review_correct, question.options[question.correctIndex])
            }
            row.textExplanation.text = question.explanation
            container.addView(row.root)
        }
    }

    private fun backToCatalog() {
        val nav = findNavController()
        if (!nav.popBackStack(R.id.quizCatalogFragment, false)) nav.popBackStack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
