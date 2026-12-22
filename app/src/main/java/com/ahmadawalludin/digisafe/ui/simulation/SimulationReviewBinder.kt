package com.ahmadawalludin.digisafe.ui.simulation

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.simulation.SimChoice
import com.ahmadawalludin.digisafe.data.simulation.SimResult
import com.ahmadawalludin.digisafe.data.simulation.SimulationScoring
import com.ahmadawalludin.digisafe.databinding.ItemSimReviewBinding

/** Dipakai bersama oleh halaman Hasil dan Detail Riwayat agar tampilan rincian keputusan sama. */
internal object SimulationReviewBinder {

    fun bind(context: Context, inflater: LayoutInflater, container: LinearLayout, result: SimResult) {
        container.removeAllViews()
        for ((index, stepResult) in result.steps.withIndex()) {
            val row = ItemSimReviewBinding.inflate(inflater, container, false)
            val level = stepResult.chosen.level
            row.textNumber.text = context.getString(R.string.sim_review_number, index + 1)
            row.badgeSafe.visibility = if (level == SimChoice.SAFE) View.VISIBLE else View.GONE
            row.badgeFair.visibility = if (level == SimChoice.FAIR) View.VISIBLE else View.GONE
            row.badgeRisky.visibility = if (level == SimChoice.RISKY) View.VISIBLE else View.GONE
            row.textSituation.text = stepResult.step.situation
            row.textQuestion.text = stepResult.step.question

            row.textYourChoice.text = context.getString(R.string.sim_review_yours, stepResult.chosen.text)
            row.textYourChoice.setTextColor(
                ContextCompat.getColor(
                    context,
                    when (level) {
                        SimChoice.SAFE -> R.color.ds_safe_dark
                        SimChoice.FAIR -> R.color.ds_blue_dark
                        SimChoice.RISKY -> R.color.ds_danger_dark
                    }
                )
            )
            row.textResponse.text = context.getString(R.string.sim_review_response, stepResult.chosen.response)
            if (level == SimChoice.SAFE) {
                row.textSafest.visibility = View.GONE
            } else {
                row.textSafest.visibility = View.VISIBLE
                row.textSafest.text = context.getString(R.string.sim_safest, stepResult.safest.text)
            }
            row.textExplanation.text = stepResult.chosen.explanation
            container.addView(row.root)
        }
    }

    /** Judul dan isi evaluasi sesuai nilai. */
    fun verdictTexts(score: Int): Pair<Int, Int> = when (SimulationScoring.verdict(score)) {
        SimulationScoring.Verdict.EXCELLENT ->
            R.string.sim_verdict_excellent_title to R.string.sim_verdict_excellent_body
        SimulationScoring.Verdict.GOOD ->
            R.string.sim_verdict_good_title to R.string.sim_verdict_good_body
        SimulationScoring.Verdict.NEEDS_PRACTICE ->
            R.string.sim_verdict_low_title to R.string.sim_verdict_low_body
    }
}
