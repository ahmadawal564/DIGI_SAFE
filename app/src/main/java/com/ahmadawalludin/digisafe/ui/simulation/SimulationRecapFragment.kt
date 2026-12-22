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
import com.ahmadawalludin.digisafe.databinding.FragmentSimRecapBinding
import com.ahmadawalludin.digisafe.databinding.ItemRecapBarBinding
import com.ahmadawalludin.digisafe.ui.home.HomeLogic

class SimulationRecapFragment : Fragment() {

    private var _binding: FragmentSimRecapBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSimRecapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.buttonBack.setOnClickListener { findNavController().popBackStack() }
        render()
    }

    private fun render() {
        val categories = SimulationRepository.categories
        val history = SimulationHistoryStore(requireContext()).all()
        val recap = SimulationLogic.recap(
            SimulationRepository.scenarios, categories.map { it.id }, history
        )

        val dash = getString(R.string.sim_recap_none)
        binding.textTotalAttempts.text = recap.totalDone.toString()
        binding.textScenariosDone.text =
            getString(R.string.sim_recap_done_value, recap.scenariosDone, recap.scenariosTotal)
        binding.textAverage.text = recap.averageScore?.toString() ?: dash
        binding.textBest.text = recap.bestScore?.toString() ?: dash

        val top = SimulationRepository.categoryById(recap.topCategoryId)
        binding.textTop.text = if (top != null && recap.topCategoryAverage != null) {
            getString(R.string.sim_recap_top_value, top.name, recap.topCategoryAverage)
        } else {
            getString(R.string.sim_recap_top_none)
        }
        binding.textEmptyNote.visibility = if (recap.totalDone == 0) View.VISIBLE else View.GONE

        // Persentase keputusan aman dari seluruh keputusan
        val safeContainer = binding.containerSafe
        safeContainer.removeAllViews()
        val safeRow = ItemRecapBarBinding.inflate(layoutInflater, safeContainer, false)
        safeRow.textName.setText(R.string.sim_recap_safe_title)
        if (recap.totalDecisions > 0) {
            val percent = HomeLogic.percent(recap.safeDecisions, recap.totalDecisions)
            safeRow.textValue.text = getString(R.string.sim_recap_percent, percent)
            safeRow.progressBar.setProgressCompat(percent, false)
        } else {
            safeRow.textValue.text = dash
            safeRow.progressBar.setProgressCompat(0, false)
        }
        safeContainer.addView(safeRow.root)

        // Batang rata-rata skor per kategori
        val container = binding.containerBars
        container.removeAllViews()
        for (category in categories) {
            val row = ItemRecapBarBinding.inflate(layoutInflater, container, false)
            val average = recap.averageByCategory[category.id]
            row.textName.text = category.name
            row.textValue.text = average?.toString() ?: getString(R.string.sim_recap_not_done)
            row.progressBar.setProgressCompat(average ?: 0, false)
            container.addView(row.root)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
