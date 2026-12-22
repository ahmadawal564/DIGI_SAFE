package com.ahmadawalludin.digisafe.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import com.ahmadawalludin.digisafe.MainActivity
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.insight.ActivityKind
import com.ahmadawalludin.digisafe.data.insight.InsightLogic
import com.ahmadawalludin.digisafe.data.insight.LearnerLevel
import com.ahmadawalludin.digisafe.data.insight.RelativeTime
import com.ahmadawalludin.digisafe.data.learning.LearningRepository
import com.ahmadawalludin.digisafe.data.local.ProgressStore
import com.ahmadawalludin.digisafe.data.local.QuizHistoryStore
import com.ahmadawalludin.digisafe.data.local.QuizResultStore
import com.ahmadawalludin.digisafe.data.local.SessionManager
import com.ahmadawalludin.digisafe.data.local.SimulationHistoryStore
import com.ahmadawalludin.digisafe.data.quiz.QuizRepository
import com.ahmadawalludin.digisafe.data.simulation.SimulationRepository
import com.ahmadawalludin.digisafe.databinding.FragmentHomeBinding
import com.ahmadawalludin.digisafe.databinding.ItemActivityBinding
import com.ahmadawalludin.digisafe.databinding.ItemDashCategoryBinding
import com.ahmadawalludin.digisafe.databinding.ItemMaterialCardBinding
import com.ahmadawalludin.digisafe.ui.common.CategoryStyle
import com.ahmadawalludin.digisafe.ui.common.applyAccent
import com.ahmadawalludin.digisafe.ui.common.bindMaterial
import com.ahmadawalludin.digisafe.ui.learn.LearnViewModel
import com.ahmadawalludin.digisafe.ui.learn.openMaterial
import com.ahmadawalludin.digisafe.ui.quiz.openQuizCatalog

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var progress: ProgressStore
    private lateinit var learnViewModel: LearnViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        progress = ProgressStore(requireContext())
        learnViewModel = ViewModelProvider(requireActivity())[LearnViewModel::class.java]

        bindHeader()
        bindQuickAccess()

        // Tombol sementara menuju katalog komponen (dari ZIP 02, boleh dihapus nanti)
        binding.buttonGallery.setOnClickListener {
            NavHostFragment.findNavController(this).navigate(R.id.action_home_to_gallery)
        }
    }

    override fun onResume() {
        super.onResume()
        // Dihitung ulang setiap Beranda tampil, termasuk saat kembali dari materi, kuis, atau simulasi
        if (_binding == null) return
        bindProgress()
        bindContinue()
        bindQuiz()
        bindActivity()
        bindCategories()
        bindMaterials()
    }

    /** Berpindah ke menu bawah lewat MainActivity, supaya menu yang tersorot ikut berubah. */
    private fun openTab(destinationId: Int) {
        (requireActivity() as? MainActivity)?.openTab(destinationId)
    }

    private fun openLearnTab() {
        learnViewModel.showCategory(null)
        openTab(R.id.learnFragment)
    }

    private fun bindHeader() {
        val firstName = HomeLogic.firstName(SessionManager(requireContext()).name)
        if (firstName.isEmpty()) {
            binding.textGreeting.setText(R.string.dash_greeting_fallback)
        } else {
            binding.textGreeting.text = getString(R.string.dash_greeting, firstName)
        }
    }

    private fun bindQuickAccess() {
        binding.tileLearn.setOnClickListener { openLearnTab() }
        binding.tileSim.setOnClickListener { openTab(R.id.simulationFragment) }
        binding.tileQuiz.setOnClickListener { openQuizCatalog() }
        binding.tileProfile.setOnClickListener { openTab(R.id.profileFragment) }
        binding.rowProgressCta.setOnClickListener { openLearnTab() }
    }

    private fun bindProgress() {
        val total = LearningRepository.materials.size
        val completed = progress.completedCount()
        val percent = HomeLogic.percent(completed, total)
        binding.textProgressPercent.text = getString(R.string.dash_progress_percent, percent)
        binding.textProgressSummary.text =
            getString(R.string.dash_progress_summary, completed, total)
        binding.progressCircle.setProgressCompat(percent, true)

        val levelName = when (InsightLogic.level(completed, total)) {
            LearnerLevel.PEMULA -> R.string.level_pemula
            LearnerLevel.MENENGAH -> R.string.level_menengah
            LearnerLevel.MAHIR -> R.string.level_mahir
            LearnerLevel.AHLI -> R.string.level_ahli
        }
        binding.textLevel.text = getString(R.string.home_level_format, getString(levelName))
        binding.textProgressCta.setText(
            if (total > 0 && completed >= total) R.string.home_progress_cta_done
            else R.string.home_progress_cta
        )
    }

    /** "Lanjutkan Belajar": materi pertama yang belum selesai menurut urutan materi. */
    private fun bindContinue() {
        val completed = progress.completedIds()
        val nextId = InsightLogic.nextMaterialId(LearningRepository.materials.map { it.id }, completed)
        val material = LearningRepository.materialById(nextId)
        if (material == null) {
            binding.textContinueTitle.setText(R.string.home_continue_done_title)
            binding.textContinueMeta.setText(R.string.home_continue_done_meta)
            binding.imageContinueIcon.applyAccent(CategoryStyle.of(null))
            binding.cardContinue.setOnClickListener { openLearnTab() }
            return
        }
        val category = LearningRepository.categoryById(material.categoryId)
        binding.imageContinueIcon.setImageResource(category?.iconRes ?: R.drawable.ic_cat_account)
        binding.imageContinueIcon.applyAccent(CategoryStyle.of(material.categoryId))
        binding.textContinueTitle.text = material.title
        binding.textContinueMeta.text =
            getString(R.string.home_continue_meta, material.readMinutes, category?.name.orEmpty())
        binding.cardContinue.setOnClickListener { openMaterial(material.id) }
    }

    private fun bindQuiz() {
        val total = QuizRepository.quizzes.size
        val done = QuizResultStore(requireContext()).completedCount()
        binding.textQuizSub.text = getString(R.string.home_quick_quiz_sub, done, total)
    }

    /** Aktivitas terbaru: hanya dari riwayat kuis dan simulasi yang benar-benar tersimpan. */
    private fun bindActivity() {
        val container = binding.containerActivity
        container.removeAllViews()
        val entries = InsightLogic.recentActivity(
            QuizHistoryStore(requireContext()).all(),
            SimulationHistoryStore(requireContext()).all(),
            limit = 3
        )
        binding.textActivityEmpty.visibility = if (entries.isEmpty()) View.VISIBLE else View.GONE
        val now = System.currentTimeMillis()
        for (entry in entries) {
            val row = ItemActivityBinding.inflate(layoutInflater, container, false)
            when (entry.kind) {
                ActivityKind.QUIZ -> {
                    val title = QuizRepository.quizById(entry.refId)?.title ?: entry.refId
                    row.textTitle.text = getString(R.string.home_activity_quiz, title)
                    row.imageIcon.setImageResource(R.drawable.ic_quiz)
                    row.imageIcon.applyAccent(CategoryStyle.of("akun"))
                }
                ActivityKind.SIMULATION -> {
                    val title = SimulationRepository.scenarioById(entry.refId)?.title ?: entry.refId
                    row.textTitle.text = getString(R.string.home_activity_sim, title)
                    row.imageIcon.setImageResource(R.drawable.ic_check_circle)
                    row.imageIcon.applyAccent(CategoryStyle.of("data"))
                }
            }
            row.textTime.text = formatRelative(InsightLogic.relativeTime(now, entry.timestamp))
            row.textScore.text = getString(R.string.home_activity_score, entry.score)
            container.addView(row.root)
        }
    }

    private fun formatRelative(time: RelativeTime): String = when (time) {
        is RelativeTime.JustNow -> getString(R.string.time_just_now)
        is RelativeTime.Minutes -> getString(R.string.time_minutes_ago, time.value)
        is RelativeTime.Hours -> getString(R.string.time_hours_ago, time.value)
        is RelativeTime.Yesterday -> getString(R.string.time_yesterday)
        is RelativeTime.Days -> getString(R.string.time_days_ago, time.value)
    }

    private fun bindCategories() {
        val container = binding.containerCategories
        container.removeAllViews()
        for (category in LearningRepository.categories) {
            val total = LearningRepository.materialsOf(category.id).size
            val done = progress.completedCountIn(category.id)
            val row = ItemDashCategoryBinding.inflate(layoutInflater, container, false)
            val accent = CategoryStyle.of(category.id)
            row.imageIcon.setImageResource(category.iconRes)
            row.imageIcon.applyAccent(accent)
            row.textName.text = category.name
            row.textProgress.text = getString(R.string.dash_category_progress, done, total)
            row.progressCategory.setIndicatorColor(
                androidx.core.content.ContextCompat.getColor(requireContext(), accent.color)
            )
            row.progressCategory.setProgressCompat(HomeLogic.percent(done, total), false)
            row.root.setOnClickListener {
                // Buka katalog Belajar yang sudah tersaring ke kategori ini
                learnViewModel.showCategory(category.id)
                openTab(R.id.learnFragment)
            }
            container.addView(row.root)
        }
    }

    private fun bindMaterials() {
        val container = binding.containerMaterials
        container.removeAllViews()
        val completed = progress.completedIds()
        for (id in HomeRecommendations.materialIds) {
            val material = LearningRepository.materialById(id) ?: continue
            val row = ItemMaterialCardBinding.inflate(layoutInflater, container, false)
            row.bindMaterial(material, material.id in completed)
            row.root.setOnClickListener { openMaterial(material.id) }
            container.addView(row.root)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
