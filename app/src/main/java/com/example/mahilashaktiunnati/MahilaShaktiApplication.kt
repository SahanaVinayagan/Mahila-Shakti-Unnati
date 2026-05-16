package com.example.mahilashaktiunnati

import android.app.Application
import com.example.mahilashaktiunnati.data.database.AppDatabase
import com.example.mahilashaktiunnati.data.repository.GroupRepository
import com.example.mahilashaktiunnati.data.repository.LoanRepository
import com.example.mahilashaktiunnati.data.repository.MemberRepository
import com.example.mahilashaktiunnati.data.repository.RepaymentRepository
import com.example.mahilashaktiunnati.data.repository.SavingsRepository

class MahilaShaktiApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val memberRepository by lazy { MemberRepository(database.memberDao()) }
    val loanRepository by lazy { LoanRepository(database.loanDao(), database.repaymentDao()) }
    val groupRepository by lazy { GroupRepository(database.groupDao()) }
    val savingsRepository by lazy { SavingsRepository(database.savingsDao()) }
    val repaymentRepository by lazy { RepaymentRepository(database.repaymentDao()) }
}
