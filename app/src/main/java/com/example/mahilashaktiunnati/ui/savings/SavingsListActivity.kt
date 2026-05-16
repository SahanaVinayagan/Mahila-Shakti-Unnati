package com.example.mahilashaktiunnati.ui.savings

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mahilashaktiunnati.MahilaShaktiApplication
import com.example.mahilashaktiunnati.databinding.ActivitySavingsListBinding
import com.example.mahilashaktiunnati.ui.adapters.SavingsAdapter
import com.example.mahilashaktiunnati.viewmodel.SavingsViewModel
import com.example.mahilashaktiunnati.viewmodel.SavingsViewModelFactory

class SavingsListActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySavingsListBinding
    private val viewModel: SavingsViewModel by viewModels {
        val app = application as MahilaShaktiApplication
        SavingsViewModelFactory(app.savingsRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySavingsListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val memberId = intent.getIntExtra("MEMBER_ID", -1)

        val adapter = SavingsAdapter()
        binding.rvSavings.adapter = adapter
        binding.rvSavings.layoutManager = LinearLayoutManager(this)

        if (memberId != -1) {
            binding.toolbar.title = "Member Savings"
            // For a specific member, we can still use the adapter but we might want a different logic 
            // if we didn't update the repository for member-specific 'with member' flow.
            // Actually, I'll update the viewModel to provide withMember for specific ID if needed.
            viewModel.allSavingsWithMember.observe(this) { list ->
                adapter.submitList(list.filter { it.savings.memberId == memberId })
            }
        } else {
            binding.toolbar.title = "All Savings Records"
            viewModel.allSavingsWithMember.observe(this) { savings ->
                adapter.submitList(savings)
            }
        }
        
        binding.toolbar.setNavigationOnClickListener { finish() }
    }
}
