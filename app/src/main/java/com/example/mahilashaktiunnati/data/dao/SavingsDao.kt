package com.example.mahilashaktiunnati.data.dao

import androidx.room.*
import com.example.mahilashaktiunnati.data.model.Savings
import com.example.mahilashaktiunnati.data.model.SavingsWithMember
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingsDao {
    @Query("SELECT * FROM savings WHERE memberId = :memberId ORDER BY date DESC")
    fun getSavingsForMember(memberId: Int): Flow<List<Savings>>

    @Transaction
    @Query("SELECT * FROM savings WHERE memberId = :memberId ORDER BY date DESC")
    fun getSavingsWithMemberForMember(memberId: Int): Flow<List<SavingsWithMember>>

    @Query("SELECT SUM(amount) FROM savings WHERE status = 'Paid'")
    fun getTotalGroupSavings(): Flow<Double?>

    @Query("SELECT SUM(s.amount) FROM savings s JOIN members m ON s.memberId = m.id WHERE m.shgName = :shgName AND s.status = 'Paid'")
    fun getSavingsByGroup(shgName: String): Flow<Double?>

    @Query("""
        SELECT s.* FROM savings s 
        JOIN members m ON s.memberId = m.id 
        WHERE m.shgName = :shgName 
        ORDER BY s.date DESC
    """)
    fun getSavingsListByGroup(shgName: String): Flow<List<Savings>>

    @Query("SELECT * FROM savings ORDER BY date DESC")
    fun getAllSavings(): Flow<List<Savings>>

    @Transaction
    @Query("SELECT * FROM savings ORDER BY date DESC")
    fun getAllSavingsWithMember(): Flow<List<SavingsWithMember>>

    @Insert
    suspend fun insert(savings: Savings)
}
