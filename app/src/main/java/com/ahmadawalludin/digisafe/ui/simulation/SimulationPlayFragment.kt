package com.ahmadawalludin.digisafe.ui.simulation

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
import com.ahmadawalludin.digisafe.data.illustration.IllustrationRegistry
import com.ahmadawalludin.digisafe.data.remote.ApiProvider
import com.ahmadawalludin.digisafe.data.simulation.SimChoice
import com.ahmadawalludin.digisafe.data.simulation.SimScenario
import com.ahmadawalludin.digisafe.data.simulation.SimulationRepository
import com.ahmadawalludin.digisafe.data.simulation.SimulationScoring
import com.ahmadawalludin.digisafe.databinding.FragmentSimPlayBinding
import com.ahmadawalludin.digisafe.databinding.ItemSimOptionBinding
import com.ahmadawalludin.digisafe.ui.home.HomeLogic
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/** Pengerjaan simulasi: tahap demi tahap, pilih tindakan, lihat respons, lanjut. */
class SimulationPlayFragment : Fragment() {

    private var _binding: FragmentSimPlayBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: SimulationViewModel
    private var scenario: SimScenario? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSimPlayBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[SimulationViewModel::class.java]

        val found = SimulationRepository.scenarioById(arguments?.getString(ARG_SCENARIO_ID))
        if (found == null) {
            view.post { if (isAdded) findNavController().popBackStack() }
            return
        }
        scenario = found
        // Aman jika halaman dipulihkan setelah aplikasi dimatikan sistem: mulai dari awal
        if (viewModel.scenarioId != found.id || viewModel.choices.size != found.steps.size) {
            viewModel.start(found)
        }

