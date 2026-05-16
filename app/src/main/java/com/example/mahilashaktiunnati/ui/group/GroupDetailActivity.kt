package com.example.mahilashaktiunnati.ui.group

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mahilashaktiunnati.MahilaShaktiApplication
import com.example.mahilashaktiunnati.data.model.Group
import com.example.mahilashaktiunnati.databinding.ActivityGroupDetailBinding
import com.example.mahilashaktiunnati.ui.adapters.MemberAdapter
import com.example.mahilashaktiunnati.ui.member.MemberDetailActivity
import com.example.mahilashaktiunnati.ui.reports.TransactionHistoryActivity
import com.example.mahilashaktiunnati.utils.WhatsAppShareUtil
import com.example.mahilashaktiunnati.viewmodel.GroupViewModel
import com.example.mahilashaktiunnati.viewmodel.GroupViewModelFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale

class GroupDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGroupDetailBinding
    private val viewModel: GroupViewModel by viewModels {
        val app = application as MahilaShaktiApplication
        GroupViewModelFactory(
            app.groupRepository,
            app.memberRepository,
            app.savingsRepository,
            app.loanRepository
        )
    }
    private var currentGroup: Group? = null
    private var memberCount: Int = 0
    private var groupSavings: Double = 0.0
    private var groupLoansAmount: Double = 0.0
    private var activeLoansCount: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGroupDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val groupName = intent.getStringExtra("groupName") ?: "SHG Group"
        binding.tvGroupName.text = groupName

        binding.toolbar.setNavigationOnClickListener { finish() }

        val adapter = MemberAdapter { member ->
            val intent = Intent(this, MemberDetailActivity::class.java)
            intent.putExtra("MEMBER_ID", member.id)
            startActivity(intent)
        }
        binding.rvMembers.layoutManager = LinearLayoutManager(this)
        binding.rvMembers.adapter = adapter

        viewModel.getMembersByGroup(groupName).observe(this) { members ->
            memberCount = members.size
            adapter.submitList(members)
        }

        viewModel.getSavingsByGroup(groupName).observe(this) { total ->
            groupSavings = total ?: 0.0
            binding.tvGroupSavings.text = String.format(Locale.getDefault(), "₹ %.2f", groupSavings)
        }

        viewModel.getActiveLoanAmountByGroup(groupName).observe(this) { total ->
            groupLoansAmount = total ?: 0.0
            binding.tvGroupLoans.text = if (groupLoansAmount == 0.0) "No Active Loans" else String.format(Locale.getDefault(), "₹ %.2f", groupLoansAmount)
        }

        viewModel.getActiveLoansByGroup(groupName).observe(this) { loans ->
            activeLoansCount = loans.size
        }

        loadGroup(groupName)

        binding.btnShareGroupStatus.setOnClickListener {
            val report = WhatsAppShareUtil.generateGroupReport(
                groupName = groupName,
                groupCapital = groupSavings,
                memberCount = memberCount,
                activeLoansCount = activeLoansCount,
                totalOutstanding = groupLoansAmount
            )
            WhatsAppShareUtil.shareText(this, report)
        }

        binding.btnViewGroupHistory.setOnClickListener {
            val intent = Intent(this, TransactionHistoryActivity::class.java)
            intent.putExtra("SHG_NAME", groupName)
            startActivity(intent)
        }

        binding.btnDeleteGroup.setOnClickListener {
            currentGroup?.let { group ->
                androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Delete Group")
                    .setMessage("Are you sure you want to delete ${group.name}? ALL members in this group will be deleted as well.")
                    .setPositiveButton("Delete Everything") { _, _ ->
                        viewModel.delete(group)
                        Toast.makeText(this, "Group and all members deleted", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
    }

    private fun loadGroup(name: String) {
        lifecycleScope.launch {
            val groups = (application as MahilaShaktiApplication).groupRepository.allGroups.first()
            currentGroup = groups.find { it.name == name }
            currentGroup?.let {
                binding.tvGroupLocation.text = it.location
            }
        }
    }
}
