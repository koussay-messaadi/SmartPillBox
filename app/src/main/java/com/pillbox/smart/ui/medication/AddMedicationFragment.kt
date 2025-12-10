package com.pillbox.smart.ui.medication

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.chip.Chip
import com.pillbox.smart.R
import com.pillbox.smart.data.db.entity.MedicationEntity
import com.pillbox.smart.databinding.FragmentAddMedicationBinding
import com.pillbox.smart.util.DateTimeUtil
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

class AddMedicationFragment : Fragment() {

    private var _binding: FragmentAddMedicationBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AddMedicationViewModel by viewModels()

    private val scheduledTimes = mutableListOf<Pair<Int, Int>>()
    private var pillsPerDose = 1
    private var selectedMedication: MedicationEntity? = null
    private var selectedDay = 0
    private var argMedicationId = -1L

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddMedicationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        selectedDay = arguments?.getInt("dayOfWeek", 0) ?: 0
        argMedicationId = arguments?.getLong("medicationId", -1L) ?: -1L

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
        setupMedicationDropdown()
        setupDayChips()
        setupDosePicker()
        setupAddTime()
        setupSave()
        observeSaveSuccess()
    }

    private fun setupMedicationDropdown() {
        viewLifecycleOwner.lifecycleScope.launch {
            val meds = viewModel.allMedications.first()
            val names = meds.map { "${it.name} (${it.dosage})" }
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, names)
            binding.dropdownMedication.setAdapter(adapter)
            binding.dropdownMedication.setOnItemClickListener { _, _, position, _ ->
                selectedMedication = meds[position]
                selectedMedication?.let { med ->
                    viewModel.checkInteractions(med.id)
                }
            }

            // Pre-select if medicationId was passed (from scan)
            if (argMedicationId >= 0 && argMedicationId < meds.size) {
                selectedMedication = meds[argMedicationId.toInt()]
                binding.dropdownMedication.setText(names[argMedicationId.toInt()], false)
                viewModel.checkInteractions(selectedMedication!!.id)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.interactionWarning.collect { interaction ->
                if (interaction != null) {
                    binding.cardInteractionWarning.visibility = View.VISIBLE
                    binding.tvInteractionWarning.text = interaction.description
                } else {
                    binding.cardInteractionWarning.visibility = View.GONE
                }
            }
        }
    }

    private fun setupDayChips() {
        val days = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
        days.forEachIndexed { index, label ->
            val chip = Chip(requireContext()).apply {
                text = label
                isCheckable = true
                isChecked = index == selectedDay
            }
            chip.setOnCheckedChangeListener { _, checked ->
                if (checked) selectedDay = index
            }
            binding.chipGroupDays.addView(chip)
        }
    }

    private fun setupDosePicker() {
        binding.btnDecrease.setOnClickListener {
            if (pillsPerDose > 1) {
                pillsPerDose--
                binding.tvPillsPerDose.text = pillsPerDose.toString()
            }
        }
        binding.btnIncrease.setOnClickListener {
            if (pillsPerDose < 5) {
                pillsPerDose++
                binding.tvPillsPerDose.text = pillsPerDose.toString()
            }
        }
    }

    private fun setupAddTime() {
        binding.btnAddTime.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(requireContext(), { _, hour, minute ->
                scheduledTimes.add(Pair(hour, minute))
                addTimeView(hour, minute)
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }
    }

    private fun addTimeView(hour: Int, minute: Int) {
        val tv = TextView(requireContext()).apply {
            text = "⏰ ${DateTimeUtil.formatTime(hour, minute)}"
            textSize = 15f
            setTextColor(resources.getColor(R.color.text_primary, null))
            setPadding(0, 8, 0, 8)
        }
        binding.layoutTimes.addView(tv)
    }

    private fun setupSave() {
        binding.btnSave.setOnClickListener {
            val med = selectedMedication
            if (med == null) {
                Toast.makeText(context, "Please select a medication", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (scheduledTimes.isEmpty()) {
                Toast.makeText(context, "Please add at least one time", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.saveSchedule(med, selectedDay, scheduledTimes, pillsPerDose)
        }
    }

    private fun observeSaveSuccess() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.saveSuccess.collect { success ->
                if (success) {
                    Toast.makeText(context, "✅ Medication saved & alarm set!", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack(R.id.pillBoxFragment, false)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
