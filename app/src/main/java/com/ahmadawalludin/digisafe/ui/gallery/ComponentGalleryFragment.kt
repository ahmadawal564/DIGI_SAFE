package com.ahmadawalludin.digisafe.ui.gallery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.NavHostFragment
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.databinding.FragmentComponentGalleryBinding

class ComponentGalleryFragment : Fragment() {

    private var _binding: FragmentComponentGalleryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentComponentGalleryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonBack.setOnClickListener {
            NavHostFragment.findNavController(this).popBackStack()
        }

        // Contoh tampilan kolom input yang salah
        binding.layoutEmailError.error = getString(R.string.gallery_error_sample)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
