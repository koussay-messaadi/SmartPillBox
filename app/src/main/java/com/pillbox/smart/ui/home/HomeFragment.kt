package com.pillbox.smart.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.pillbox.smart.databinding.FragmentHomeBinding
import com.pillbox.smart.util.DateTimeUtil
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()
    private lateinit var adapter: ScheduleAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupHeader()
        observeViewModel()
    }

    private fun setupHeader() {
        binding.tvGreeting.text = viewModel.greeting
        binding.tvDate.text = viewModel.todayDisplay
        binding.tvTodayDay.text = DateTimeUtil.dayLabel(DateTimeUtil.todayIndex())
    }

    private fun setupRecyclerView() {
        adapter = ScheduleAdapter()
        binding.rvSchedule.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSchedule.adapter = adapter
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.scheduleItems.collect { items ->
                adapter.submitList(items)
                binding.layoutEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
                binding.rvSchedule.visibility = if (items.isEmpty()) View.GONE else View.VISIBLE
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.takenCount.collect { binding.tvTakenCount.text = it.toString() }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.missedCount.collect { binding.tvMissedCount.text = it.toString() }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.streak.collect { binding.tvStreak.text = it.toString() }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
