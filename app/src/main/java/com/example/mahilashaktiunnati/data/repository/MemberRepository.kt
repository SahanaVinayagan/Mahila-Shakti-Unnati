package com.example.mahilashaktiunnati.data.repository

import com.example.mahilashaktiunnati.data.dao.MemberDao
import com.example.mahilashaktiunnati.data.model.Member
import kotlinx.coroutines.flow.Flow

class MemberRepository(private val memberDao: MemberDao) {
    val allMembers: Flow<List<Member>> = memberDao.getAllMembers()
    val memberCount: Flow<Int> = memberDao.getMemberCount()

    fun getMembersByGroup(shgName: String): Flow<List<Member>> = memberDao.getMembersByGroup(shgName)

    suspend fun insert(member: Member): Boolean {
        val existingMember = memberDao.getMemberByPhone(member.phone)
        return if (existingMember == null) {
            memberDao.insert(member)
            true
        } else {
            false
        }
    }

    suspend fun update(member: Member): Boolean {
        val existingMember = memberDao.getMemberByPhone(member.phone)
        // If phone changed, check if new phone exists in another record
        return if (existingMember == null || existingMember.id == member.id) {
            memberDao.update(member)
            true
        } else {
            false
        }
    }

    suspend fun delete(member: Member) {
        memberDao.delete(member)
    }

    suspend fun getMemberById(id: Int) = memberDao.getMemberById(id)
}
