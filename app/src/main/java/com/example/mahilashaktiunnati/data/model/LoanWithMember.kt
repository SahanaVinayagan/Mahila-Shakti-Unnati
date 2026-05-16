package com.example.mahilashaktiunnati.data.model

import androidx.room.Embedded
import androidx.room.Relation

data class LoanWithMember(
    @Embedded val loan: Loan,
    @Relation(
        parentColumn = "memberId",
        entityColumn = "id"
    )
    val member: Member
)
