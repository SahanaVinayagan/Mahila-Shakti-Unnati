package com.example.mahilashaktiunnati.ui.repayment

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mahilashaktiunnati.MahilaShaktiApplication
import com.example.mahilashaktiunnati.databinding.ActivityRepaymentListBinding
import com.example.mahilashaktiunnati.ui.adapters.RepaymentAdapter
import com.example.mahilashaktiunnati.viewmodel.RepaymentViewModel
import com.example.mahilashaktiunnati.viewmodel.RepaymentViewModelFactory

class RepaymentListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRepaymentListBinding
    private val viewModel: RepaymentViewModel by viewModels {
        val app = application as MahilaShaktiApplication
        RepaymentViewModelFactory(app.repaymentRepository, app.loanRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRepaymentListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val loanId = intent.getIntExtra("LOAN_ID", -1)
        if (loanId == -1) finish()

        val adapter = RepaymentAdapter()
        binding.rvRepayments.adapter = adapter
        binding.rvRepayments.layoutManager = LinearLayoutManager(this)

        viewModel.getRepaymentsForLoan(loanId).observe(this) { repayments ->
            adapter.submitList(repayments)
        }
        
        binding.toolbar.setNavigationOnClickListener { finish() }
    }
}
