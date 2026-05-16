package com.example.mahilashaktiunnati.data.model

import androidx.room.Embedded
import androidx.room.Relation

data class SavingsWithMember(
    @Embedded val savings: Savings,
    @Relation(
        parentColumn = "memberId",
        entityColumn = "id"
    )
    val member: Member
)
