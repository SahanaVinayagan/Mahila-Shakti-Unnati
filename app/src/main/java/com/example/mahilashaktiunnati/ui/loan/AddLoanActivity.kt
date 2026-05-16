package com.example.mahilashaktiunnati.ui.loan

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.mahilashaktiunnati.MahilaShaktiApplication
import com.example.mahilashaktiunnati.data.model.Loan
import com.example.mahilashaktiunnati.databinding.ActivityAddLoanBinding
import com.example.mahilashaktiunnati.viewmodel.LoanViewModel
import com.example.mahilashaktiunnati.viewmodel.LoanViewModelFactory
import java.util.Calendar

class AddLoanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddLoanBinding
    private val viewModel: LoanViewModel by viewModels {
        LoanViewModelFactory((application as MahilaShaktiApplication).loanRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddLoanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val memberId = intent.getIntExtra("MEMBER_ID", -1)
        if (memberId == -1) finish()

        viewModel.loanStatus.observe(this) { status ->
            if (status.isNotBlank()) {
                Toast.makeText(this, status, Toast.LENGTH_SHORT).show()
                if (status.contains("SUCCESS", ignoreCase = true)) finish()
            }
        }

        binding.btnConfirmLoan.setOnClickListener {
            val amountStr = binding.etAmount.text.toString()
            val interestStr = binding.etInterestRate.text.toString()
            val durationStr = binding.etDuration.text.toString()

            if (amountStr.isEmpty() || interestStr.isEmpty() || durationStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountStr.toDoubleOrNull() ?: 0.0
            val interest = interestStr.toDoubleOrNull() ?: 2.0
            val duration = durationStr.toIntOrNull() ?: 12

            val calendar = Calendar.getInstance()
            val startDate = calendar.timeInMillis
            calendar.add(Calendar.MONTH, duration)
            val dueDate = calendar.timeInMillis

            val loan = Loan(
                memberId = memberId,
                loanAmount = amount,
                interestRate = interest,
                durationMonths = duration,
                startDate = startDate,
                dueDate = dueDate,
                status = "Active"
            )
            viewModel.requestNewLoan(loan)
        }
    }
}
