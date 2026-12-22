package com.ahmadawalludin.digisafe.ui.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.local.QuizHistoryStore
import com.ahmadawalludin.digisafe.data.quiz.QuizRepository
import com.ahmadawalludin.digisafe.data.quiz.QuizResult
import com.ahmadawalludin.digisafe.data.quiz.QuizScoring
import com.ahmadawalludin.digisafe.databinding.FragmentQuizHistoryDetailBinding
import com.ahmadawalludin.digisafe.databinding.ItemQuizReviewBinding

/** Detail SATU pengerjaan yang dipilih dari riwayat (bukan hasil terakhir). */
class QuizHistoryDetailFragment : Fragment() {

    private var _binding: FragmentQuizHistoryDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuizHistoryDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.buttonBack.setOnClickListener { findNavController().popBackStack() }

        val attemptId = arguments?.getLong(ARG_ATTEMPT_ID, 0L) ?: 0L
        // Dicari berdasarkan akun yang sedang masuk, jadi riwayat akun lain tidak bisa dibuka
        val attempt = QuizHistoryStore(requireContext()).byId(attemptId)
        val quiz = QuizRepository.quizById(attempt?.quizId)

        if (attempt == null || quiz == null || quiz.questions.size != attempt.answers.size) {
            binding.groupContent.visibility = View.GONE
            binding.textUnavailable.visibility = View.VISIBLE
            return
        }

        val result = QuizScoring.evaluate(quiz, attempt.answers.toIntArray())
        binding.textQuizTitle.text = quiz.title
        binding.textDate.text = formatDateTime(attempt.timestamp)
        binding.textScore.text = attempt.score.toString()
        binding.textCounts.text = getString(R.string.quiz_result_counts, result.correct, result.wrong)

        val (titleRes, bodyRes) = when (QuizScoring.verdict(attempt.score)) {
            QuizScoring.Verdict.EXCELLENT ->
                R.string.quiz_verdict_excellent_title to R.string.quiz_verdict_excellent_body
            QuizScoring.Verdict.GOOD ->
                R.string.quiz_verdict_good_title to R.string.quiz_verdict_good_body
            QuizScoring.Verdict.NEEDS_PRACTICE ->
                R.string.quiz_verdict_low_title to R.string.quiz_verdict_low_body
        }
        binding.textVerdictTitle.setText(titleRes)
        binding.textVerdictBody.setText(bodyRes)
        bindReview(result)
    }

    private fun bindReview(result: QuizResult) {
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
