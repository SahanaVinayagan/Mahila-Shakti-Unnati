package com.example.mahilashaktiunnati.data.model

import androidx.room.*

@Entity(tableName = "savings")
data class Savings(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val memberId: Int,
    val amount: Double,
    val date: Long = System.currentTimeMillis(),
    val status: String // "Paid" or "Pending"
)
