package com.example.mahilashaktiunnati.viewmodel

import androidx.lifecycle.*
import com.example.mahilashaktiunnati.data.model.Repayment
import com.example.mahilashaktiunnati.data.repository.LoanRepository
import com.example.mahilashaktiunnati.data.repository.RepaymentRepository
import kotlinx.coroutines.launch

class RepaymentViewModel(
    private val repaymentRepo: RepaymentRepository,
    private val loanRepo: LoanRepository
) : ViewModel() {

    private val _repaymentStatus = MutableLiveData<String>()
    val repaymentStatus: LiveData<String> = _repaymentStatus

    fun getRepaymentsForLoan(loanId: Int): LiveData<List<Repayment>> = 
        repaymentRepo.getRepaymentsForLoan(loanId).asLiveData()

    fun addRepayment(repayment: Repayment) = viewModelScope.launch {
        val result = loanRepo.addRepayment(repayment)
        _repaymentStatus.value = result
    }
}

class RepaymentViewModelFactory(
    private val repaymentRepo: RepaymentRepository,
    private val loanRepo: LoanRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RepaymentViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RepaymentViewModel(repaymentRepo, loanRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
