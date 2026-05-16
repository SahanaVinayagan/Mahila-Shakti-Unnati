package com.example.mahilashaktiunnati.ui.dashboard

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.mahilashaktiunnati.MahilaShaktiApplication
import com.example.mahilashaktiunnati.databinding.ActivityDashboardBinding
import com.example.mahilashaktiunnati.ui.AboutActivity
import com.example.mahilashaktiunnati.ui.group.GroupListActivity
import com.example.mahilashaktiunnati.ui.member.MemberListActivity
import com.example.mahilashaktiunnati.ui.loan.LoanListActivity
import com.example.mahilashaktiunnati.ui.reports.ReportActivity
import com.example.mahilashaktiunnati.ui.reports.TransactionHistoryActivity
import com.example.mahilashaktiunnati.ui.savings.SavingsListActivity
import com.example.mahilashaktiunnati.viewmodel.DashboardViewModel
import com.example.mahilashaktiunnati.viewmodel.DashboardViewModelFactory
import java.util.Locale

class DashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardBinding
    private val viewModel: DashboardViewModel by viewModels {
        val app = application as MahilaShaktiApplication
        DashboardViewModelFactory(
            app.memberRepository,
            app.groupRepository,
            app.savingsRepository,
            app.loanRepository
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel.totalSavings.observe(this) { total ->
            binding.tvTotalSavings.text = String.format(Locale.getDefault(), "₹ %.2f", total ?: 0.0)
        }

        viewModel.totalActiveLoanAmount.observe(this) { total ->
            binding.tvTotalLoans.text = String.format(Locale.getDefault(), "₹ %.2f", total ?: 0.0)
        }

        viewModel.totalMembers.observe(this) { count ->
            binding.tvTotalMembers.text = String.format(Locale.getDefault(), "%d Active", count ?: 0)
        }

        binding.cardGroups.setOnClickListener {
            startActivity(Intent(this, GroupListActivity::class.java))
        }

        binding.cardMembers.setOnClickListener {
            startActivity(Intent(this, MemberListActivity::class.java))
        }

        binding.cardSavings.setOnClickListener {
            startActivity(Intent(this, SavingsListActivity::class.java))
        }

        binding.cardLoans.setOnClickListener {
            startActivity(Intent(this, LoanListActivity::class.java))
        }

        // New Horizontal Icon Logic
        binding.layoutTransactionHistory.setOnClickListener {
            // General history ledger for everything
            startActivity(Intent(this, TransactionHistoryActivity::class.java))
        }

        binding.layoutLoanHistory.setOnClickListener {
            // Filtered history for Loan Disbursements and Repayments
            val intent = Intent(this, TransactionHistoryActivity::class.java)
            intent.putExtra("IS_LOAN_ONLY", true)
            startActivity(intent)
        }

        binding.layoutGenerateReport.setOnClickListener {
            // Opens the Full Financial Report generation screen
            startActivity(Intent(this, ReportActivity::class.java))
        }

        binding.cardAbout.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
    }
}
