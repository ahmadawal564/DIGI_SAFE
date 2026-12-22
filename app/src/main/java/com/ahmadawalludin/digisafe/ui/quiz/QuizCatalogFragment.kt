package com.ahmadawalludin.digisafe.ui.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.ahmadawalludin.digisafe.MainActivity
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.local.QuizResultStore
import com.ahmadawalludin.digisafe.data.quiz.QuizRepository
import com.ahmadawalludin.digisafe.databinding.FragmentQuizCatalogBinding
import com.ahmadawalludin.digisafe.databinding.ItemQuizBinding
import com.ahmadawalludin.digisafe.ui.home.HomeLogic

class QuizCatalogFragment : Fragment() {

    private var _binding: FragmentQuizCatalogBinding? = null
    private val binding get() = _binding!!

    private lateinit var store: QuizResultStore

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuizCatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        store = QuizResultStore(requireContext())

        // Tab Materi | Kuis: "Kuis" sedang aktif, "Materi" membuka katalog materi
        binding.chipModeKuis.isChecked = true
        binding.chipModeMateri.setOnClickListener {
            (requireActivity() as? MainActivity)?.openTab(R.id.learnFragment)
        }

        binding.buttonHistory.setOnClickListener { openQuizHistory() }
        binding.buttonRecap.setOnClickListener { openQuizRecap() }
    }

    override fun onResume() {
        super.onResume()
        // Juga dipanggil saat kembali dari hasil kuis, agar status ikut diperbarui
        if (_binding == null) return
        binding.chipModeKuis.isChecked = true
        render()
    }

    private fun render() {
        val quizzes = QuizRepository.quizzes
        val done = store.completedCount()
        binding.textQuizSummary.text = getString(R.string.quiz_catalog_summary, done, quizzes.size)
        binding.progressQuizzes.setProgressCompat(HomeLogic.percent(done, quizzes.size), false)

        val container = binding.containerQuizzes
        container.removeAllViews()
        for (quiz in quizzes) {
            val row = ItemQuizBinding.inflate(layoutInflater, container, false)
            val record = store.get(quiz.id)
            row.imageIcon.setImageResource(quiz.iconRes)
            row.textTitle.text = quiz.title
            row.textDescription.text = quiz.description
            row.textMeta.text = getString(R.string.quiz_question_count, quiz.questions.size)
            if (record == null) {
                row.badgeNew.visibility = View.VISIBLE
                row.badgeDone.visibility = View.GONE
                row.textBest.visibility = View.GONE
                row.buttonStart.setText(R.string.quiz_start)
            } else {
                row.badgeNew.visibility = View.GONE
                row.badgeDone.visibility = View.VISIBLE
                row.textBest.visibility = View.VISIBLE
                row.textBest.text =
                    getString(R.string.quiz_best_info, record.bestScore, record.attempts)
                row.buttonStart.setText(R.string.quiz_retry)
            }
            val start = View.OnClickListener { startQuiz(quiz.id) }
            row.root.setOnClickListener(start)
            row.buttonStart.setOnClickListener(start)
            container.addView(row.root)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
