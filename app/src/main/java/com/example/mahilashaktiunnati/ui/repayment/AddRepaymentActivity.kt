package com.example.mahilashaktiunnati.ui.repayment

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mahilashaktiunnati.MahilaShaktiApplication
import com.example.mahilashaktiunnati.data.model.Repayment
import com.example.mahilashaktiunnati.databinding.ActivityAddRepaymentBinding
import com.example.mahilashaktiunnati.viewmodel.RepaymentViewModel
import com.example.mahilashaktiunnati.viewmodel.RepaymentViewModelFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale

class AddRepaymentActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddRepaymentBinding
    private val viewModel: RepaymentViewModel by viewModels {
        val app = application as MahilaShaktiApplication
        RepaymentViewModelFactory(app.repaymentRepository, app.loanRepository)
    }

    private var maxAllowed: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddRepaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val loanId = intent.getIntExtra("LOAN_ID", -1)
        if (loanId == -1) {
            finish()
            return
        }

        binding.toolbar.setNavigationOnClickListener { finish() }

        // Fetch loan details to show max allowed payment
        lifecycleScope.launch {
            val app = application as MahilaShaktiApplication
            val loan = app.loanRepository.allLoans.first().find { it.id == loanId }
            loan?.let { l ->
                val repayments = app.repaymentRepository.getRepaymentsForLoan(loanId).first()
                val totalRepaid = repayments.sumOf { it.amountPaid }
                val totalPayable = l.getTotalPayable()
                maxAllowed = totalPayable - totalRepaid
                
                binding.tvMaxPayable.text = String.format(Locale.getDefault(), "Outstanding Balance: ₹ %.2f", if (maxAllowed > 0) maxAllowed else 0.0)
            }
        }

        viewModel.repaymentStatus.observe(this) { status ->
            if (status != null) {
                Toast.makeText(this, status, Toast.LENGTH_SHORT).show()
                if (status.startsWith("Success")) {
                    finish()
                }
            }
        }

        binding.btnSaveRepayment.setOnClickListener {
            val amountStr = binding.etAmount.text.toString()
            if (amountStr.isEmpty()) {
                Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountStr.toDoubleOrNull() ?: 0.0
            if (amount <= 0) {
                Toast.makeText(this, "Amount must be greater than zero", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (amount > maxAllowed + 0.01) {
                Toast.makeText(this, String.format(Locale.getDefault(), "Amount exceeds balance (Max: ₹ %.2f)", maxAllowed), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val repayment = Repayment(
                loanId = loanId,
                amountPaid = amount,
                date = System.currentTimeMillis()
            )
            viewModel.addRepayment(repayment)
        }
    }
}
