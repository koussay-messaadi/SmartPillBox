package com.pillbox.smart.ui.scan

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.pillbox.smart.R
import com.pillbox.smart.data.preload.MedicationSeedData
import com.pillbox.smart.databinding.FragmentScanBinding

class ScanFragment : Fragment() {

    private var _binding: FragmentScanBinding? = null
    private val binding get() = _binding!!
    private var dayOfWeek: Int = 0
    private var scanAnimator: ObjectAnimator? = null
    private var detectedMedIndex: Int = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dayOfWeek = arguments?.getInt("dayOfWeek", 0) ?: 0

        binding.btnCloseScan.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnStartScan.setOnClickListener {
            startScanAnimation()
        }

        binding.btnScanAgain.setOnClickListener {
            binding.cardResult.visibility = View.GONE
            binding.btnStartScan.visibility = View.VISIBLE
            binding.tvScanStatus.visibility = View.GONE
        }

        binding.btnConfirmDetection.setOnClickListener {
            val bundle = bundleOf(
                "dayOfWeek" to dayOfWeek,
                "medicationId" to detectedMedIndex.toLong()
            )
            findNavController().navigate(R.id.action_scan_to_addMedication, bundle)
        }
    }

    private fun startScanAnimation() {
        binding.btnStartScan.visibility = View.GONE
        binding.tvScanStatus.visibility = View.VISIBLE
        binding.tvScanStatus.text = "Scanning…"

        scanAnimator = ObjectAnimator.ofFloat(binding.scanLine, "translationY", -200f, 200f).apply {
            duration = 1200
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = LinearInterpolator()
            start()
        }

        Handler(Looper.getMainLooper()).postDelayed({
            if (_binding != null) binding.tvScanStatus.text = "Analyzing with AI…"
        }, 1500)

        Handler(Looper.getMainLooper()).postDelayed({
            scanAnimator?.cancel()
            if (_binding != null) showDetectionResult()
        }, 3000)
    }

    private fun showDetectionResult() {
        val meds = MedicationSeedData.getMedications()
        detectedMedIndex = (meds.indices).random()
        val detected = meds[detectedMedIndex]
        val confidence = (85..98).random()

        binding.tvScanStatus.visibility = View.GONE
        binding.cardResult.visibility = View.VISIBLE
        binding.cardResult.alpha = 0f
        binding.cardResult.animate().alpha(1f).setDuration(400).start()

        binding.tvDetectedName.text = detected.name
        binding.tvDetectedGeneric.text = "${detected.genericName} · ${detected.dosage}"
        binding.tvDetectedConfidence.text = "Confidence: $confidence%"
        binding.tvDetectedCategory.text = detected.category

        binding.btnStartScan.visibility = View.GONE
    }

    override fun onDestroyView() {
        scanAnimator?.cancel()
        super.onDestroyView()
        _binding = null
    }
}
