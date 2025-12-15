package com.pillbox.smart.ui.report

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.pillbox.smart.R
import com.pillbox.smart.databinding.FragmentReportBinding
import kotlinx.coroutines.launch

class ReportFragment : Fragment() {

    private var _binding: FragmentReportBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ReportViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvWeekRange.text = viewModel.weekRangeDisplay
        setupChart()
        observeStats()
    }

    private fun setupChart() {
        binding.barChart.apply {
            description.isEnabled = false
            setDrawGridBackground(false)
            setBackgroundColor(Color.TRANSPARENT)
            legend.isEnabled = false
            setTouchEnabled(false)
            animateY(800)

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                textColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)
                gridColor = ContextCompat.getColor(requireContext(), R.color.chart_grid)
                setDrawAxisLine(false)
                granularity = 1f
                valueFormatter = IndexAxisValueFormatter(arrayOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun"))
            }
            axisLeft.apply {
                textColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)
                gridColor = ContextCompat.getColor(requireContext(), R.color.chart_grid)
                axisMinimum = 0f
                setDrawAxisLine(false)
            }
            axisRight.isEnabled = false
        }
    }

    private fun observeStats() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.stats.collect { stats ->
                binding.tvAdherencePercent.text = "${stats.adherencePercent}%"
                binding.tvTakenTotal.text = stats.taken.toString()
                binding.tvMissedTotal.text = stats.missed.toString()
                binding.tvStreakReport.text = "${stats.streak} 🔥"

                // Adherence color
                val color = when {
                    stats.adherencePercent >= 80 -> ContextCompat.getColor(requireContext(), R.color.status_taken)
                    stats.adherencePercent >= 50 -> ContextCompat.getColor(requireContext(), R.color.accent_orange)
                    else -> ContextCompat.getColor(requireContext(), R.color.status_missed)
                }
                binding.tvAdherencePercent.setTextColor(color)

                // Update chart
                val entries = stats.dailyTaken.mapIndexed { index, count ->
                    BarEntry(index.toFloat(), count.toFloat())
                }
                val dataSet = BarDataSet(entries, "Doses Taken").apply {
                    this.color = ContextCompat.getColor(requireContext(), R.color.primary)
                    valueTextColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)
                    valueTextSize = 10f
                }
                binding.barChart.data = BarData(dataSet).apply { barWidth = 0.6f }
                binding.barChart.invalidate()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadStats()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
