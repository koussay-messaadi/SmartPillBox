package com.pillbox.smart.ui.pillbox

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.pillbox.smart.R
import com.pillbox.smart.databinding.FragmentPillBoxBinding
import com.pillbox.smart.util.DateTimeUtil
import kotlinx.coroutines.launch

class PillBoxFragment : Fragment() {

    private var _binding: FragmentPillBoxBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PillBoxViewModel by viewModels()
    private lateinit var compartmentAdapter: CompartmentAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPillBoxBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupGrid()
        setupSimulator()
        observeViewModel()
    }

    private fun setupGrid() {
        compartmentAdapter = CompartmentAdapter { day ->
            viewModel.selectDay(day)
        }
        binding.rvCompartments.layoutManager = GridLayoutManager(requireContext(), 4)
        binding.rvCompartments.adapter = compartmentAdapter
    }

    private fun setupSimulator() {
        binding.seekbarPillCount.setOnSeekBarChangeListener(object :
            android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                binding.tvPillCountValue.text = progress.toString()
            }
            override fun onStartTrackingTouch(sb: android.widget.SeekBar?) {}
            override fun onStopTrackingTouch(sb: android.widget.SeekBar?) {}
        })

        binding.btnPlacePill.setOnClickListener {
            val selected = viewModel.selectedDay.value
            if (selected == -1) {
                Toast.makeText(context, "Select a day compartment first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val comp = viewModel.getSelectedCompartment()
            if (comp?.compartment?.medicationId == null) {
                val bundle = bundleOf("dayOfWeek" to selected, "medicationId" to -1L)
                findNavController().navigate(R.id.action_pillBox_to_addMedication, bundle)
            } else {
                val count = binding.seekbarPillCount.progress
                viewModel.placePill(count)
                Toast.makeText(context, "💊 ${count} pill(s) placed in ${DateTimeUtil.dayLabel(selected)}", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnRemovePill.setOnClickListener {
            val selected = viewModel.selectedDay.value
            if (selected == -1) {
                Toast.makeText(context, "Select a day compartment first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.removePill()
            Toast.makeText(context, "Pill removed from ${DateTimeUtil.dayLabel(selected)}", Toast.LENGTH_SHORT).show()
        }

        binding.btnScanPill.setOnClickListener {
            val selected = viewModel.selectedDay.value
            if (selected == -1) {
                Toast.makeText(context, "Select a day compartment first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val bundle = bundleOf("dayOfWeek" to selected)
            findNavController().navigate(R.id.action_pillBox_to_scan, bundle)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.compartmentItems.collect { items ->
                compartmentAdapter.submitList(items)
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.selectedDay.collect { day ->
                binding.tvSelectedDay.text = if (day == -1) "No day selected" else DateTimeUtil.dayLabel(day)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
