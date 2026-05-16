package com.example.mahilashaktiunnati.ui.member

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mahilashaktiunnati.MahilaShaktiApplication
import com.example.mahilashaktiunnati.databinding.ActivityMemberListBinding
import com.example.mahilashaktiunnati.ui.adapters.MemberAdapter
import com.example.mahilashaktiunnati.viewmodel.MemberViewModel
import com.example.mahilashaktiunnati.viewmodel.MemberViewModelFactory

class MemberListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMemberListBinding
    private val viewModel: MemberViewModel by viewModels {
        MemberViewModelFactory((application as MahilaShaktiApplication).memberRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMemberListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = MemberAdapter { member ->
            val intent = Intent(this, MemberDetailActivity::class.java)
            intent.putExtra("MEMBER_ID", member.id)
            startActivity(intent)
        }

        binding.rvMembers.layoutManager = LinearLayoutManager(this)
        binding.rvMembers.adapter = adapter

        viewModel.allMembers.observe(this) { members ->
            adapter.submitList(members)
        }

        binding.fabAddMember.setOnClickListener {
            startActivity(Intent(this, AddMemberActivity::class.java))
        }
    }
}
