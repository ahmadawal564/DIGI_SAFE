package com.ahmadawalludin.digisafe.ui.simulation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.simulation.SimChoice
import com.ahmadawalludin.digisafe.data.simulation.SimulationRepository
import com.ahmadawalludin.digisafe.databinding.FragmentSimResultBinding

class SimulationResultFragment : Fragment() {

    private var _binding: FragmentSimResultBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSimResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val viewModel = ViewModelProvider(requireActivity())[SimulationViewModel::class.java]
        val result = viewModel.result
        val scenario = SimulationRepository.scenarioById(result?.scenarioId)
        if (result == null || scenario == null) {
            // Hasil hilang (mis. aplikasi dimatikan sistem): kembali ke katalog Simulasi
            view.post { if (isAdded) backToCatalog() }
            return
        }

        binding.textScenarioTitle.text = scenario.title
        binding.textScore.text = result.score.toString()
        binding.textCounts.text =
            getString(R.string.sim_counts, result.safe, result.fair, result.risky)

        val (titleRes, bodyRes) = SimulationReviewBinder.verdictTexts(result.score)
        binding.textVerdictTitle.setText(titleRes)
        binding.textVerdictBody.setText(bodyRes)

        // Saran: tindakan paling aman pada tahap yang belum tepat
        val lines = result.steps.withIndex()
            .filter { it.value.chosen.level != SimChoice.SAFE }
            .map { (i, r) -> getString(R.string.sim_advice_line, i + 1, r.safest.text) }
        binding.textAdvice.text = if (lines.isEmpty()) {
            getString(R.string.sim_advice_all_safe)
        } else {
            getString(R.string.sim_advice_intro) + "\n\n" + lines.joinToString("\n\n")
        }

        SimulationReviewBinder.bind(requireContext(), layoutInflater, binding.containerReview, result)

        binding.buttonRetry.setOnClickListener { startSimulation(scenario.id, fromResult = true) }
        binding.buttonBackCatalog.setOnClickListener { backToCatalog() }
    }

    private fun backToCatalog() {
        val nav = findNavController()
        if (!nav.popBackStack(R.id.simulationFragment, false)) nav.popBackStack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
