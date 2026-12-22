package com.ahmadawalludin.digisafe.ui.learn

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.learning.LearningMaterial
import com.ahmadawalludin.digisafe.data.illustration.IllustrationRegistry
import com.ahmadawalludin.digisafe.data.learning.LearningRepository
import com.ahmadawalludin.digisafe.data.local.ProgressStore
import com.ahmadawalludin.digisafe.data.remote.ApiProvider
import kotlinx.coroutines.launch
import com.ahmadawalludin.digisafe.databinding.FragmentMaterialDetailBinding
import com.ahmadawalludin.digisafe.databinding.ItemDashMaterialBinding
import com.ahmadawalludin.digisafe.databinding.ItemTipBinding

class MaterialDetailFragment : Fragment() {

    private var _binding: FragmentMaterialDetailBinding? = null
    private val binding get() = _binding!!

    private lateinit var progress: ProgressStore
    private var material: LearningMaterial? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMaterialDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        progress = ProgressStore(requireContext())
        binding.buttonBack.setOnClickListener { findNavController().popBackStack() }

        val found = LearningRepository.materialById(arguments?.getString(ARG_MATERIAL_ID))
        if (found == null) {
            // ID materi tidak dikenal: kembali ke halaman sebelumnya
            view.post { if (isAdded) findNavController().popBackStack() }
            return
        }
        material = found
        bindMaterial(found)
    }

    private fun bindMaterial(m: LearningMaterial) {
        val category = LearningRepository.categoryById(m.categoryId)
        binding.textCategory.text = category?.name.orEmpty()
        binding.textTitle.text = m.title
        binding.textMeta.text = getString(R.string.material_read_time, m.readMinutes)

        // Ilustrasi pendukung (lokal). Jika tidak ada, kartu gambar disembunyikan.
        val art = IllustrationRegistry.forMaterial(m.id)
        if (art != null) {
            binding.imageIllustration.setImageResource(art.drawableRes)
            binding.imageIllustration.contentDescription = getString(art.descriptionRes)
            binding.cardIllustration.visibility = View.VISIBLE
        } else {
            binding.cardIllustration.visibility = View.GONE
        }

        // Penjelasan: satu TextView per paragraf
        binding.containerBody.removeAllViews()
        for (paragraph in m.body) {
            val text = layoutInflater.inflate(
                R.layout.item_paragraph, binding.containerBody, false
            ) as TextView
            text.text = paragraph
            binding.containerBody.addView(text)
        }

        binding.textExample.text = m.example

        binding.containerTips.removeAllViews()
        for (tip in m.tips) {
            val row = ItemTipBinding.inflate(layoutInflater, binding.containerTips, false)
            row.textTip.text = tip
            binding.containerTips.addView(row.root)
        }

        binding.textRecap.text = m.recap

        binding.buttonComplete.setOnClickListener {
            // ZIP 12D: simpan di perangkat + catat antrean, lalu kirim ke server di latar belakang
            // (tidak menghambat layar; tanpa internet perubahan tetap aman dan dikirim nanti).
            val api = ApiProvider.get(requireContext().applicationContext)
            api.progressSync.recordUserChange(m.id, !progress.isCompleted(m.id))
            api.appScope.launch { api.progressSync.sync() }
            renderCompleted(m)
        }
        renderCompleted(m)
        bindRelated(m)
    }

    private fun renderCompleted(m: LearningMaterial) {
        val done = progress.isCompleted(m.id)
        binding.badgeDone.visibility = if (done) View.VISIBLE else View.GONE
        binding.buttonComplete.setText(
            if (done) R.string.material_unmark else R.string.material_mark_done
        )
    }

    private fun bindRelated(m: LearningMaterial) {
        val others = LearningRepository.materialsOf(m.categoryId).filter { it.id != m.id }
        binding.groupRelated.visibility = if (others.isEmpty()) View.GONE else View.VISIBLE
        val completed = progress.completedIds()
        val container = binding.containerRelated
        container.removeAllViews()
        val category = LearningRepository.categoryById(m.categoryId)
        for (other in others) {
            val row = ItemDashMaterialBinding.inflate(layoutInflater, container, false)
            row.imageIcon.setImageResource(category?.iconRes ?: R.drawable.ic_cat_account)
            row.textCategory.text = category?.name.orEmpty()
            row.textTitle.text = other.title
            row.textDescription.text = other.summary
            row.textMeta.text = if (other.id in completed) {
                getString(R.string.material_meta_done, other.readMinutes)
            } else {
                getString(R.string.material_meta, other.readMinutes)
            }
            val open = View.OnClickListener { openMaterial(other.id, replaceCurrent = true) }
            row.root.setOnClickListener(open)
            row.buttonOpen.setOnClickListener(open)
            container.addView(row.root)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
