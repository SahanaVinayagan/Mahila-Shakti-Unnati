package com.example.mahilashaktiunnati.data.model

import androidx.room.*

@Entity(
    tableName = "groups",
    indices = [Index(value = ["name"], unique = true)]
)
data class Group(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val location: String,
    val createdAt: Long = System.currentTimeMillis()
)
