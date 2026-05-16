package com.example.mahilashaktiunnati.ui.reports

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mahilashaktiunnati.MahilaShaktiApplication
import com.example.mahilashaktiunnati.data.model.TransactionType
import com.example.mahilashaktiunnati.databinding.ActivityTransactionDetailBinding
import com.example.mahilashaktiunnati.viewmodel.TransactionViewModel
import com.example.mahilashaktiunnati.viewmodel.TransactionViewModelFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class TransactionDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTransactionDetailBinding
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
        binding = ActivityTransactionDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        val transactionId = intent.getIntExtra("TRANSACTION_ID", -1)
        val transactionType = intent.getSerializableExtra("TRANSACTION_TYPE") as? TransactionType

        if (transactionId == -1 || transactionType == null) {
            finish()
            return
        }

        loadTransactionDetails(transactionId, transactionType)
    }

    private fun loadTransactionDetails(id: Int, type: TransactionType) {
        lifecycleScope.launch {
            val app = application as MahilaShaktiApplication
            val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

            when (type) {
                TransactionType.SAVING -> {
                    val savings = app.savingsRepository.getAllSavings().first()
                    val saving = savings.find { it.id == id }
                    saving?.let { s ->
                        val member = app.memberRepository.getMemberById(s.memberId)
                        binding.tvType.text = "SAVING"
                        binding.tvAmount.text = String.format(Locale.getDefault(), "₹ %.2f", s.amount)
                        binding.tvDate.text = sdf.format(Date(s.date))
                        binding.tvDescription.text = "Weekly Savings Contribution"
                        
                        member?.let { m ->
                            binding.tvMemberName.text = String.format(Locale.getDefault(), "Member: %s", m.name)
                            binding.tvVillage.text = String.format(Locale.getDefault(), "Village: %s", m.village)
                            binding.tvShgName.text = String.format(Locale.getDefault(), "SHG: %s", m.shgName)
                        }
                        binding.layoutLoanInfo.visibility = View.GONE
                    }
                }
                TransactionType.REPAYMENT -> {
                    val repayments = app.repaymentRepository.getAllRepayments().first()
                    val repayment = repayments.find { it.id == id }
                    repayment?.let { r ->
                        val loan = app.loanRepository.allLoans.first().find { it.id == r.loanId }
                        loan?.let { l ->
                            val member = app.memberRepository.getMemberById(l.memberId)
                            binding.tvType.text = "LOAN REPAYMENT"
                            binding.tvAmount.text = String.format(Locale.getDefault(), "₹ %.2f", r.amountPaid)
                            binding.tvDate.text = sdf.format(Date(r.date))
                            binding.tvDescription.text = "Loan Installment Payment"

                            member?.let { m ->
                                binding.tvMemberName.text = String.format(Locale.getDefault(), "Member: %s", m.name)
                                binding.tvVillage.text = String.format(Locale.getDefault(), "Village: %s", m.village)
                                binding.tvShgName.text = String.format(Locale.getDefault(), "SHG: %s", m.shgName)
                            }

                            val repaymentsForLoan = app.repaymentRepository.getRepaymentsForLoan(l.id).first()
                            val totalPaid = repaymentsForLoan.sumOf { it.amountPaid }
                            val totalPayable = l.getTotalPayable()
                            val pending = totalPayable - totalPaid

                            binding.tvLoanTotal.text = String.format(Locale.getDefault(), "Loan Total (with Int.): ₹ %.2f", totalPayable)
                            binding.tvPaidSoFar.text = String.format(Locale.getDefault(), "Total Paid to Date: ₹ %.2f", totalPaid)
                            binding.tvPendingAmount.text = String.format(Locale.getDefault(), "Outstanding Balance: ₹ %.2f", if (pending > 0) pending else 0.0)
                            binding.layoutLoanInfo.visibility = View.VISIBLE
                        }
                    }
                }
                TransactionType.LOAN_TAKEN -> {
                    val loans = app.loanRepository.allLoans.first()
                    val loan = loans.find { it.id == id }
                    loan?.let { l ->
                        val member = app.memberRepository.getMemberById(l.memberId)
                        binding.tvType.text = "LOAN ISSUED"
                        binding.tvAmount.text = String.format(Locale.getDefault(), "₹ %.2f", l.loanAmount)
                        binding.tvDate.text = sdf.format(Date(l.startDate))
                        binding.tvDescription.text = "New Loan Disbursed"

                        member?.let { m ->
                            binding.tvMemberName.text = String.format(Locale.getDefault(), "Member: %s", m.name)
                            binding.tvVillage.text = String.format(Locale.getDefault(), "Village: %s", m.village)
                            binding.tvShgName.text = String.format(Locale.getDefault(), "SHG: %s", m.shgName)
                        }
                        
                        val totalPayable = l.getTotalPayable()
                        binding.tvLoanTotal.text = String.format(Locale.getDefault(), "Principal Amount: ₹ %.2f", l.loanAmount)
                        binding.tvPaidSoFar.text = String.format(Locale.getDefault(), "Interest Rate: %.1f%%", l.interestRate)
                        binding.tvPendingAmount.text = String.format(Locale.getDefault(), "Total Payable: ₹ %.2f", totalPayable)
                        binding.layoutLoanInfo.visibility = View.VISIBLE
                    }
                }
            }
        }
    }
}
