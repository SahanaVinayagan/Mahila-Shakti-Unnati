package com.example.mahilashaktiunnati.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mahilashaktiunnati.data.model.Repayment
import com.example.mahilashaktiunnati.databinding.ItemRepaymentBinding
import java.text.SimpleDateFormat
import java.util.*

class RepaymentAdapter : ListAdapter<Repayment, RepaymentAdapter.RepaymentViewHolder>(RepaymentDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RepaymentViewHolder {
        val binding = ItemRepaymentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RepaymentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RepaymentViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class RepaymentViewHolder(private val binding: ItemRepaymentBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        fun bind(repayment: Repayment) {
            binding.tvAmount.text = "₹ ${repayment.amountPaid}"
            binding.tvDate.text = sdf.format(Date(repayment.date))
        }
    }

    class RepaymentDiffCallback : DiffUtil.ItemCallback<Repayment>() {
        override fun areItemsTheSame(oldItem: Repayment, newItem: Repayment) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Repayment, newItem: Repayment) = oldItem == newItem
    }
}
