package com.example.mahilashaktiunnati.viewmodel

import androidx.lifecycle.*
import com.example.mahilashaktiunnati.data.model.Loan
import com.example.mahilashaktiunnati.data.model.Member
import com.example.mahilashaktiunnati.data.model.Savings
import com.example.mahilashaktiunnati.data.repository.LoanRepository
import com.example.mahilashaktiunnati.data.repository.MemberRepository
import com.example.mahilashaktiunnati.data.repository.SavingsRepository
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MemberDetailViewModel(
    private val memberRepo: MemberRepository,
    private val savingsRepo: SavingsRepository,
    private val loanRepo: LoanRepository
) : ViewModel() {

    fun getMember(id: Int): LiveData<Member?> {
        val memberLiveData = MutableLiveData<Member?>()
        viewModelScope.launch {
            memberLiveData.value = memberRepo.getMemberById(id)
        }
        return memberLiveData
    }

    fun getSavingsForMember(id: Int): LiveData<List<Savings>> = 
        savingsRepo.getSavingsForMember(id).asLiveData()

    fun getLoansForMember(id: Int): LiveData<List<Loan>> = 
        loanRepo.getLoansForMember(id).asLiveData()

    fun deleteMember(member: Member) = viewModelScope.launch {
        memberRepo.delete(member)
    }
}

class MemberDetailViewModelFactory(
    private val memberRepo: MemberRepository,
    private val savingsRepo: SavingsRepository,
    private val loanRepo: LoanRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MemberDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MemberDetailViewModel(memberRepo, savingsRepo, loanRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
