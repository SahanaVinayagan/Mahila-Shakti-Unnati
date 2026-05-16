package com.example.mahilashaktiunnati.ui.loan

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mahilashaktiunnati.MahilaShaktiApplication
import com.example.mahilashaktiunnati.databinding.ActivityLoanListBinding
import com.example.mahilashaktiunnati.ui.adapters.LoanAdapter
import com.example.mahilashaktiunnati.viewmodel.LoanViewModel
import com.example.mahilashaktiunnati.viewmodel.LoanViewModelFactory

class LoanListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoanListBinding
    private val viewModel: LoanViewModel by viewModels {
        LoanViewModelFactory((application as MahilaShaktiApplication).loanRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoanListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = LoanAdapter { item ->
            val intent = Intent(this, LoanDetailActivity::class.java)
            intent.putExtra("LOAN_ID", item.loan.id)
            startActivity(intent)
        }
        binding.rvLoans.adapter = adapter
        binding.rvLoans.layoutManager = LinearLayoutManager(this)

        viewModel.activeLoansWithMember.observe(this) { loans ->
            adapter.submitList(loans)
        }
        
        binding.toolbar.setNavigationOnClickListener { finish() }
    }
}
