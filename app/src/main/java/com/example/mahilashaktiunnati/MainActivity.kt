package com.example.mahilashaktiunnati

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.mahilashaktiunnati.databinding.ActivityMainBinding
import com.example.mahilashaktiunnati.ui.dashboard.DashboardActivity
import com.example.mahilashaktiunnati.ui.member.MemberListActivity
import com.example.mahilashaktiunnati.ui.group.GroupListActivity
import com.example.mahilashaktiunnati.ui.reports.ReportActivity
import com.example.mahilashaktiunnati.ui.loan.LoanListActivity

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnDashboard.setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
        }

        binding.btnMembers.setOnClickListener {
            startActivity(Intent(this, MemberListActivity::class.java))
        }

        binding.btnLoans.setOnClickListener {
            startActivity(Intent(this, LoanListActivity::class.java))
        }

        binding.btnGroups.setOnClickListener {
            startActivity(Intent(this, GroupListActivity::class.java))
        }

        binding.btnReports.setOnClickListener {
            startActivity(Intent(this, ReportActivity::class.java))
        }
    }
}
