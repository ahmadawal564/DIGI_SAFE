package com.ahmadawalludin.digisafe.ui.simulation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.local.SimulationHistoryStore
import com.ahmadawalludin.digisafe.data.simulation.SimulationLogic
import com.ahmadawalludin.digisafe.data.simulation.SimulationRepository
import com.ahmadawalludin.digisafe.databinding.FragmentSimulationBinding
import com.ahmadawalludin.digisafe.databinding.ItemFilterChipBinding
import com.ahmadawalludin.digisafe.databinding.ItemSimScenarioBinding
import com.ahmadawalludin.digisafe.ui.common.CategoryStyle
import com.ahmadawalludin.digisafe.ui.common.applyAccent
import com.ahmadawalludin.digisafe.ui.common.applyBadge
import com.ahmadawalludin.digisafe.ui.home.HomeLogic

/**
 * ZIP 09: katalog Simulasi (menggantikan halaman placeholder).
 * Dari sini pengguna memilih skenario, atau membuka Riwayat dan Rekap Simulasi.
 */
class SimulationFragment : Fragment() {

    private var _binding: FragmentSimulationBinding? = null
    private val binding get() = _binding!!

    /** Kategori yang sedang difilter (null = semua). */
    private var selectedCategoryId: String? = null

    /** ID chip di layar -> ID kategori (null = "Semua"). */
    private val chipCategory = HashMap<Int, String?>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSimulationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupChips()
        binding.buttonHistory.setOnClickListener { openSimulationHistory() }
        binding.buttonRecap.setOnClickListener { openSimulationRecap() }
    }

    override fun onResume() {
        super.onResume()
        // Juga dipanggil saat kembali dari hasil simulasi, agar status ikut diperbarui
        if (_binding != null) render()
    }

    private fun setupChips() {
        chipCategory.clear()
        binding.chipGroup.removeAllViews()

        val options: List<Pair<String?, String>> =
            listOf<Pair<String?, String>>(null to getString(R.string.sim_filter_all)) +
                SimulationRepository.categories.map { it.id to it.name }

        var selectedChip: View? = null
        for ((categoryId, label) in options) {
            val chip = ItemFilterChipBinding.inflate(layoutInflater, binding.chipGroup, false).root
            chip.id = View.generateViewId()
            chip.text = label
            binding.chipGroup.addView(chip)
            chipCategory[chip.id] = categoryId
            if (categoryId == selectedCategoryId) {
                binding.chipGroup.check(chip.id)
                selectedChip = chip
            }
        }
        if (selectedChip == null) {
            binding.chipGroup.check(binding.chipGroup.getChildAt(0).id)
        }

        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val chosen = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            selectedCategoryId = chipCategory[chosen]
            render()
        }
    }

    private fun render() {
        val all = SimulationRepository.scenarios
        val history = SimulationHistoryStore(requireContext()).all()
        val bestByScenario = SimulationLogic.bestByScenario(history)
        val countByScenario = SimulationLogic.countByScenario(history)

        val done = all.count { it.id in bestByScenario }
        binding.textSummary.text = getString(R.string.sim_summary, done, all.size)
        val percent = HomeLogic.percent(done, all.size)
        binding.progressSim.setProgressCompat(percent, false)
        binding.textPercent.text = getString(R.string.dash_progress_percent, percent)

        val container = binding.containerScenarios
        container.removeAllViews()
        val shown = SimulationRepository.scenariosOf(selectedCategoryId)
        binding.textListCount.text = getString(R.string.sim_list_count, shown.size)
        for (scenario in shown) {
            val row = ItemSimScenarioBinding.inflate(layoutInflater, container, false)
            val category = SimulationRepository.categoryById(scenario.categoryId)
            val accent = CategoryStyle.of(scenario.categoryId)
            row.imageIcon.setImageResource(category?.iconRes ?: R.drawable.ic_nav_simulation_outline)
            row.imageIcon.applyAccent(accent)
            row.textCategory.text = category?.name.orEmpty()
            row.textCategory.setTextColor(
                androidx.core.content.ContextCompat.getColor(requireContext(), accent.color)
            )
            row.textTitle.text = scenario.title
            row.textIntro.text = scenario.intro
            row.badgeDifficulty.text = scenario.difficulty.label
            row.badgeDifficulty.applyBadge(CategoryStyle.ofDifficulty(scenario.difficulty.label))
            row.textMeta.text = getString(R.string.sim_steps_meta, scenario.steps.size)

            val best = bestByScenario[scenario.id]
            if (best == null) {
                row.badgeNew.visibility = View.VISIBLE
                row.badgeDone.visibility = View.GONE
                row.textBest.visibility = View.GONE
                row.buttonStart.setText(R.string.sim_start)
            } else {
                row.badgeNew.visibility = View.GONE
                row.badgeDone.visibility = View.VISIBLE
                row.textBest.visibility = View.VISIBLE
                row.textBest.text =
                    getString(R.string.sim_best_info, best, countByScenario[scenario.id] ?: 1)
                row.buttonStart.setText(R.string.sim_retry)
            }
            val start = View.OnClickListener { startSimulation(scenario.id) }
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
