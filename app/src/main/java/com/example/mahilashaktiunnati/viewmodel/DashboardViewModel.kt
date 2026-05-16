package com.example.mahilashaktiunnati.viewmodel

import androidx.lifecycle.*
import com.example.mahilashaktiunnati.data.repository.*
import kotlinx.coroutines.flow.map

class DashboardViewModel(
    private val memberRepo: MemberRepository,
    private val groupRepo: GroupRepository,
    private val savingsRepo: SavingsRepository,
    private val loanRepo: LoanRepository
) : ViewModel() {

    val totalSavings: LiveData<Double> = savingsRepo.totalGroupSavings.map { it ?: 0.0 }.asLiveData()
    val totalActiveLoanAmount: LiveData<Double> = loanRepo.totalActiveLoanAmount.map { it ?: 0.0 }.asLiveData()
    val totalMembers: LiveData<Int> = memberRepo.memberCount.asLiveData()
    val totalGroups: LiveData<Int> = groupRepo.allGroups.map { it.size }.asLiveData()
}

class DashboardViewModelFactory(
    private val memberRepo: MemberRepository,
    private val groupRepo: GroupRepository,
    private val savingsRepo: SavingsRepository,
    private val loanRepo: LoanRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(memberRepo, groupRepo, savingsRepo, loanRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
