package com.example.mahilashaktiunnati.viewmodel

import androidx.lifecycle.*
import com.example.mahilashaktiunnati.data.model.Group
import com.example.mahilashaktiunnati.data.model.Member
import com.example.mahilashaktiunnati.data.model.Loan
import com.example.mahilashaktiunnati.data.repository.GroupRepository
import com.example.mahilashaktiunnati.data.repository.MemberRepository
import com.example.mahilashaktiunnati.data.repository.SavingsRepository
import com.example.mahilashaktiunnati.data.repository.LoanRepository
import kotlinx.coroutines.launch

class GroupViewModel(
    private val groupRepo: GroupRepository,
    private val memberRepo: MemberRepository,
    private val savingsRepo: SavingsRepository,
    private val loanRepo: LoanRepository
) : ViewModel() {

    val allGroups: LiveData<List<Group>> = groupRepo.allGroups.asLiveData()

    fun getMembersByGroup(shgName: String): LiveData<List<Member>> = 
        memberRepo.getMembersByGroup(shgName).asLiveData()

    fun getSavingsByGroup(shgName: String): LiveData<Double?> = 
        savingsRepo.getSavingsByGroup(shgName).asLiveData()

    fun getActiveLoanAmountByGroup(shgName: String): LiveData<Double?> = 
        loanRepo.getActiveLoanAmountByGroup(shgName).asLiveData()

    fun getActiveLoansByGroup(shgName: String): LiveData<List<Loan>> =
        loanRepo.getActiveLoansByGroup(shgName).asLiveData()

    fun insert(group: Group) = viewModelScope.launch {
        groupRepo.insert(group)
    }

    fun delete(group: Group) = viewModelScope.launch {
        groupRepo.delete(group)
    }
}

class GroupViewModelFactory(
    private val groupRepo: GroupRepository,
    private val memberRepo: MemberRepository,
    private val savingsRepo: SavingsRepository,
    private val loanRepo: LoanRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GroupViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GroupViewModel(groupRepo, memberRepo, savingsRepo, loanRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
