package com.ahmadawalludin.digisafe.ui.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.remote.ApiProvider
import com.ahmadawalludin.digisafe.data.quiz.Quiz
import com.ahmadawalludin.digisafe.data.quiz.QuizScoring
import com.ahmadawalludin.digisafe.databinding.FragmentQuizBinding
import com.ahmadawalludin.digisafe.databinding.ItemQuizOptionBinding
import com.ahmadawalludin.digisafe.ui.home.HomeLogic
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class QuizFragment : Fragment() {

    private var _binding: FragmentQuizBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: QuizViewModel
    private var quiz: Quiz? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQuizBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[QuizViewModel::class.java]

        val found = com.ahmadawalludin.digisafe.data.quiz.QuizRepository
            .quizById(arguments?.getString(ARG_QUIZ_ID))
        if (found == null) {
            view.post { if (isAdded) findNavController().popBackStack() }
            return
        }
        quiz = found
        // Aman jika halaman dipulihkan setelah aplikasi dimatikan sistem: mulai dari awal
        if (viewModel.quizId != found.id || viewModel.answers.size != found.questions.size) {
            viewModel.start(found)
        }

        binding.textQuizTitle.text = found.title
        binding.buttonClose.setOnClickListener { confirmExit() }
        binding.buttonPrev.setOnClickListener { goTo(viewModel.currentIndex - 1) }
        binding.buttonNext.setOnClickListener {
            if (viewModel.currentIndex >= found.questions.size - 1) {
                tryFinish(found)
            } else {
                goTo(viewModel.currentIndex + 1)
            }
        }
        // Tombol Back Android: tanya dulu agar jawaban tidak hilang tanpa sengaja
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() = confirmExit()
            }
        )
        render()
    }

    private fun goTo(index: Int) {
        val total = quiz?.questions?.size ?: return
        if (index < 0 || index >= total) return
        viewModel.currentIndex = index
        render()
    }

    private fun render() {
        val current = quiz ?: return
        val index = viewModel.currentIndex
        val total = current.questions.size
        val question = current.questions[index]

        binding.textQuestionNumber.text = getString(R.string.quiz_question_number, index + 1, total)
        binding.progressQuiz.setProgressCompat(HomeLogic.percent(index + 1, total), true)
        binding.textQuestion.text = question.text

        val container = binding.containerOptions
        container.removeAllViews()
        val selected = viewModel.answers[index]
        val density = resources.displayMetrics.density
        for ((optionIndex, option) in question.options.withIndex()) {
            val row = ItemQuizOptionBinding.inflate(layoutInflater, container, false)
            row.textLetter.text = ('A' + optionIndex).toString()
            row.textOption.text = option
            val isSelected = optionIndex == selected
            val card = row.root
            card.setCardBackgroundColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (isSelected) R.color.ds_light_blue else R.color.white
                )
            )
            card.strokeColor = ContextCompat.getColor(
                requireContext(),
                if (isSelected) R.color.ds_blue else R.color.ds_outline
            )
            card.strokeWidth = ((if (isSelected) 2 else 1) * density).toInt()
            card.isSelected = isSelected
            card.setOnClickListener {
                // Satu jawaban per pertanyaan: memilih lagi menggantikan pilihan sebelumnya
                viewModel.answers[index] = optionIndex
                render()
            }
            container.addView(card)
        }

        binding.buttonPrev.isEnabled = index > 0
        binding.buttonNext.setText(
            if (index == total - 1) R.string.quiz_finish else R.string.quiz_next
        )
    }

    private fun tryFinish(current: Quiz) {
        val unanswered = viewModel.answers.count { it < 0 }
        if (unanswered == 0) {
            finishQuiz(current)
            return
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.quiz_unanswered_title)
            .setMessage(getString(R.string.quiz_unanswered_message, unanswered))
            .setNegativeButton(R.string.quiz_unanswered_review, null)
            .setPositiveButton(R.string.quiz_unanswered_finish) { _, _ -> finishQuiz(current) }
            .show()
    }

    private fun finishQuiz(current: Quiz) {
        val result = QuizScoring.evaluate(current, viewModel.answers)
        // ZIP 08: setiap pengerjaan disimpan sebagai riwayat baru (tidak menimpa yang lama).
        // ZIP 12E: rekap + riwayat disimpan di perangkat dan dicatat di antrean (satu UUID per pengerjaan),
        // lalu dikirim ke server di latar belakang. Tanpa internet, tersimpan dan dikirim nanti.
        val api = ApiProvider.get(requireContext().applicationContext)
        val saved = api.quizSync.recordFinishedAttempt(
            quizId = current.id,
            score = result.score,
            correct = result.correct,
            total = result.items.size,
            answers = viewModel.answers.toList()
        )
        api.appScope.launch { api.quizSync.sync() }

        viewModel.result = result
        viewModel.previousBest = saved.previousBest
        viewModel.savedBest = saved.record.bestScore
        showQuizResult()
    }

    private fun confirmExit() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.quiz_exit_title)
            .setMessage(R.string.quiz_exit_message)
            .setNegativeButton(R.string.quiz_exit_stay, null)
            .setPositiveButton(R.string.quiz_exit_leave) { _, _ ->
                findNavController().popBackStack()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
