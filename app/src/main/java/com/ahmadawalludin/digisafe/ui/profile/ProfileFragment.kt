package com.ahmadawalludin.digisafe.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.insight.BadgeKind
import com.ahmadawalludin.digisafe.data.insight.InsightLogic
import com.ahmadawalludin.digisafe.data.learning.LearningRepository
import com.ahmadawalludin.digisafe.data.local.ProgressStore
import com.ahmadawalludin.digisafe.data.local.QuizResultStore
import com.ahmadawalludin.digisafe.data.local.SessionManager
import com.ahmadawalludin.digisafe.data.local.SimulationHistoryStore
import com.ahmadawalludin.digisafe.data.remote.ApiProvider
import com.ahmadawalludin.digisafe.data.quiz.QuizRepository
import com.ahmadawalludin.digisafe.databinding.FragmentProfileBinding
import com.ahmadawalludin.digisafe.databinding.ItemBadgeBinding
import com.ahmadawalludin.digisafe.databinding.ItemMenuRowBinding
import com.ahmadawalludin.digisafe.ui.common.Accent
import com.ahmadawalludin.digisafe.ui.common.CategoryStyle
import com.ahmadawalludin.digisafe.ui.common.applyAccent
import com.ahmadawalludin.digisafe.ui.home.HomeLogic
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var session: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())

        val name = session.name.orEmpty()
        val email = session.email.orEmpty()
        binding.textProfileName.text = name
        binding.textProfileEmail.text = email
        val firstName = HomeLogic.firstName(name)
        binding.textAvatarBig.text =
            if (firstName.isEmpty()) getString(R.string.dash_avatar_fallback) else firstName.substring(0, 1)

        buildMenu(name, email)
        binding.buttonLogout.setOnClickListener { confirmLogout() }
    }

    override fun onResume() {
        super.onResume()
        // Dihitung ulang setiap Profil tampil, agar ikut berubah setelah belajar, kuis, atau simulasi
        if (_binding != null) bindStats()
    }

    private fun bindStats() {
        val materialsDone = ProgressStore(requireContext()).completedCount()
        val materialsTotal = LearningRepository.materials.size

        val quizStore = QuizResultStore(requireContext())
        val quizRecords = QuizRepository.quizzes.mapNotNull { quizStore.get(it.id) }
        val quizzesDone = quizRecords.size
        val bestQuiz = quizRecords.maxOfOrNull { it.bestScore }

        val validScenarioIds = com.ahmadawalludin.digisafe.data.simulation.SimulationRepository
            .scenarios.map { it.id }.toSet()
        val simHistory = SimulationHistoryStore(requireContext()).all()
            .filter { it.scenarioId in validScenarioIds }
        val simsDone = simHistory.map { it.scenarioId }.distinct().size
        val bestSim = simHistory.maxOfOrNull { it.score }

        binding.textStatMaterials.text = materialsDone.toString()
        binding.textStatQuiz.text = quizzesDone.toString()
        binding.textStatSim.text = simsDone.toString()

        val badges = InsightLogic.badges(
            materialsDone, materialsTotal, quizzesDone, bestQuiz, simsDone, bestSim
        )
        binding.textBadgeCount.text =
            getString(R.string.profile_badges_count, badges.count { it.unlocked }, badges.size)

        val container = binding.containerBadges
        container.removeAllViews()
        for (badge in badges) {
            val info = badgeInfo(badge.kind)
            val row = ItemBadgeBinding.inflate(layoutInflater, container, false)
            val name = getString(info.name)
            val rule = getString(info.rule)
            row.imageBadge.setImageResource(info.icon)
            row.textBadgeName.text = name
            if (badge.unlocked) {
                row.imageBadge.alpha = 1f
                row.textBadgeRule.text = rule
                row.root.contentDescription = getString(R.string.badge_description_unlocked, name, rule)
            } else {
                row.imageBadge.alpha = 0.3f
                row.textBadgeRule.text = getString(R.string.badge_locked)
                row.root.contentDescription = getString(R.string.badge_description_locked, name, rule)
            }
            container.addView(row.root)
        }
    }

    private class BadgeInfo(
        @DrawableRes val icon: Int,
        @StringRes val name: Int,
        @StringRes val rule: Int
    )

    private fun badgeInfo(kind: BadgeKind): BadgeInfo = when (kind) {
        BadgeKind.PEMULA -> BadgeInfo(R.drawable.ic_badge_pemula, R.string.badge_pemula_name, R.string.badge_pemula_rule)
        BadgeKind.PEMBACA -> BadgeInfo(R.drawable.ic_badge_pembaca, R.string.badge_pembaca_name, R.string.badge_pembaca_rule)
        BadgeKind.PENJAWAB -> BadgeInfo(R.drawable.ic_badge_penjawab, R.string.badge_penjawab_name, R.string.badge_penjawab_rule)
        BadgeKind.TELITI -> BadgeInfo(R.drawable.ic_badge_teliti, R.string.badge_teliti_name, R.string.badge_teliti_rule)
        BadgeKind.SIAGA -> BadgeInfo(R.drawable.ic_badge_siaga, R.string.badge_siaga_name, R.string.badge_siaga_rule)
        BadgeKind.WASPADA -> BadgeInfo(R.drawable.ic_badge_waspada, R.string.badge_waspada_name, R.string.badge_waspada_rule)
    }

    /** Menu hanya berisi hal yang benar-benar ada: informasi akun, bantuan, tentang aplikasi. */
    private fun buildMenu(name: String, email: String) {
        val container = binding.containerMenu
        container.removeAllViews()
        addMenuRow(container, R.drawable.ic_nav_profile_outline, CategoryStyle.of("phishing"),
            R.string.profile_menu_account, R.string.profile_menu_account_sub) {
            showInfo(
                R.string.profile_account_dialog_title,
                getString(R.string.profile_account_dialog_body, name, email)
            )
        }
        addMenuRow(container, R.drawable.ic_help, CategoryStyle.of("data"),
            R.string.profile_menu_help, R.string.profile_menu_help_sub) {
            showInfo(R.string.profile_help_dialog_title, getString(R.string.profile_help_dialog_body))
        }
        addMenuRow(container, R.drawable.ic_info, CategoryStyle.of("akun"),
            R.string.profile_menu_about, R.string.profile_menu_about_sub) {
            showInfo(
                R.string.profile_about_dialog_title,
                getString(R.string.profile_about_dialog_body, appVersion())
            )
        }
    }

    private fun addMenuRow(
        container: ViewGroup,
        @DrawableRes icon: Int,
        accent: Accent,
        @StringRes title: Int,
        @StringRes sub: Int,
        onClick: () -> Unit
    ) {
        val row = ItemMenuRowBinding.inflate(layoutInflater, container, false)
        row.imageIcon.setImageResource(icon)
        row.imageIcon.applyAccent(accent)
        row.textTitle.setText(title)
        row.textSub.setText(sub)
        row.root.setOnClickListener { onClick() }
        container.addView(row.root)
    }

    private fun showInfo(@StringRes title: Int, message: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(R.string.profile_dialog_close, null)
            .show()
    }

    @Suppress("DEPRECATION")
    private fun appVersion(): String = try {
        val context = requireContext()
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0"
    } catch (e: Exception) {
        "1.0"
    }

    private fun confirmLogout() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.profile_logout_dialog_title)
            .setMessage(R.string.profile_logout_dialog_message)
            .setNegativeButton(R.string.profile_logout_cancel, null)
            .setPositiveButton(R.string.profile_logout_confirm) { _, _ ->
                // ZIP 12C: keluar di perangkat dulu, lalu server diminta mencabut token.
                // Dijalankan di scope aplikasi agar tidak batal saat layar berpindah ke Masuk.
                // Data belajar, kuis, dan simulasi di perangkat tidak disentuh.
                session.logout()
                val api = ApiProvider.get(requireContext().applicationContext)
                api.appScope.launch { api.auth.logout() }
                findNavController().navigate(R.id.action_global_to_login)
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
