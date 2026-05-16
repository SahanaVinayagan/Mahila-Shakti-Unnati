package com.example.mahilashaktiunnati.ui.member

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mahilashaktiunnati.MahilaShaktiApplication
import com.example.mahilashaktiunnati.data.model.Loan
import com.example.mahilashaktiunnati.data.model.Member
import com.example.mahilashaktiunnati.databinding.ActivityMemberDetailBinding
import com.example.mahilashaktiunnati.ui.reports.TransactionHistoryActivity
import com.example.mahilashaktiunnati.utils.ImageConverter
import com.example.mahilashaktiunnati.utils.WhatsAppShareUtil
import com.example.mahilashaktiunnati.viewmodel.MemberDetailViewModel
import com.example.mahilashaktiunnati.viewmodel.MemberDetailViewModelFactory
import kotlinx.coroutines.launch
import java.util.Locale

class MemberDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMemberDetailBinding
    private val viewModel: MemberDetailViewModel by viewModels {
        val app = application as MahilaShaktiApplication
        MemberDetailViewModelFactory(app.memberRepository, app.savingsRepository, app.loanRepository)
    }
    private var currentMember: Member? = null
    private var totalSavings: Double = 0.0
    private var activeLoan: Loan? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMemberDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val memberId = intent.getIntExtra("MEMBER_ID", -1)
        if (memberId != -1) {
            setupObservers(memberId)
        }

        binding.btnBack.setOnClickListener { finish() }

        binding.btnShareWhatsApp.setOnClickListener {
            currentMember?.let { member ->
                val report = WhatsAppShareUtil.generateMemberReport(member, totalSavings, activeLoan)
                WhatsAppShareUtil.shareToNumber(this, member.phone, report)
            }
        }

        binding.btnViewHistory.setOnClickListener {
            val intent = Intent(this, TransactionHistoryActivity::class.java)
            intent.putExtra("MEMBER_ID", memberId)
            startActivity(intent)
        }

        binding.btnEditMember.setOnClickListener {
            val intent = Intent(this, EditMemberActivity::class.java)
            intent.putExtra("MEMBER_ID", memberId)
            startActivity(intent)
        }

        binding.btnDeleteMember.setOnClickListener {
            currentMember?.let { member ->
                androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Delete Member")
                    .setMessage("Are you sure you want to delete ${member.name}? This will remove all their records.")
                    .setPositiveButton("Delete") { _, _ ->
                        lifecycleScope.launch {
                            (application as MahilaShaktiApplication).memberRepository.delete(member)
                            Toast.makeText(this@MemberDetailActivity, "Member deleted", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }

        // Consolidated: Clicking Savings Card opens Transaction History for this member
        binding.cardSavings.setOnClickListener {
            val intent = Intent(this, TransactionHistoryActivity::class.java)
            intent.putExtra("MEMBER_ID", memberId)
            startActivity(intent)
        }

        // Consolidated: Clicking Loans Card opens Transaction History for this member
        binding.cardLoans.setOnClickListener {
            val intent = Intent(this, TransactionHistoryActivity::class.java)
            intent.putExtra("MEMBER_ID", memberId)
            startActivity(intent)
        }

        binding.btnAddSavings.setOnClickListener {
            val intent = Intent(this, com.example.mahilashaktiunnati.ui.savings.AddSavingsActivity::class.java)
            intent.putExtra("MEMBER_ID", memberId)
            startActivity(intent)
        }

        binding.btnAddLoan.setOnClickListener {
            val intent = Intent(this, com.example.mahilashaktiunnati.ui.loan.AddLoanActivity::class.java)
            intent.putExtra("MEMBER_ID", memberId)
            startActivity(intent)
        }
    }

    private fun setupObservers(id: Int) {
        viewModel.getMember(id).observe(this) { member ->
            member?.let {
                currentMember = it
                binding.tvMemberName.text = it.name
                binding.tvMemberPhone.text = String.format(Locale.getDefault(), "📞 %s", it.phone)
                it.photo?.let { p ->
                    binding.ivMemberPhoto.setImageBitmap(ImageConverter.byteArrayToBitmap(p))
                }
            }
        }

        viewModel.getSavingsForMember(id).observe(this) { savings ->
            totalSavings = savings.filter { it.status == "Paid" }.sumOf { it.amount }
            binding.tvTotalSavings.text = String.format(Locale.getDefault(), "₹ %.2f", totalSavings)
        }

        viewModel.getLoansForMember(id).observe(this) { loans ->
            activeLoan = loans.find { it.status == "Active" }
            binding.tvLoanStatus.text = activeLoan?.let { String.format(Locale.getDefault(), "₹ %.2f", it.loanAmount) } ?: "No Active Loan"
        }
    }
}
