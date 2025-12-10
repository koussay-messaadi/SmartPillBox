package com.pillbox.smart.ui.medication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.pillbox.smart.PillBoxApplication
import com.pillbox.smart.R
import com.pillbox.smart.alarm.AlarmScheduler
import com.pillbox.smart.databinding.FragmentMedicationDetailBinding
import com.pillbox.smart.util.DateTimeUtil
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MedicationDetailFragment : Fragment() {

    private var _binding: FragmentMedicationDetailBinding? = null
    private val binding get() = _binding!!
    private var medicationId: Long = 0L
    private var dayOfWeek: Int = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMedicationDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        medicationId = arguments?.getLong("medicationId", 0L) ?: 0L
        dayOfWeek = arguments?.getInt("dayOfWeek", 0) ?: 0

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }

        viewLifecycleOwner.lifecycleScope.launch {
            val app = requireActivity().application as PillBoxApplication
            val med = app.medicationRepository.getMedicationById(medicationId) ?: return@launch

            binding.tvMedName.text = med.name
            binding.tvGeneric.text = "${med.genericName} · ${med.dosage}"
            binding.tvCategory.text = med.category
            binding.tvDescription.text = med.description
            binding.tvSideEffects.text = med.sideEffects
            binding.tvFoodNote.text = med.foodNote

            // Load schedules for this med
            val schedules = app.scheduleRepository.getSchedulesForMedication(med.id).first()
            binding.rvSchedules.visibility = View.GONE

            binding.btnEdit.setOnClickListener {
                val bundle = bundleOf("dayOfWeek" to dayOfWeek, "medicationId" to med.id)
                findNavController().navigate(R.id.action_medicationDetail_to_addMedication, bundle)
            }

            binding.btnDelete.setOnClickListener {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Delete Medication")
                    .setMessage("Remove ${med.name} from this compartment and cancel all its alarms?")
                    .setPositiveButton("Delete") { _, _ ->
                        viewLifecycleOwner.lifecycleScope.launch {
                            val sc = app.scheduleRepository.getSchedulesForMedication(med.id).first()
                            sc.forEach { s ->
                                AlarmScheduler.cancelAlarm(requireContext(), s.alarmRequestCode)
                            }
                            app.scheduleRepository.deleteSchedulesForMedication(med.id)
                            app.medicationRepository.clearCompartment(dayOfWeek)
                            Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show()
                            findNavController().popBackStack()
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
