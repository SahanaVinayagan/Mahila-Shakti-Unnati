package com.example.mahilashaktiunnati.ui.reports

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mahilashaktiunnati.MahilaShaktiApplication
import com.example.mahilashaktiunnati.databinding.ActivityTransactionHistoryBinding
import com.example.mahilashaktiunnati.ui.adapters.TransactionAdapter
import com.example.mahilashaktiunnati.viewmodel.TransactionViewModel
import com.example.mahilashaktiunnati.viewmodel.TransactionViewModelFactory

class TransactionHistoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTransactionHistoryBinding
    private val viewModel: TransactionViewModel by viewModels {
        val app = application as MahilaShaktiApplication
        TransactionViewModelFactory(
            app.memberRepository,
            app.savingsRepository,
            app.repaymentRepository,
            app.loanRepository
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTransactionHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        val memberId = intent.getIntExtra("MEMBER_ID", -1)
        val shgName = intent.getStringExtra("SHG_NAME")
        val isLoanOnly = intent.getBooleanExtra("IS_LOAN_ONLY", false)

        val adapter = TransactionAdapter { transaction ->
            val intent = Intent(this, TransactionDetailActivity::class.java)
            intent.putExtra("TRANSACTION_ID", transaction.id)
            intent.putExtra("TRANSACTION_TYPE", transaction.type)
            startActivity(intent)
        }
        binding.rvTransactions.layoutManager = LinearLayoutManager(this)
        binding.rvTransactions.adapter = adapter

        if (memberId != -1) {
            binding.toolbar.title = "Member Ledger"
            viewModel.getMemberTransactions(memberId).observe(this) { transactions ->
                adapter.submitList(transactions)
            }
        } else if (shgName != null) {
            binding.toolbar.title = "$shgName Ledger"
            viewModel.getGroupTransactions(shgName).observe(this) { transactions ->
                adapter.submitList(transactions)
            }
        } else if (isLoanOnly) {
            binding.toolbar.title = "Loan Summary History"
            viewModel.getLoanOnlyHistory().observe(this) { transactions ->
                adapter.submitList(transactions)
            }
        } else {
            // Renamed from Common Transaction Ledger
            binding.toolbar.title = "Transaction History"
            viewModel.getAllTransactions().observe(this) { transactions ->
                adapter.submitList(transactions)
            }
        }
    }
}
