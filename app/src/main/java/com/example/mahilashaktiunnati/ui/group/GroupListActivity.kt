package com.example.mahilashaktiunnati.ui.group

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mahilashaktiunnati.MahilaShaktiApplication
import com.example.mahilashaktiunnati.databinding.ActivityGroupListBinding
import com.example.mahilashaktiunnati.ui.adapters.ShgGroupAdapter
import com.example.mahilashaktiunnati.viewmodel.GroupViewModel
import com.example.mahilashaktiunnati.viewmodel.GroupViewModelFactory

class GroupListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGroupListBinding
    private val viewModel: GroupViewModel by viewModels {
        val app = application as MahilaShaktiApplication
        GroupViewModelFactory(
            app.groupRepository,
            app.memberRepository,
            app.savingsRepository,
            app.loanRepository
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGroupListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = ShgGroupAdapter { group ->
            val intent = Intent(this, GroupDetailActivity::class.java)
            intent.putExtra("groupName", group.name)
            startActivity(intent)
        }

        binding.rvGroups.layoutManager = LinearLayoutManager(this)
        binding.rvGroups.adapter = adapter

        viewModel.allGroups.observe(this) { groups ->
            adapter.submitList(groups)
        }

        binding.fabAddGroup.setOnClickListener {
            startActivity(Intent(this, CreateGroupActivity::class.java))
        }
    }
}
