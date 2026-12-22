package com.ahmadawalludin.digisafe.ui.learn

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.learning.LearningRepository
import com.ahmadawalludin.digisafe.data.local.ProgressStore
import com.ahmadawalludin.digisafe.databinding.FragmentLearnBinding
import com.ahmadawalludin.digisafe.databinding.ItemMaterialCardBinding
import com.ahmadawalludin.digisafe.databinding.ItemFilterChipBinding
import com.ahmadawalludin.digisafe.ui.auth.hideKeyboard
import com.ahmadawalludin.digisafe.ui.common.bindMaterial
import com.ahmadawalludin.digisafe.ui.home.HomeLogic
import com.ahmadawalludin.digisafe.ui.quiz.openQuizCatalog

class LearnFragment : Fragment() {

    private var _binding: FragmentLearnBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: LearnViewModel
    private lateinit var progress: ProgressStore

    /** ID chip di layar -> ID kategori (null = "Semua"). */
    private val chipCategory = HashMap<Int, String?>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLearnBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[LearnViewModel::class.java]
        progress = ProgressStore(requireContext())

        setupSearch()
        setupChips()

        // Tab Materi | Kuis: "Kuis" membuka katalog kuis
        binding.chipModeKuis.setOnClickListener { openQuizCatalog() }
    }

    override fun onResume() {
        super.onResume()
        // Dipanggil juga saat kembali dari detail materi: tanda "Selesai" ikut diperbarui
        if (_binding != null) binding.chipModeMateri.isChecked = true
        renderAll()
    }

    private fun setupSearch() {
        binding.inputSearch.setText(viewModel.query)
        binding.inputSearch.doAfterTextChanged { text ->
            viewModel.query = text?.toString().orEmpty()
            renderList()
        }
        binding.inputSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                hideKeyboard()
                true
            } else {
                false
            }
        }
    }

    private fun setupChips() {
        chipCategory.clear()
        binding.chipGroup.removeAllViews()

        val options: List<Pair<String?, String>> =
            listOf<Pair<String?, String>>(null to getString(R.string.learn_filter_all)) +
                LearningRepository.categories.map { it.id to it.name }

        var selectedChip: View? = null
        for ((categoryId, label) in options) {
            val chip = ItemFilterChipBinding.inflate(layoutInflater, binding.chipGroup, false).root
            chip.id = View.generateViewId()
            chip.text = label
            binding.chipGroup.addView(chip)
            chipCategory[chip.id] = categoryId
            if (categoryId == viewModel.selectedCategoryId) {
                binding.chipGroup.check(chip.id)
                selectedChip = chip
            }
        }
        if (selectedChip == null) {
            binding.chipGroup.check(binding.chipGroup.getChildAt(0).id)
        }

        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val chosen = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            viewModel.selectedCategoryId = chipCategory[chosen]
            renderAll()
        }

        // Geser agar chip kategori yang terpilih (mis. dari Beranda) terlihat
        selectedChip?.let { chip ->
            chip.post { _binding?.chipScroll?.scrollTo(maxOf(0, chip.left - 48), 0) }
        }
    }

    private fun renderAll() {
        if (_binding == null) return
        renderProgress()
        renderList()
    }

    private fun renderProgress() {
        val total = LearningRepository.materials.size
        val done = progress.completedCount()
        binding.textProgressSummary.text = getString(R.string.learn_progress_summary, done, total)
        val percent = HomeLogic.percent(done, total)
        binding.progressOverall.setProgressCompat(percent, false)
        binding.textProgressPercent.text = getString(R.string.dash_progress_percent, percent)
    }

    private fun renderList() {
        if (_binding == null) return
        val categoryId = viewModel.selectedCategoryId
        val results = LearningRepository.search(categoryId, viewModel.query)
        val completed = progress.completedIds()

        binding.textCategoryDesc.text =
            LearningRepository.categoryById(categoryId)?.description
                ?: getString(R.string.learn_all_desc)

        val container = binding.containerMaterials
        container.removeAllViews()
        binding.textListCount.text = getString(R.string.learn_list_count, results.size)
        for (material in results) {
            val row = ItemMaterialCardBinding.inflate(layoutInflater, container, false)
            row.bindMaterial(material, material.id in completed)
            row.root.setOnClickListener {
                hideKeyboard()
                openMaterial(material.id)
            }
            container.addView(row.root)
        }
        binding.groupEmpty.visibility = if (results.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
