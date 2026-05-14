package com.kalavidara.balaga

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.chip.Chip
import com.kalavidara.balaga.databinding.FragmentArtistStep1Binding
import com.kalavidara.balaga.databinding.FragmentArtistStep2Binding
import com.kalavidara.balaga.databinding.FragmentArtistStep3Binding

class ArtistStep1Fragment : Fragment() {
    private var _binding: FragmentArtistStep1Binding? = null
    private val binding get() = _binding!!
    private val viewModel: ArtistSetupViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentArtistStep1Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Pre-fill fields from ViewModel
        binding.etGroupName.setText(viewModel.groupName.value)
        binding.etLeadContact.setText(viewModel.leadContact.value)
        binding.etPhone.setText(viewModel.phoneNumber.value)
        binding.etTaluk.setText(viewModel.taluk.value)

        binding.etGroupName.doAfterTextChanged { viewModel.groupName.value = it.toString() }
        binding.etLeadContact.doAfterTextChanged { viewModel.leadContact.value = it.toString() }
        binding.etPhone.doAfterTextChanged { viewModel.phoneNumber.value = it.toString() }
        binding.etTaluk.doAfterTextChanged { viewModel.taluk.value = it.toString() }

        val districts = arrayOf("Bagalkot", "Bengaluru", "Mysuru", "Udupi", "Dharwad")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, districts)
        binding.actvDistrict.setAdapter(adapter)
        binding.actvDistrict.setOnItemClickListener { _, _, position, _ ->
            viewModel.district.value = districts[position]
        }

        val artForms = listOf("Yakshagana", "Dollu Kunitha", "Kamsale", "Sugama Sangeetha")
        artForms.forEach { form ->
            val chip = Chip(requireContext())
            chip.text = form
            chip.isCheckable = true
            chip.setOnCheckedChangeListener { _, isChecked ->
                val current = viewModel.artForms.value?.toMutableList() ?: mutableListOf()
                if (isChecked) current.add(form) else current.remove(form)
                viewModel.artForms.value = current
            }
            binding.chipGroupArtForms.addView(chip)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class ArtistStep2Fragment : Fragment() {
    private var _binding: FragmentArtistStep2Binding? = null
    private val binding get() = _binding!!
    private val viewModel: ArtistSetupViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentArtistStep2Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.etGroupSize.doAfterTextChanged { viewModel.groupSize.value = it.toString().toIntOrNull() ?: 0 }
        binding.etExperience.doAfterTextChanged { viewModel.experience.value = it.toString() }
        binding.etDuration.doAfterTextChanged { viewModel.duration.value = it.toString() }
        binding.etRate.doAfterTextChanged { viewModel.rate.value = it.toString().toIntOrNull() ?: 0 }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class ArtistStep3Fragment : Fragment() {
    private var _binding: FragmentArtistStep3Binding? = null
    private val binding get() = _binding!!
    private val viewModel: ArtistSetupViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentArtistStep3Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Hide upload buttons as we are not using Storage
        binding.btnUploadProfile.visibility = View.GONE
        binding.btnAddPhotos.visibility = View.GONE
        
        binding.etDescription.doAfterTextChanged { viewModel.description.value = it.toString() }
        binding.etVideoLink.doAfterTextChanged { viewModel.videoLink.value = it.toString() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}