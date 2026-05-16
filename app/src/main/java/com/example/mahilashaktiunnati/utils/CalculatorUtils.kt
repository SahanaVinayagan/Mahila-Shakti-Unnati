package com.example.mahilashaktiunnati.utils

object CalculatorUtils {
    fun calculateMonthlyInterest(principal: Double, annualRate: Double): Double {
        return (principal * (annualRate / 100))
    }

    fun calculateTotalRepayment(principal: Double, rate: Double, months: Int): Double {
        return principal + (calculateMonthlyInterest(principal, rate) * months)
    }
}
