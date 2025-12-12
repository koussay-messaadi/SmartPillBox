package com.pillbox.smart.ui.pillbox

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pillbox.smart.R
import com.pillbox.smart.data.db.entity.CompartmentStatus
import com.pillbox.smart.databinding.ItemCompartmentBinding
import com.pillbox.smart.util.DateTimeUtil

class CompartmentAdapter(
    private val onDayClick: (Int) -> Unit
) : ListAdapter<CompartmentUiItem, CompartmentAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemCompartmentBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CompartmentUiItem) {
            val ctx = binding.root.context
            binding.tvDayLabel.text = DateTimeUtil.dayShort(item.dayOfWeek)

            // Status icon + color
            when (item.compartment.status) {
                CompartmentStatus.EMPTY -> {
                    binding.tvStatusIcon.text = "○"
                    binding.tvStatusIcon.setTextColor(ContextCompat.getColor(ctx, R.color.text_hint))
                    binding.tvMedName.text = "Empty"
                    binding.tvMedName.setTextColor(ContextCompat.getColor(ctx, R.color.text_hint))
                    binding.tvPillCount.text = "0 pills"
                }
                CompartmentStatus.FILLED -> {
                    binding.tvStatusIcon.text = "●"
                    val color = try {
                        Color.parseColor(item.medication?.colorHex ?: "#7C4DFF")
                    } catch (e: Exception) {
                        ContextCompat.getColor(ctx, R.color.primary)
                    }
                    binding.tvStatusIcon.setTextColor(color)
                    binding.tvDayLabel.setTextColor(color)
                    binding.tvMedName.text = item.medication?.name ?: "Medication"
                    binding.tvMedName.setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
                    binding.tvPillCount.text = "${item.compartment.pillCount} pills"
                }
                CompartmentStatus.TAKEN -> {
                    binding.tvStatusIcon.text = "✓"
                    binding.tvStatusIcon.setTextColor(ContextCompat.getColor(ctx, R.color.status_taken))
                    binding.tvMedName.text = item.medication?.name ?: "Taken"
                    binding.tvMedName.setTextColor(ContextCompat.getColor(ctx, R.color.status_taken))
                    binding.tvPillCount.text = "Done"
                }
            }

            // Selection border
            binding.root.strokeColor = if (item.isSelected)
                ContextCompat.getColor(ctx, R.color.primary)
            else
                ContextCompat.getColor(ctx, R.color.divider)
            binding.root.strokeWidth = if (item.isSelected) 3 else 1

            binding.root.setOnClickListener { onDayClick(item.dayOfWeek) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCompartmentBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<CompartmentUiItem>() {
        override fun areItemsTheSame(old: CompartmentUiItem, new: CompartmentUiItem) =
            old.dayOfWeek == new.dayOfWeek
        override fun areContentsTheSame(old: CompartmentUiItem, new: CompartmentUiItem) = old == new
    }
}
