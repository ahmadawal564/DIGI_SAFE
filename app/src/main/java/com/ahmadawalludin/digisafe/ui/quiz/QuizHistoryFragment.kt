package com.ahmadawalludin.digisafe.ui.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.local.QuizHistoryStore
import com.ahmadawalludin.digisafe.data.local.QuizResultStore
import com.ahmadawalludin.digisafe.data.quiz.HistoryItem
import com.ahmadawalludin.digisafe.data.quiz.QuizHistoryLogic
import com.ahmadawalludin.digisafe.data.quiz.QuizRepository
import com.ahmadawalludin.digisafe.data.quiz.QuizScoring
import com.ahmadawalludin.digisafe.databinding.FragmentQuizHistoryBinding
import com.ahmadawalludin.digisafe.databinding.ItemQuizHistoryBinding

class QuizHistoryFragment : Fragment() {

    private var _binding: FragmentQuizHistoryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuizHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.buttonBack.setOnClickListener { findNavController().popBackStack() }
        render()
    }

    private fun render() {
        val quizzes = QuizRepository.quizzes
        val resultStore = QuizResultStore(requireContext())
        val records = quizzes.mapNotNull { q -> resultStore.get(q.id)?.let { q.id to it } }.toMap()
        val history = QuizHistoryStore(requireContext()).all()
        val items = QuizHistoryLogic.buildItems(quizzes.map { it.id }, records, history)

        val totalCount = items.sumOf {
            when (it) {
                is HistoryItem.Detailed -> 1
                is HistoryItem.Legacy -> it.count
            }
        }
        binding.textSummary.text = getString(R.string.history_summary, totalCount)
        binding.groupEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE

        val container = binding.containerHistory
        container.removeAllViews()
        for (item in items) {
            val row = ItemQuizHistoryBinding.inflate(layoutInflater, container, false)
            when (item) {
                is HistoryItem.Detailed -> bindDetailed(row, item)
                is HistoryItem.Legacy -> bindLegacy(row, item)
            }
            container.addView(row.root)
        }
    }

    private fun bindDetailed(row: ItemQuizHistoryBinding, item: HistoryItem.Detailed) {
        val attempt = item.attempt
        val quiz = QuizRepository.quizById(attempt.quizId)
        row.imageIcon.setImageResource(quiz?.iconRes ?: R.drawable.ic_cat_account)
        row.textTitle.text = quiz?.title ?: attempt.quizId
        row.textDate.text = formatDateTime(attempt.timestamp)
        row.textCounts.text =
            getString(R.string.history_counts, attempt.correct, attempt.total - attempt.correct)
        row.textScore.text = attempt.score.toString()

        val verdict = QuizScoring.verdict(attempt.score)
        row.badgeExcellent.visibility =
            if (verdict == QuizScoring.Verdict.EXCELLENT) View.VISIBLE else View.GONE
        row.badgeGood.visibility =
            if (verdict == QuizScoring.Verdict.GOOD) View.VISIBLE else View.GONE
        row.badgeLow.visibility =
            if (verdict == QuizScoring.Verdict.NEEDS_PRACTICE) View.VISIBLE else View.GONE

        row.root.setOnClickListener { openAttemptDetail(attempt.id) }
    }

    private fun bindLegacy(row: ItemQuizHistoryBinding, item: HistoryItem.Legacy) {
        val quiz = QuizRepository.quizById(item.quizId)
        row.imageIcon.setImageResource(quiz?.iconRes ?: R.drawable.ic_cat_account)
        row.textTitle.text = quiz?.title ?: item.quizId
        row.textDate.setText(R.string.history_legacy_date)
        row.textCounts.text = getString(R.string.history_legacy_counts, item.count)
        row.textScore.text = item.lastScore?.toString() ?: getString(R.string.history_score_unknown)
        row.badgeExcellent.visibility = View.GONE
        row.badgeGood.visibility = View.GONE
        row.badgeLow.visibility = View.GONE
        // Tidak ada rincian jawaban, jadi kartu ini tidak bisa dibuka
        row.root.isClickable = false
        row.root.isFocusable = false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
