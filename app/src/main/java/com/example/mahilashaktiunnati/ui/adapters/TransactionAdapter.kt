package com.example.mahilashaktiunnati.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mahilashaktiunnati.R
import com.example.mahilashaktiunnati.data.model.Transaction
import com.example.mahilashaktiunnati.data.model.TransactionType
import com.example.mahilashaktiunnati.databinding.ItemTransactionBinding
import java.text.SimpleDateFormat
import java.util.*

class TransactionAdapter(private val onTransactionClick: (Transaction) -> Unit) : 
    ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder>(TransactionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TransactionViewHolder(private val binding: ItemTransactionBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

        fun bind(transaction: Transaction) {
            binding.tvTransactionDate.text = sdf.format(Date(transaction.date))
            binding.tvTransactionDescription.text = transaction.description
            binding.tvMemberName.text = transaction.memberName
            binding.tvShgName.text = transaction.shgName
            binding.tvAmount.text = String.format(Locale.getDefault(), "₹ %.2f", transaction.amount)
            
            val context = binding.root.context
            when (transaction.type) {
                TransactionType.SAVING -> {
                    binding.tvTypeLabel.text = "SAVING"
                    binding.tvTypeLabel.setTextColor(ContextCompat.getColor(context, R.color.success))
                    binding.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.success))
                }
                TransactionType.REPAYMENT -> {
                    binding.tvTypeLabel.text = "REPAYMENT"
                    binding.tvTypeLabel.setTextColor(ContextCompat.getColor(context, R.color.accent_gold_dark))
                    binding.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.accent_gold_dark))
                }
                TransactionType.LOAN_TAKEN -> {
                    binding.tvTypeLabel.text = "LOAN ISSUED"
                    binding.tvTypeLabel.setTextColor(ContextCompat.getColor(context, R.color.error))
                    binding.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.error))
                }
            }
            
            binding.root.setOnClickListener { onTransactionClick(transaction) }
        }
    }

    class TransactionDiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction) = 
            oldItem.id == newItem.id && oldItem.type == newItem.type
        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction) = oldItem == newItem
    }
}
