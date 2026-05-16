package com.example.mahilashaktiunnati.viewmodel

import androidx.lifecycle.*
import com.example.mahilashaktiunnati.data.model.Loan
import com.example.mahilashaktiunnati.data.model.LoanWithMember
import com.example.mahilashaktiunnati.data.repository.LoanRepository
import kotlinx.coroutines.launch

class LoanViewModel(private val repository: LoanRepository) : ViewModel() {

    val allLoans: LiveData<List<Loan>> = repository.allLoans.asLiveData()
    
    val activeLoans: LiveData<List<Loan>> = repository.activeLoans.asLiveData()
    
    val activeLoansWithMember: LiveData<List<LoanWithMember>> = repository.activeLoansWithMember.asLiveData()

    private val _loanStatus = MutableLiveData<String>()
    val loanStatus: LiveData<String> = _loanStatus

    fun getLoanById(id: Int): LiveData<Loan?> = repository.getLoanById(id).asLiveData()

    fun requestNewLoan(loan: Loan) {
        viewModelScope.launch {
            val activeLoan = repository.getActiveLoan(loan.memberId)
            if (activeLoan != null) {
                _loanStatus.value = "ERROR: Member already has an active loan."
            } else {
                repository.insert(loan)
                _loanStatus.value = "SUCCESS: Loan initiated."
            }
        }
    }
}
