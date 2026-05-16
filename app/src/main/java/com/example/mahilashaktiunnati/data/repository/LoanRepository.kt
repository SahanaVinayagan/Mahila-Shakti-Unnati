package com.example.mahilashaktiunnati.data.repository

import com.example.mahilashaktiunnati.data.dao.LoanDao
import com.example.mahilashaktiunnati.data.dao.RepaymentDao
import com.example.mahilashaktiunnati.data.model.Loan
import com.example.mahilashaktiunnati.data.model.LoanWithMember
import com.example.mahilashaktiunnati.data.model.Repayment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class LoanRepository(private val loanDao: LoanDao, private val repaymentDao: RepaymentDao) {
    val allLoans: Flow<List<Loan>> = loanDao.getAllLoans()
    val allLoansWithMember: Flow<List<LoanWithMember>> = loanDao.getAllLoansWithMember()
    val activeLoans: Flow<List<Loan>> = loanDao.getActiveLoans()
    val activeLoansWithMember: Flow<List<LoanWithMember>> = loanDao.getActiveLoansWithMember()
    val totalActiveLoanAmount: Flow<Double?> = loanDao.getTotalActiveLoanAmount()

    fun getLoansForMember(memberId: Int): Flow<List<Loan>> = loanDao.getLoansForMember(memberId)

    fun getActiveLoanAmountByGroup(shgName: String): Flow<Double?> = loanDao.getActiveLoanAmountByGroup(shgName)
    
    fun getActiveLoansByGroup(shgName: String): Flow<List<Loan>> = loanDao.getActiveLoansByGroup(shgName)

    suspend fun getActiveLoan(memberId: Int): Loan? {
        return loanDao.getLoansForMember(memberId).first().find { it.status == "Active" }
    }

    fun getLoanById(id: Int): Flow<Loan?> = loanDao.getLoanByIdFlow(id)

    suspend fun insert(loan: Loan): Boolean {
        val activeCount = loanDao.getActiveLoanCountForMember(loan.memberId)
        return if (activeCount == 0) {
            loanDao.insert(loan)
            true
        } else {
            false
        }
    }

    suspend fun update(loan: Loan) = loanDao.update(loan)

    suspend fun addRepayment(repayment: Repayment): String {
        val loan = loanDao.getLoanById(repayment.loanId) ?: return "Error: Loan not found"
        val repayments = repaymentDao.getRepaymentsForLoan(repayment.loanId).first()
        val totalRepaidBefore = repayments.sumOf { it.amountPaid }
        val totalPayable = loan.getTotalPayable()
        
        val remaining = totalPayable - totalRepaidBefore
        
        if (repayment.amountPaid > remaining + 0.01) {
            return "Error: Maximum allowed payment is ₹${String.format("%.2f", remaining)}"
        }

        repaymentDao.insertRepayment(repayment)
        
        if (totalRepaidBefore + repayment.amountPaid >= totalPayable - 0.01) {
            loanDao.update(loan.copy(status = "Paid"))
            return "Success: Loan fully repaid!"
        }
        
        return "Success: Repayment of ₹${repayment.amountPaid} recorded."
    }
}
