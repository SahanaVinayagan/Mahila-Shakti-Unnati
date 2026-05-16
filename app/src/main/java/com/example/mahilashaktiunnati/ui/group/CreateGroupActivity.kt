package com.example.mahilashaktiunnati.ui.group

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.mahilashaktiunnati.MahilaShaktiApplication
import com.example.mahilashaktiunnati.data.model.Group
import com.example.mahilashaktiunnati.databinding.ActivityAddGroupBinding
import com.example.mahilashaktiunnati.viewmodel.GroupViewModel
import com.example.mahilashaktiunnati.viewmodel.GroupViewModelFactory

class CreateGroupActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddGroupBinding
    private val viewModel: GroupViewModel by viewModels {
        val app = application as MahilaShaktiApplication
        GroupViewModelFactory(app.groupRepository, app.memberRepository, app.savingsRepository, app.loanRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddGroupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnCreateGroup.setOnClickListener {
            val name = binding.etGroupName.text.toString()
            val location = binding.etLocation.text.toString()

            if (name.isEmpty() || location.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val group = Group(
                name = name,
                location = location
            )
            viewModel.insert(group)
            Toast.makeText(this, "SHG Group Created", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
