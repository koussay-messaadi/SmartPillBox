package com.pillbox.smart.ui.settings

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.pillbox.smart.PillBoxApplication
import com.pillbox.smart.databinding.FragmentSettingsBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val escalationOptions = listOf(5, 15, 30, 60)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val prefs = requireContext().getSharedPreferences("pillbox_prefs", Context.MODE_PRIVATE)

        // TTS toggle
        val ttsEnabled = prefs.getBoolean("tts_enabled", true)
        binding.switchTts.isChecked = ttsEnabled
        binding.switchTts.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean("tts_enabled", checked).apply()
            val msg = if (checked) "Voice alerts enabled" else "Voice alerts disabled"
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }

        // Escalation delay slider
        val savedDelay = prefs.getInt("escalation_delay", 15)
        val savedIndex = escalationOptions.indexOf(savedDelay).coerceAtLeast(0)
        binding.seekbarEscalation.progress = savedIndex
        binding.tvEscalationValue.text = "$savedDelay min"

        binding.seekbarEscalation.setOnSeekBarChangeListener(object :
            android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                val delay = escalationOptions[progress]
                binding.tvEscalationValue.text = "$delay min"
                prefs.edit().putInt("escalation_delay", delay).apply()
            }
            override fun onStartTrackingTouch(sb: android.widget.SeekBar?) {}
            override fun onStopTrackingTouch(sb: android.widget.SeekBar?) {}
        })

        // Reset all data
        binding.btnReset.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Reset All Data")
                .setMessage("This will delete all medications, schedules, and logs. This cannot be undone.")
                .setPositiveButton("Reset") { _, _ ->
                    CoroutineScope(Dispatchers.IO).launch {
                        val app = requireActivity().application as PillBoxApplication
                        app.database.medicationDao().getAllMedications().collect { meds ->
                            meds.forEach { med ->
                                if (!med.isPreloaded) app.database.medicationDao().deleteMedication(med)
                            }
                            return@collect
                        }
                    }
                    Toast.makeText(context, "Data reset complete", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
