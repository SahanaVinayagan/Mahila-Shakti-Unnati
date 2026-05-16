package com.example.mahilashaktiunnati.data.model

data class Transaction(
    val id: Int,
    val memberName: String,
    val shgName: String, // Added SHG Name
    val amount: Double,
    val date: Long,
    val type: TransactionType,
    val description: String
)

enum class TransactionType {
    SAVING, REPAYMENT, LOAN_TAKEN
}
