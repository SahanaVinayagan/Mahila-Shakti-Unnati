package com.example.mahilashaktiunnati.data.dao

import androidx.room.*
import com.example.mahilashaktiunnati.data.model.Group
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupDao {
    @Query("SELECT * FROM groups")
    fun getAllGroups(): Flow<List<Group>>

    @Insert
    suspend fun insert(group: Group)

    @Delete
    suspend fun deleteGroup(group: Group)
}
