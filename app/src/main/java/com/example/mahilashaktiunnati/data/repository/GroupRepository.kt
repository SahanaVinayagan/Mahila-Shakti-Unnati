package com.example.mahilashaktiunnati.data.repository

import com.example.mahilashaktiunnati.data.dao.GroupDao
import com.example.mahilashaktiunnati.data.model.Group
import kotlinx.coroutines.flow.Flow

class GroupRepository(private val groupDao: GroupDao) {
    val allGroups: Flow<List<Group>> = groupDao.getAllGroups()

    suspend fun insert(group: Group) {
        groupDao.insert(group)
    }

    suspend fun delete(group: Group) {
        groupDao.deleteGroup(group)
    }
}
