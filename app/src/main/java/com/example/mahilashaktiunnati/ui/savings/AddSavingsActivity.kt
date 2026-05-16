package com.example.mahilashaktiunnati.ui.savings

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.mahilashaktiunnati.MahilaShaktiApplication
import com.example.mahilashaktiunnati.data.model.Savings
import com.example.mahilashaktiunnati.databinding.ActivityAddSavingsBinding
import com.example.mahilashaktiunnati.viewmodel.SavingsViewModel
import com.example.mahilashaktiunnati.viewmodel.SavingsViewModelFactory

class AddSavingsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddSavingsBinding
    private val viewModel: SavingsViewModel by viewModels {
        SavingsViewModelFactory((application as MahilaShaktiApplication).savingsRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddSavingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val memberId = intent.getIntExtra("MEMBER_ID", -1)
        if (memberId == -1) finish()

        binding.btnSaveSaving.setOnClickListener {
            val amountStr = binding.etAmount.text.toString()
            if (amountStr.isEmpty()) {
                Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountStr.toDoubleOrNull() ?: 0.0
            val saving = Savings(
                memberId = memberId,
                amount = amount,
                date = System.currentTimeMillis(),
                status = "Paid"
            )
            viewModel.insert(saving)
            Toast.makeText(this, "Savings Recorded", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
