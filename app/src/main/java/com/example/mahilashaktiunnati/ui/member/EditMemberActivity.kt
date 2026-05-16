package com.example.mahilashaktiunnati.ui.member

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mahilashaktiunnati.MahilaShaktiApplication
import com.example.mahilashaktiunnati.data.model.Member
import com.example.mahilashaktiunnati.data.model.Group
import com.example.mahilashaktiunnati.databinding.ActivityAddMemberBinding
import com.example.mahilashaktiunnati.utils.ImageConverter
import com.example.mahilashaktiunnati.viewmodel.MemberViewModel
import com.example.mahilashaktiunnati.viewmodel.MemberViewModelFactory
import kotlinx.coroutines.launch

import android.widget.ArrayAdapter
import com.example.mahilashaktiunnati.viewmodel.GroupViewModel
import com.example.mahilashaktiunnati.viewmodel.GroupViewModelFactory

class EditMemberActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddMemberBinding
    private var currentMember: Member? = null
    private val viewModel: MemberViewModel by viewModels {
        MemberViewModelFactory((application as MahilaShaktiApplication).memberRepository)
    }
    private val groupViewModel: GroupViewModel by viewModels {
        val app = (application as MahilaShaktiApplication)
        GroupViewModelFactory(app.groupRepository, app.memberRepository, app.savingsRepository, app.loanRepository)
    }

    private var selectedGroupName: String? = null
    private var allGroupsList: List<Group> = emptyList()

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            binding.ivMemberPhoto.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddMemberBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val memberId = intent.getIntExtra("MEMBER_ID", -1)
        if (memberId == -1) finish()

        loadMember(memberId)

        // Setup Group Spinner
        groupViewModel.allGroups.observe(this) { groups ->
            allGroupsList = groups
            val groupNames = groups.map { it.name }
            val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, groupNames)
            binding.actvGroup.setAdapter(adapter)
            
            // Set initial value if current member is loaded
            currentMember?.let {
                binding.actvGroup.setText(it.shgName, false)
                selectedGroupName = it.shgName
            }
        }

        binding.actvGroup.setOnItemClickListener { parent, _, position, _ ->
            selectedGroupName = parent.getItemAtPosition(position) as String
        }

        binding.cardPhoto.setOnClickListener {
            pickImage.launch("image/*")
        }

        viewModel.operationStatus.observe(this) { status ->
            when (status) {
                "SUCCESS_UPDATE" -> {
                    Toast.makeText(this, "Member updated successfully", Toast.LENGTH_SHORT).show()
                    finish()
                }
                "EXISTS" -> {
                    Toast.makeText(this, "Another member already exists with this phone number", Toast.LENGTH_LONG).show()
                }
            }
        }

        binding.btnSave.text = "Update Member Information"
        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val village = binding.etVillage.text.toString().trim()
            val occupation = binding.etOccupation.text.toString().trim()
            val ageStr = binding.etAge.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty() || village.isEmpty() || ageStr.isEmpty() || selectedGroupName == null) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (phone.length != 10) {
                Toast.makeText(this, "Phone number must be exactly 10 digits", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedGroup = allGroupsList.find { it.name == selectedGroupName }
            if (selectedGroup == null) {
                Toast.makeText(this, "Invalid group selected", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val photoByteArray = try {
                val bitmap = (binding.ivMemberPhoto.drawable as BitmapDrawable).bitmap
                ImageConverter.bitmapToByteArray(bitmap)
            } catch (e: Exception) {
                currentMember?.photo
            }

            currentMember?.let { oldMember ->
                val updatedMember = oldMember.copy(
                    name = name,
                    phone = phone,
                    village = village,
                    occupation = occupation,
                    age = ageStr.toInt(),
                    photo = photoByteArray,
                    shgName = selectedGroupName!!,
                    groupId = selectedGroup.id
                )
                viewModel.update(updatedMember)
            }
        }
    }

    private fun loadMember(id: Int) {
        lifecycleScope.launch {
            val member = (application as MahilaShaktiApplication).memberRepository.getMemberById(id)
            member?.let {
                currentMember = it
                binding.etName.setText(it.name)
                binding.etPhone.setText(it.phone)
                binding.etVillage.setText(it.village)
                binding.etOccupation.setText(it.occupation)
                binding.etAge.setText(it.age.toString())
                binding.actvGroup.setText(it.shgName, false)
                selectedGroupName = it.shgName
                it.photo?.let { p ->
                    binding.ivMemberPhoto.setImageBitmap(ImageConverter.byteArrayToBitmap(p))
                }
            }
        }
    }
}
