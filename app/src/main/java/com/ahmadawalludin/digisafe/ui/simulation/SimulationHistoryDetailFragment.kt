package com.ahmadawalludin.digisafe.ui.simulation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.illustration.IllustrationRegistry
import com.ahmadawalludin.digisafe.data.local.SimulationHistoryStore
import com.ahmadawalludin.digisafe.data.simulation.SimulationRepository
import com.ahmadawalludin.digisafe.data.simulation.SimulationScoring
import com.ahmadawalludin.digisafe.databinding.FragmentSimHistoryDetailBinding
import com.ahmadawalludin.digisafe.ui.quiz.formatDateTime

class SimulationHistoryDetailFragment : Fragment() {

    private var _binding: FragmentSimHistoryDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSimHistoryDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.buttonBack.setOnClickListener { findNavController().popBackStack() }

        val attemptId = arguments?.getLong(ARG_SIM_ATTEMPT_ID, 0L) ?: 0L
        // Dicari berdasarkan akun yang sedang masuk, jadi riwayat akun lain tidak bisa dibuka
        val attempt = SimulationHistoryStore(requireContext()).byId(attemptId)
        val scenario = SimulationRepository.scenarioById(attempt?.scenarioId)
        val result = if (attempt != null && scenario != null) {
            SimulationScoring.evaluate(scenario, attempt.choices)
        } else {
            null
        }

        if (attempt == null || scenario == null || result == null) {
            binding.groupContent.visibility = View.GONE
            binding.textUnavailable.visibility = View.VISIBLE
            return
        }

        binding.textTitle.text = scenario.title
        binding.textDate.text = formatDateTime(attempt.timestamp)

        val art = IllustrationRegistry.forScenario(scenario.id)
        if (art != null) {
            binding.imageIllustration.setImageResource(art.drawableRes)
            binding.imageIllustration.contentDescription = getString(art.descriptionRes)
            binding.cardIllustration.visibility = View.VISIBLE
        }
        binding.textScore.text = attempt.score.toString()
        binding.textCounts.text =
            getString(R.string.sim_counts, attempt.safe, attempt.fair, attempt.risky)

        val (titleRes, bodyRes) = SimulationReviewBinder.verdictTexts(attempt.score)
        binding.textVerdictTitle.setText(titleRes)
        binding.textVerdictBody.setText(bodyRes)

        // Pilihan yang ditampilkan adalah pilihan pada simulasi yang dibuka, bukan simulasi terakhir
        SimulationReviewBinder.bind(requireContext(), layoutInflater, binding.containerReview, result)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
