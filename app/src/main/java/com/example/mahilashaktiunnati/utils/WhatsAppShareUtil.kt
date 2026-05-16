package com.example.mahilashaktiunnati.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.mahilashaktiunnati.data.model.Loan
import com.example.mahilashaktiunnati.data.model.Member
import java.text.SimpleDateFormat
import java.util.*

object WhatsAppShareUtil {
    private val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    fun shareText(context: Context, message: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
            setPackage("com.whatsapp")
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            intent.setPackage(null)
            context.startActivity(Intent.createChooser(intent, "Share via"))
        }
    }

    fun shareToNumber(context: Context, phoneNumber: String, message: String) {
        val cleanNumber = phoneNumber.replace(Regex("[^\\d]"), "")
        val formattedNumber = if (cleanNumber.length == 10) "91$cleanNumber" else cleanNumber
        val url = "https://api.whatsapp.com/send?phone=$formattedNumber&text=${Uri.encode(message)}"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            setPackage("com.whatsapp")
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            shareText(context, message)
        }
    }

    fun generateMemberReport(member: Member, totalSavings: Double, activeLoan: Loan?): String {
        val loanSection = if (activeLoan != null && activeLoan.status == "Active") {
            """
            *Current Loan Details:*
            - Amount: ₹${activeLoan.loanAmount}
            - Interest Rate: ${activeLoan.interestRate}%
            - Due Date: ${dateFormatter.format(Date(activeLoan.dueDate))}
            - Status: Pending
            """.trimIndent()
        } else {
            "*Loan Status:* No Active Loan"
        }

        val eligibility = totalSavings * 3 // Standard SHG rule: 3 times savings

        return """
            *MAHILA-SHAKTI UNNATI: MEMBER STATEMENT*
            ------------------------------------------
            *Member:* ${member.name}
            *SHG Group:* ${member.shgName}
            *Date:* ${dateFormatter.format(Date())}

            *Financial Summary:*
            - Total Savings: ₹$totalSavings
            - Loan Eligibility: ₹$eligibility
            
            $loanSection

            _Empowering Women, Building Futures._
            ------------------------------------------
        """.trimIndent()
    }

    fun generateGroupReport(
        groupName: String,
        groupCapital: Double,
        memberCount: Int,
        activeLoansCount: Int,
        totalOutstanding: Double
    ): String {
        return """
            *MAHILA-SHAKTI UNNATI: GROUP SUMMARY*
            ------------------------------------------
            *SHG Group:* $groupName
            *Reporting Date:* ${dateFormatter.format(Date())}

            *Group Statistics:*
            - Total Members: $memberCount
            - Group Capital: ₹$groupCapital
            - Active Loans: $activeLoansCount
            - Total Outstanding: ₹$totalOutstanding

            *Growth Status:* ${if (groupCapital > 50000) "Excellent" else "Steady"}
            
            ------------------------------------------
            _Generated via Mahila-Shakti Unnati App_
        """.trimIndent()
    }
}
