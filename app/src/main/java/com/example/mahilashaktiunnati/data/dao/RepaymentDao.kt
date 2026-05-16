package com.example.mahilashaktiunnati.data.dao

import androidx.room.*
import com.example.mahilashaktiunnati.data.model.Repayment
import kotlinx.coroutines.flow.Flow

@Dao
interface RepaymentDao {
    @Query("SELECT * FROM repayments WHERE loanId = :loanId")
    fun getRepaymentsForLoan(loanId: Int): Flow<List<Repayment>>

    @Query("""
        SELECT r.* FROM repayments r 
        JOIN loans l ON r.loanId = l.id 
        WHERE l.memberId = :memberId 
        ORDER BY r.date DESC
    """)
    fun getRepaymentsForMember(memberId: Int): Flow<List<Repayment>>

    @Query("""
        SELECT r.* FROM repayments r 
        JOIN loans l ON r.loanId = l.id 
        JOIN members m ON l.memberId = m.id 
        WHERE m.shgName = :shgName 
        ORDER BY r.date DESC
    """)
    fun getRepaymentsByGroup(shgName: String): Flow<List<Repayment>>

    @Query("SELECT * FROM repayments ORDER BY date DESC")
    fun getAllRepayments(): Flow<List<Repayment>>

    @Insert
    suspend fun insertRepayment(repayment: Repayment)
}
