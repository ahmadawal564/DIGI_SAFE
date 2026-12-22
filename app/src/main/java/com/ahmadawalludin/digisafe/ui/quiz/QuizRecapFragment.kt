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
import com.ahmadawalludin.digisafe.data.quiz.QuizHistoryLogic
import com.ahmadawalludin.digisafe.data.quiz.QuizRepository
import com.ahmadawalludin.digisafe.databinding.FragmentQuizRecapBinding
import com.ahmadawalludin.digisafe.databinding.ItemRecapBarBinding

class QuizRecapFragment : Fragment() {

    private var _binding: FragmentQuizRecapBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuizRecapBinding.inflate(inflater, container, false)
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
        val recap = QuizHistoryLogic.recap(quizzes.map { it.id }, records, history)

        val dash = getString(R.string.recap_none)
        binding.textTotalAttempts.text = recap.totalAttempts.toString()
        binding.textQuizzesDone.text =
            getString(R.string.recap_done_value, recap.quizzesDone, recap.quizzesTotal)
        binding.textAverage.text = recap.averageScore?.toString() ?: dash
        binding.textBest.text = recap.bestScore?.toString() ?: dash

        val top = QuizRepository.quizById(recap.topQuizId)
        binding.textTop.text = if (top != null && recap.bestScore != null) {
            getString(R.string.recap_top_value, top.title, recap.bestScore)
        } else {
            getString(R.string.recap_top_none)
        }
        binding.textEmptyNote.visibility = if (recap.totalAttempts == 0) View.VISIBLE else View.GONE

        // Batang nilai terbaik per kategori
        val container = binding.containerBars
        container.removeAllViews()
        for (quiz in quizzes) {
            val row = ItemRecapBarBinding.inflate(layoutInflater, container, false)
            val best = recap.bestByQuiz[quiz.id]
            row.textName.text = quiz.title
            row.textValue.text = best?.toString() ?: getString(R.string.recap_not_done)
            row.progressBar.setProgressCompat(best ?: 0, false)
            container.addView(row.root)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
