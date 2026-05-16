package com.example.mahilashaktiunnati.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mahilashaktiunnati.data.model.LoanWithMember
import com.example.mahilashaktiunnati.databinding.ItemLoanBinding
import java.text.SimpleDateFormat
import java.util.*

class LoanAdapter(private val onLoanClick: (LoanWithMember) -> Unit) : 
    ListAdapter<LoanWithMember, LoanAdapter.LoanViewHolder>(LoanDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LoanViewHolder {
        val binding = ItemLoanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LoanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LoanViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class LoanViewHolder(private val binding: ItemLoanBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        fun bind(item: LoanWithMember) {
            val loan = item.loan
            val member = item.member
            
            binding.tvAmount.text = String.format(Locale.getDefault(), "₹ %.2f", loan.loanAmount)
            binding.tvStatus.text = loan.status
            binding.tvDueDate.text = String.format(Locale.getDefault(), "%s • Due: %s", member.name, sdf.format(Date(loan.dueDate)))
            
            binding.root.setOnClickListener { onLoanClick(item) }
        }
    }

    class LoanDiffCallback : DiffUtil.ItemCallback<LoanWithMember>() {
        override fun areItemsTheSame(oldItem: LoanWithMember, newItem: LoanWithMember) = 
            oldItem.loan.id == newItem.loan.id
        override fun areContentsTheSame(oldItem: LoanWithMember, newItem: LoanWithMember) = 
            oldItem == newItem
    }
}
