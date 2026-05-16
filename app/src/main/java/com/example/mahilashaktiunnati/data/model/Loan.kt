package com.example.mahilashaktiunnati.data.model

import androidx.room.*
import java.text.SimpleDateFormat
import java.util.*

@Entity(tableName = "loans")
data class Loan(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val memberId: Int,
    val loanAmount: Double,
    val interestRate: Double, // Assuming monthly interest rate as common in SHGs
    val durationMonths: Int,
    val startDate: Long = System.currentTimeMillis(),
    val dueDate: Long,
    val status: String = "Active" // "Active", "Paid", "Pending"
) {
    /**
     * Calculates the total interest amount based on simple interest.
     * Interest = (Principal * Rate * Time) / 100
     */
    fun getInterestAmount(): Double {
        return (loanAmount * interestRate * durationMonths) / 100
    }

    /**
     * Calculates the total amount to be repaid (Principal + Interest).
     */
    fun getTotalPayable(): Double {
        return loanAmount + getInterestAmount()
    }

    /**
     * Calculates the monthly installment (EMI) amount.
     */
    fun getMonthlyInstallment(): Double {
        return if (durationMonths > 0) getTotalPayable() / durationMonths else getTotalPayable()
    }

    /**
     * Checks if the loan is past its due date.
     */
    fun isOverdue(): Boolean {
        return System.currentTimeMillis() > dueDate && status == "Active"
    }

    /**
     * Returns a human-readable string of the start date.
     */
    fun getFormattedStartDate(): String {
        return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(startDate))
    }

    /**
     * Returns a human-readable string of the due date.
     */
    fun getFormattedDueDate(): String {
        return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(dueDate))
    }
}
