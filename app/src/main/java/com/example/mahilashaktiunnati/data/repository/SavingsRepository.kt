package com.example.mahilashaktiunnati.data.repository

import com.example.mahilashaktiunnati.data.dao.SavingsDao
import com.example.mahilashaktiunnati.data.model.Savings
import com.example.mahilashaktiunnati.data.model.SavingsWithMember
import kotlinx.coroutines.flow.Flow

class SavingsRepository(private val savingsDao: SavingsDao) {
    fun getSavingsForMember(memberId: Int): Flow<List<Savings>> = savingsDao.getSavingsForMember(memberId)
    val totalGroupSavings: Flow<Double?> = savingsDao.getTotalGroupSavings()

    fun getSavingsByGroup(shgName: String): Flow<Double?> = savingsDao.getSavingsByGroup(shgName)
    
    fun getSavingsListByGroup(shgName: String): Flow<List<Savings>> = savingsDao.getSavingsListByGroup(shgName)

    fun getAllSavings(): Flow<List<Savings>> = savingsDao.getAllSavings()
    
    val allSavingsWithMember: Flow<List<SavingsWithMember>> = savingsDao.getAllSavingsWithMember()

    suspend fun insert(savings: Savings) {
        savingsDao.insert(savings)
    }
}
