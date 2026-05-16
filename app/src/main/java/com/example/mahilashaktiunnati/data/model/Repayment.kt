package com.example.mahilashaktiunnati.data.model

import androidx.room.*

@Entity(tableName = "repayments")
data class Repayment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val loanId: Int,
    val amountPaid: Double,
    val date: Long = System.currentTimeMillis()
)
