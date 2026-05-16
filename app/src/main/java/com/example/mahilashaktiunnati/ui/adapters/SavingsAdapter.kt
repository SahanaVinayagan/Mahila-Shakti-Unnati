package com.example.mahilashaktiunnati.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mahilashaktiunnati.data.model.SavingsWithMember
import com.example.mahilashaktiunnati.databinding.ItemSavingBinding
import java.text.SimpleDateFormat
import java.util.*

class SavingsAdapter : ListAdapter<SavingsWithMember, SavingsAdapter.SavingsViewHolder>(SavingsDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavingsViewHolder {
        val binding = ItemSavingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SavingsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SavingsViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class SavingsViewHolder(private val binding: ItemSavingBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

        fun bind(item: SavingsWithMember) {
            val saving = item.savings
            val member = item.member
            
            binding.tvMemberName.text = member.name
            binding.tvAmount.text = String.format(Locale.getDefault(), "₹ %.2f", saving.amount)
            binding.tvDate.text = sdf.format(Date(saving.date))
            binding.tvStatus.text = saving.status.uppercase()
        }
    }

    class SavingsDiffCallback : DiffUtil.ItemCallback<SavingsWithMember>() {
        override fun areItemsTheSame(oldItem: SavingsWithMember, newItem: SavingsWithMember) = 
            oldItem.savings.id == newItem.savings.id
        override fun areContentsTheSame(oldItem: SavingsWithMember, newItem: SavingsWithMember) = 
            oldItem == newItem
    }
}
