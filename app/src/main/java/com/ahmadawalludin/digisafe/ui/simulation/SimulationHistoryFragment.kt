package com.ahmadawalludin.digisafe.ui.simulation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.local.SimulationHistoryStore
import com.ahmadawalludin.digisafe.data.simulation.SimulationLogic
import com.ahmadawalludin.digisafe.data.simulation.SimulationRepository
import com.ahmadawalludin.digisafe.data.simulation.SimulationScoring
import com.ahmadawalludin.digisafe.databinding.FragmentSimHistoryBinding
import com.ahmadawalludin.digisafe.databinding.ItemSimHistoryBinding
import com.ahmadawalludin.digisafe.ui.quiz.formatDateTime

class SimulationHistoryFragment : Fragment() {

    private var _binding: FragmentSimHistoryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSimHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.buttonBack.setOnClickListener { findNavController().popBackStack() }
        render()
    }

    private fun render() {
        // Hanya riwayat akun yang sedang masuk (store memakai email akun sebagai kunci)
        val items = SimulationLogic.newestFirst(SimulationHistoryStore(requireContext()).all())
            .filter { SimulationRepository.scenarioById(it.scenarioId) != null }

        binding.textSummary.text = getString(R.string.sim_history_summary, items.size)
        binding.groupEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE

        val container = binding.containerHistory
        container.removeAllViews()
        for (attempt in items) {
            val scenario = SimulationRepository.scenarioById(attempt.scenarioId) ?: continue
            val category = SimulationRepository.categoryById(scenario.categoryId)
            val row = ItemSimHistoryBinding.inflate(layoutInflater, container, false)
            row.imageIcon.setImageResource(category?.iconRes ?: R.drawable.ic_nav_simulation_outline)
            row.textTitle.text = scenario.title
            row.textCategory.text = category?.name.orEmpty()
            row.textDate.text = formatDateTime(attempt.timestamp)
            row.textCounts.text =
                getString(R.string.sim_counts, attempt.safe, attempt.fair, attempt.risky)
            row.textScore.text = attempt.score.toString()

            val verdict = SimulationScoring.verdict(attempt.score)
            row.badgeExcellent.visibility =
                if (verdict == SimulationScoring.Verdict.EXCELLENT) View.VISIBLE else View.GONE
            row.badgeGood.visibility =
                if (verdict == SimulationScoring.Verdict.GOOD) View.VISIBLE else View.GONE
            row.badgeLow.visibility =
                if (verdict == SimulationScoring.Verdict.NEEDS_PRACTICE) View.VISIBLE else View.GONE

            row.root.setOnClickListener { openSimulationDetail(attempt.id) }
            container.addView(row.root)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