        binding.textTitle.text = found.title
        binding.buttonClose.setOnClickListener { confirmExit() }
        binding.buttonNext.setOnClickListener { next(found) }
        // Tombol Back Android: tanya dulu agar keputusan tidak hilang tanpa sengaja
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() = confirmExit()
            }
        )
        render(animateFeedback = false)
    }

    private fun render(animateFeedback: Boolean) {
        val current = scenario ?: return
        val index = viewModel.stepIndex
        val total = current.steps.size
        val step = current.steps[index]
        val chosenIndex = viewModel.choices[index]
        val answered = chosenIndex >= 0

        binding.textStepNumber.text = getString(R.string.sim_step_number, index + 1, total)
        binding.progressStep.setProgressCompat(HomeLogic.percent(index + 1, total), true)

        // Latar kejadian hanya di tahap pertama
        binding.textIntro.visibility = if (index == 0) View.VISIBLE else View.GONE
        binding.textIntro.text = current.intro

        // Ilustrasi skenario hanya di tahap pertama agar tahap berikutnya tetap ringkas
        val art = IllustrationRegistry.forScenario(current.id)
        if (index == 0 && art != null) {
            binding.imageIllustration.setImageResource(art.drawableRes)
            binding.imageIllustration.contentDescription = getString(art.descriptionRes)
            binding.cardIllustration.visibility = View.VISIBLE
        } else {
            binding.cardIllustration.visibility = View.GONE
        }

        // Pesan, telepon, atau notifikasi tiruan
        if (step.message != null) {
            binding.cardMessage.visibility = View.VISIBLE
            binding.textChannel.visibility = if (step.channel != null) View.VISIBLE else View.GONE
            binding.textChannel.text = step.channel.orEmpty()
            binding.textSender.visibility = if (step.sender != null) View.VISIBLE else View.GONE
            binding.textSender.text = step.sender.orEmpty()
            binding.textMessage.text = step.message
        } else {
            binding.cardMessage.visibility = View.GONE
        }
        binding.textSituation.text = step.situation
        binding.textQuestion.text = step.question
        binding.textHint.visibility = if (answered) View.GONE else View.VISIBLE

        renderOptions(step, chosenIndex)
        renderFeedback(step, chosenIndex, animateFeedback)

        binding.buttonNext.visibility = if (answered) View.VISIBLE else View.GONE
        binding.buttonNext.setText(
            if (index == total - 1) R.string.sim_see_result else R.string.sim_next
        )
    }

    private fun renderOptions(step: com.ahmadawalludin.digisafe.data.simulation.SimStep, chosenIndex: Int) {
        val container = binding.containerOptions
        container.removeAllViews()
        val density = resources.displayMetrics.density
        for ((optionIndex, option) in step.options.withIndex()) {
            val row = ItemSimOptionBinding.inflate(layoutInflater, container, false)
            row.textLetter.text = ('A' + optionIndex).toString()
            row.textOption.text = option.text
            val card = row.root

            if (chosenIndex < 0) {
                // Belum memilih: semua pilihan bisa ditekan
                card.setOnClickListener { choose(optionIndex) }
            } else if (optionIndex == chosenIndex) {
                // Pilihan yang diambil diberi warna sesuai tingkat keamanannya
                val (bg, stroke) = when (option.level) {
                    SimChoice.SAFE -> R.color.ds_safe_container to R.color.ds_safe
                    SimChoice.FAIR -> R.color.ds_light_blue to R.color.ds_blue
                    SimChoice.RISKY -> R.color.ds_danger_container to R.color.ds_danger
                }
                card.setCardBackgroundColor(ContextCompat.getColor(requireContext(), bg))
                card.strokeColor = ContextCompat.getColor(requireContext(), stroke)
                card.strokeWidth = (2 * density).toInt()
                card.isClickable = false
            } else {
                // Pilihan lain diredupkan dan tidak bisa ditekan lagi
                card.alpha = 0.5f
                card.isClickable = false
            }
            container.addView(card)
        }
    }

    private fun renderFeedback(
        step: com.ahmadawalludin.digisafe.data.simulation.SimStep,
        chosenIndex: Int,
        animate: Boolean
    ) {
        val card = binding.cardFeedback
        if (chosenIndex < 0) {
            card.visibility = View.GONE
            return
        }
        val chosen = step.options[chosenIndex]
        binding.badgeSafe.visibility = if (chosen.level == SimChoice.SAFE) View.VISIBLE else View.GONE
        binding.badgeFair.visibility = if (chosen.level == SimChoice.FAIR) View.VISIBLE else View.GONE
        binding.badgeRisky.visibility = if (chosen.level == SimChoice.RISKY) View.VISIBLE else View.GONE
        binding.textResponse.text = chosen.response
        binding.textExplanation.text = chosen.explanation

        if (chosen.level == SimChoice.SAFE) {
            binding.textSafest.visibility = View.GONE
        } else {
            val safest = step.options.first { it.level == SimChoice.SAFE }
            binding.textSafest.visibility = View.VISIBLE
            binding.textSafest.text = getString(R.string.sim_safest, safest.text)
        }

        card.visibility = View.VISIBLE
        if (animate) {
            card.alpha = 0f
            card.animate().alpha(1f).setDuration(220).start()
        } else {
            card.alpha = 1f
        }
    }

    private fun choose(optionIndex: Int) {
        val index = viewModel.stepIndex
        // Keputusan tidak bisa diubah setelah dipilih
        if (viewModel.choices[index] >= 0) return
        viewModel.choices[index] = optionIndex
        render(animateFeedback = true)
        val scroll = binding.scrollPlay
        scroll.post {
            val b = _binding ?: return@post
            val offset = (120 * resources.displayMetrics.density).toInt()
            b.scrollPlay.smoothScrollTo(0, maxOf(0, b.cardFeedback.top - offset))
        }
    }

    private fun next(current: SimScenario) {
        val index = viewModel.stepIndex
        if (viewModel.choices[index] < 0) return
        if (index < current.steps.size - 1) {
            viewModel.stepIndex = index + 1
            render(animateFeedback = false)
            binding.scrollPlay.scrollTo(0, 0)
        } else {
            finish(current)
        }
    }

    private fun finish(current: SimScenario) {
        if (viewModel.saved) return
        val result = SimulationScoring.evaluate(current, viewModel.choices.toList()) ?: return
        viewModel.saved = true
        // Setiap simulasi yang selesai disimpan sebagai riwayat baru (tidak menimpa yang lama)
        // ZIP 12F: riwayat lokal + antrean ber-UUID dicatat sekaligus, lalu dikirim ke server di latar belakang
        val api = ApiProvider.get(requireContext().applicationContext)
        api.simulationSync.recordFinishedAttempt(result)
        api.appScope.launch { api.simulationSync.sync() }
        viewModel.result = result
        showSimulationResult()
    }

    private fun confirmExit() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.sim_exit_title)
            .setMessage(R.string.sim_exit_message)
            .setNegativeButton(R.string.sim_exit_stay, null)
            .setPositiveButton(R.string.sim_exit_leave) { _, _ ->
                findNavController().popBackStack()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
