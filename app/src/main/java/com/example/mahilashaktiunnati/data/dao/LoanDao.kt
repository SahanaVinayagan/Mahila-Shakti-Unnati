package com.example.mahilashaktiunnati.data.dao

import androidx.room.*
import com.example.mahilashaktiunnati.data.model.Loan
import com.example.mahilashaktiunnati.data.model.LoanWithMember
import kotlinx.coroutines.flow.Flow

@Dao
interface LoanDao {

    @Query("SELECT * FROM loans ORDER BY startDate DESC")
    fun getAllLoans(): Flow<List<Loan>>

    @Transaction
    @Query("SELECT * FROM loans ORDER BY startDate DESC")
    fun getAllLoansWithMember(): Flow<List<LoanWithMember>>

    @Query("SELECT * FROM loans WHERE memberId = :memberId ORDER BY startDate DESC")
    fun getLoansForMember(memberId: Int): Flow<List<Loan>>

    @Transaction
    @Query("SELECT * FROM loans WHERE memberId = :memberId ORDER BY startDate DESC")
    fun getLoansWithMemberForMember(memberId: Int): Flow<List<LoanWithMember>>

    @Query("SELECT * FROM loans WHERE status = 'Active'")
    fun getActiveLoans(): Flow<List<Loan>>

    @Transaction
    @Query("SELECT * FROM loans WHERE status = 'Active'")
    fun getActiveLoansWithMember(): Flow<List<LoanWithMember>>

    @Query("SELECT COALESCE(SUM(loanAmount), 0) FROM loans WHERE status = 'Active'")
    fun getTotalActiveLoanAmount(): Flow<Double?>

    @Query("""
        SELECT COALESCE(SUM(l.loanAmount), 0)
        FROM loans l
        JOIN members m ON l.memberId = m.id
        WHERE m.shgName = :shgName AND l.status = 'Active'
    """)
    fun getActiveLoanAmountByGroup(shgName: String): Flow<Double?>

    @Query("""
        SELECT l.*
        FROM loans l
        JOIN members m ON l.memberId = m.id
        WHERE m.shgName = :shgName AND l.status = 'Active'
    """)
    fun getActiveLoansByGroup(shgName: String): Flow<List<Loan>>

    @Query("SELECT COUNT(*) FROM loans WHERE memberId = :memberId AND status = 'Active'")
    suspend fun getActiveLoanCountForMember(memberId: Int): Int

    @Query("SELECT * FROM loans WHERE id = :id")
    suspend fun getLoanById(id: Int): Loan?

    @Query("SELECT * FROM loans WHERE id = :id")
    fun getLoanByIdFlow(id: Int): Flow<Loan?>

    @Insert
    suspend fun insert(loan: Loan)

    @Update
    suspend fun update(loan: Loan)
}