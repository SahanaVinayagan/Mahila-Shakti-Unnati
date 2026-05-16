package com.example.mahilashaktiunnati.data.repository

import com.example.mahilashaktiunnati.data.dao.RepaymentDao
import com.example.mahilashaktiunnati.data.model.Repayment
import kotlinx.coroutines.flow.Flow

class RepaymentRepository(private val repaymentDao: RepaymentDao) {
    fun getRepaymentsForLoan(loanId: Int): Flow<List<Repayment>> = repaymentDao.getRepaymentsForLoan(loanId)

    fun getRepaymentsForMember(memberId: Int): Flow<List<Repayment>> = repaymentDao.getRepaymentsForMember(memberId)

    fun getRepaymentsByGroup(shgName: String): Flow<List<Repayment>> = repaymentDao.getRepaymentsByGroup(shgName)

    fun getAllRepayments(): Flow<List<Repayment>> = repaymentDao.getAllRepayments()

    suspend fun insertRepayment(repayment: Repayment) {
        repaymentDao.insertRepayment(repayment)
    }
}
