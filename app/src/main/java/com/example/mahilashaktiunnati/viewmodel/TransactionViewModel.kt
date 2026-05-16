package com.example.mahilashaktiunnati.viewmodel

import androidx.lifecycle.*
import com.example.mahilashaktiunnati.data.model.Transaction
import com.example.mahilashaktiunnati.data.model.TransactionType
import com.example.mahilashaktiunnati.data.repository.LoanRepository
import com.example.mahilashaktiunnati.data.repository.MemberRepository
import com.example.mahilashaktiunnati.data.repository.RepaymentRepository
import com.example.mahilashaktiunnati.data.repository.SavingsRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

class TransactionViewModel(
    private val memberRepo: MemberRepository,
    private val savingsRepo: SavingsRepository,
    private val repaymentRepo: RepaymentRepository,
    private val loanRepo: LoanRepository
) : ViewModel() {

    fun getMemberTransactions(memberId: Int): LiveData<List<Transaction>> = liveData {
        val member = memberRepo.getMemberById(memberId) ?: return@liveData
        
        combine(
            savingsRepo.getSavingsForMember(memberId),
            repaymentRepo.getRepaymentsForMember(memberId),
            loanRepo.getLoansForMember(memberId)
        ) { savings, repayments, loans ->
            val transactions = mutableListOf<Transaction>()
            
            savings.forEach {
                transactions.add(Transaction(
                    id = it.id,
                    memberName = member.name,
                    shgName = member.shgName,
                    amount = it.amount,
                    date = it.date,
                    type = TransactionType.SAVING,
                    description = "Weekly Savings Contribution"
                ))
            }
            
            repayments.forEach {
                transactions.add(Transaction(
                    id = it.id,
                    memberName = member.name,
                    shgName = member.shgName,
                    amount = it.amountPaid,
                    date = it.date,
                    type = TransactionType.REPAYMENT,
                    description = "Loan Installment Paid"
                ))
            }

            loans.forEach {
                transactions.add(Transaction(
                    id = it.id,
                    memberName = member.name,
                    shgName = member.shgName,
                    amount = it.loanAmount,
                    date = it.startDate,
                    type = TransactionType.LOAN_TAKEN,
                    description = "New Loan Disbursed"
                ))
            }
            
            transactions.sortedByDescending { it.date }
        }.collect { emit(it) }
    }

    fun getGroupTransactions(shgName: String): LiveData<List<Transaction>> = liveData {
        val members = memberRepo.getMembersByGroup(shgName).first()
        val memberMap = members.associateBy { it.id }
        val groupMemberIds = memberMap.keys
        
        val savingsFlow = savingsRepo.getSavingsListByGroup(shgName)
        val repaymentsFlow = repaymentRepo.getRepaymentsByGroup(shgName)
        val loansFlow = loanRepo.allLoans

        combine(
            savingsFlow,
            repaymentsFlow,
            loansFlow
        ) { savings, repayments, allLoans ->
            val transactions = mutableListOf<Transaction>()
            
            savings.forEach {
                val member = memberMap[it.memberId]
                val mName = member?.name ?: "Member"
                val sName = member?.shgName ?: shgName
                transactions.add(Transaction(
                    id = it.id,
                    memberName = mName,
                    shgName = sName,
                    amount = it.amount,
                    date = it.date,
                    type = TransactionType.SAVING,
                    description = "Savings: $mName"
                ))
            }
            
            val loanMap = allLoans.associateBy { it.id }
            repayments.forEach {
                val loan = loanMap[it.loanId]
                if (loan != null && loan.memberId in groupMemberIds) {
                    val member = memberMap[loan.memberId]
                    val mName = member?.name ?: "Member"
                    val sName = member?.shgName ?: shgName
                    transactions.add(Transaction(
                        id = it.id,
                        memberName = mName,
                        shgName = sName,
                        amount = it.amountPaid,
                        date = it.date,
                        type = TransactionType.REPAYMENT,
                        description = "Repayment: $mName"
                    ))
                }
            }

            allLoans.filter { it.memberId in groupMemberIds }.forEach {
                val member = memberMap[it.memberId]
                val mName = member?.name ?: "Member"
                val sName = member?.shgName ?: shgName
                transactions.add(Transaction(
                    id = it.id,
                    memberName = mName,
                    shgName = sName,
                    amount = it.loanAmount,
                    date = it.startDate,
                    type = TransactionType.LOAN_TAKEN,
                    description = "Loan Issued: $mName"
                ))
            }
            
            transactions.sortedByDescending { it.date }
        }.collect { emit(it) }
    }

    fun getAllTransactions(): LiveData<List<Transaction>> = liveData {
        combine(
            memberRepo.allMembers,
            savingsRepo.getAllSavings(),
            repaymentRepo.getAllRepayments(),
            loanRepo.allLoans
        ) { members, savings, repayments, loans ->
            val memberMap = members.associateBy { it.id }
            val loanMap = loans.associateBy { it.id }
            val transactions = mutableListOf<Transaction>()

            savings.forEach {
                val member = memberMap[it.memberId]
                val mName = member?.name ?: "Unknown"
                val sName = member?.shgName ?: "N/A"
                transactions.add(Transaction(
                    id = it.id,
                    memberName = mName,
                    shgName = sName,
                    amount = it.amount,
                    date = it.date,
                    type = TransactionType.SAVING,
                    description = "Savings Collection"
                ))
            }

            repayments.forEach {
                val loan = loanMap[it.loanId]
                val member = loan?.let { l -> memberMap[l.memberId] }
                val mName = member?.name ?: "Unknown"
                val sName = member?.shgName ?: "N/A"
                transactions.add(Transaction(
                    id = it.id,
                    memberName = mName,
                    shgName = sName,
                    amount = it.amountPaid,
                    date = it.date,
                    type = TransactionType.REPAYMENT,
                    description = "Loan Repayment"
                ))
            }

            loans.forEach {
                val member = memberMap[it.memberId]
                val mName = member?.name ?: "Unknown"
                val sName = member?.shgName ?: "N/A"
                transactions.add(Transaction(
                    id = it.id,
                    memberName = mName,
                    shgName = sName,
                    amount = it.loanAmount,
                    date = it.startDate,
                    type = TransactionType.LOAN_TAKEN,
                    description = "Loan Disbursed"
                ))
            }

            transactions.sortedByDescending { it.date }
        }.collect { emit(it) }
    }

    fun getLoanOnlyHistory(): LiveData<List<Transaction>> = liveData {
        combine(
            memberRepo.allMembers,
            repaymentRepo.getAllRepayments(),
            loanRepo.allLoans
        ) { members, repayments, loans ->
            val memberMap = members.associateBy { it.id }
            val loanMap = loans.associateBy { it.id }
            val transactions = mutableListOf<Transaction>()

            repayments.forEach {
                val loan = loanMap[it.loanId]
                val member = loan?.let { l -> memberMap[l.memberId] }
                val mName = member?.name ?: "Unknown"
                val sName = member?.shgName ?: "N/A"
                transactions.add(Transaction(
                    id = it.id,
                    memberName = mName,
                    shgName = sName,
                    amount = it.amountPaid,
                    date = it.date,
                    type = TransactionType.REPAYMENT,
                    description = "Repayment Paid"
                ))
            }

            loans.forEach {
                val member = memberMap[it.memberId]
                val mName = member?.name ?: "Unknown"
                val sName = member?.shgName ?: "N/A"
                transactions.add(Transaction(
                    id = it.id,
                    memberName = mName,
                    shgName = sName,
                    amount = it.loanAmount,
                    date = it.startDate,
                    type = TransactionType.LOAN_TAKEN,
                    description = "Loan Amount Issued"
                ))
            }

            transactions.sortedByDescending { it.date }
        }.collect { emit(it) }
    }
}

class TransactionViewModelFactory(
    private val memberRepo: MemberRepository,
    private val savingsRepo: SavingsRepository,
    private val repaymentRepo: RepaymentRepository,
    private val loanRepo: LoanRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TransactionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TransactionViewModel(memberRepo, savingsRepo, repaymentRepo, loanRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
