package com.example.mahilashaktiunnati.ui.loan

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mahilashaktiunnati.MahilaShaktiApplication
import com.example.mahilashaktiunnati.data.model.Loan
import com.example.mahilashaktiunnati.databinding.ActivityLoanDetailBinding
import com.example.mahilashaktiunnati.ui.adapters.RepaymentAdapter
import com.example.mahilashaktiunnati.ui.repayment.AddRepaymentActivity
import com.example.mahilashaktiunnati.viewmodel.LoanViewModel
import com.example.mahilashaktiunnati.viewmodel.LoanViewModelFactory
import com.example.mahilashaktiunnati.viewmodel.RepaymentViewModel
import com.example.mahilashaktiunnati.viewmodel.RepaymentViewModelFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class LoanDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoanDetailBinding
    private val loanViewModel: LoanViewModel by viewModels {
        LoanViewModelFactory((application as MahilaShaktiApplication).loanRepository)
    }
    private val repaymentViewModel: RepaymentViewModel by viewModels {
        val app = application as MahilaShaktiApplication
        RepaymentViewModelFactory(app.repaymentRepository, app.loanRepository)
    }

    private val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoanDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val loanId = intent.getIntExtra("LOAN_ID", -1)
        if (loanId == -1) {
            finish()
            return
        }

        binding.toolbar.setNavigationOnClickListener { finish() }

        val adapter = RepaymentAdapter()
        binding.rvRepayments.layoutManager = LinearLayoutManager(this)
        binding.rvRepayments.adapter = adapter

        // Observe loan details reactively
        loanViewModel.getLoanById(loanId).observe(this) { loan ->
            loan?.let { 
                updateLoanUI(it)
                // Trigger repayment check whenever loan status changes
                checkRepaymentsAndBalance(it)
            }
        }

        // Observe repayments list
        repaymentViewModel.getRepaymentsForLoan(loanId).observe(this) { repayments ->
            adapter.submitList(repayments)
            val loan = loanViewModel.getLoanById(loanId).value
            loan?.let { checkRepaymentsAndBalance(it, repayments.sumOf { r -> r.amountPaid }) }
        }

        binding.btnAddRepayment.setOnClickListener {
            val intent = Intent(this, AddRepaymentActivity::class.java)
            intent.putExtra("LOAN_ID", loanId)
            startActivity(intent)
        }
    }

    private fun updateLoanUI(loan: Loan) {
        lifecycleScope.launch {
            val app = application as MahilaShaktiApplication
            val member = app.memberRepository.getMemberById(loan.memberId)
            
            val totalPayable = loan.getTotalPayable()
            val interestAmount = totalPayable - loan.loanAmount
            
            binding.tvLoanAmount.text = String.format(Locale.getDefault(), "₹ %.2f", loan.loanAmount)
            binding.tvInterestAmount.text = String.format(Locale.getDefault(), "Total Int: ₹ %.2f", interestAmount)
            binding.tvTotalPayable.text = String.format(Locale.getDefault(), "Total P+I: ₹ %.2f", totalPayable)
            
            binding.tvLoanDate.text = String.format(Locale.getDefault(), "Issued: %s", sdf.format(Date(loan.startDate)))
            binding.tvLoanDueDate.text = String.format(Locale.getDefault(), "Due: %s", sdf.format(Date(loan.dueDate)))
            binding.tvInterestRate.text = String.format(Locale.getDefault(), "Interest: %.1f%% / Month", loan.interestRate)
            binding.tvLoanStatus.text = loan.status.uppercase()
            
            member?.let { m ->
                binding.toolbar.subtitle = "${m.name} (${m.shgName})"
            }
        }
    }

    private fun checkRepaymentsAndBalance(loan: Loan, totalRepaidOverride: Double? = null) {
        lifecycleScope.launch {
            val app = application as MahilaShaktiApplication
            val totalRepaid = totalRepaidOverride ?: app.repaymentRepository.getRepaymentsForLoan(loan.id).first().sumOf { it.amountPaid }
            val totalPayable = loan.getTotalPayable()
            val balance = totalPayable - totalRepaid
            
            binding.tvTotalRepaid.text = String.format(Locale.getDefault(), "Paid: ₹ %.2f", totalRepaid)
            binding.tvRemainingBalance.text = String.format(Locale.getDefault(), "Remaining Balance: ₹ %.2f", if (balance > 0) balance else 0.0)
            
            // Hide repayment button if fully paid
            if (loan.status == "Paid" || balance <= 0.01) {
                binding.btnAddRepayment.visibility = View.GONE
            } else {
                binding.btnAddRepayment.visibility = View.VISIBLE
            }
        }
    }
}
