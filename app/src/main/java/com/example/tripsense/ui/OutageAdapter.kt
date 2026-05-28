package com.example.tripsense.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.tripsense.databinding.ItemOutageBinding
import com.example.tripsense.model.Outage

class OutageAdapter : ListAdapter<Outage, OutageAdapter.OutageViewHolder>(OutageDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OutageViewHolder {
        val binding = ItemOutageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OutageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OutageViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class OutageViewHolder(private val binding: ItemOutageBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(outage: Outage) {
            binding.tvLocationName.text = outage.locationName
            binding.tvDate.text = "Date: ${outage.date}"
            binding.tvTime.text = "Time: ${outage.startTime} - ${outage.endTime}"
            if (outage.description.isNotEmpty()) {
                binding.tvDescription.text = outage.description
                binding.tvDescription.visibility = View.VISIBLE
            } else {
                binding.tvDescription.visibility = View.GONE
            }
        }
    }

    class OutageDiffCallback : DiffUtil.ItemCallback<Outage>() {
        override fun areItemsTheSame(oldItem: Outage, newItem: Outage): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Outage, newItem: Outage): Boolean {
            return oldItem == newItem
        }
    }
}