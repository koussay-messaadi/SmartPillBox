package com.pillbox.smart.ui.home

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pillbox.smart.R
import com.pillbox.smart.data.db.entity.IntakeStatus
import com.pillbox.smart.databinding.ItemScheduleBinding
import com.pillbox.smart.util.DateTimeUtil

class ScheduleAdapter : ListAdapter<ScheduleUiItem, ScheduleAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemScheduleBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ScheduleUiItem) {
            binding.tvTime.text = DateTimeUtil.formatTime(item.timeHour, item.timeMinute)
            binding.tvMedName.text = item.medicationName
            binding.tvDosage.text = item.dosage

            try {
                val color = Color.parseColor(item.colorHex)
                binding.viewColorStrip.setBackgroundColor(color)
                binding.tvTime.setTextColor(color)
            } catch (e: Exception) {
                binding.viewColorStrip.setBackgroundColor(
                    ContextCompat.getColor(binding.root.context, R.color.primary)
                )
            }

            when (item.status) {
                IntakeStatus.TAKEN -> {
                    binding.tvStatus.text = "✅ Taken"
                    binding.tvStatus.setTextColor(
                        ContextCompat.getColor(binding.root.context, R.color.status_taken)
                    )
                }
                IntakeStatus.MISSED -> {
                    binding.tvStatus.text = "❌ Missed"
                    binding.tvStatus.setTextColor(
                        ContextCompat.getColor(binding.root.context, R.color.status_missed)
                    )
                }
                IntakeStatus.SNOOZED -> {
                    binding.tvStatus.text = "⏰ Snoozed"
                    binding.tvStatus.setTextColor(
                        ContextCompat.getColor(binding.root.context, R.color.accent_amber)
                    )
                }
                else -> {
                    binding.tvStatus.text = "⏳ Pending"
                    binding.tvStatus.setTextColor(
                        ContextCompat.getColor(binding.root.context, R.color.status_pending)
                    )
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemScheduleBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<ScheduleUiItem>() {
        override fun areItemsTheSame(old: ScheduleUiItem, new: ScheduleUiItem) =
            old.scheduleId == new.scheduleId
        override fun areContentsTheSame(old: ScheduleUiItem, new: ScheduleUiItem) = old == new
    }
}
