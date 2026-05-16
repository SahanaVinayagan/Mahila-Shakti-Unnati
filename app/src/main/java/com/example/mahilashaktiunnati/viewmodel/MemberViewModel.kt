package com.example.mahilashaktiunnati.viewmodel

import androidx.lifecycle.*
import com.example.mahilashaktiunnati.data.model.Member
import com.example.mahilashaktiunnati.data.repository.MemberRepository
import kotlinx.coroutines.launch

class MemberViewModel(private val repository: MemberRepository) : ViewModel() {
    val allMembers: LiveData<List<Member>> = repository.allMembers.asLiveData()

    private val _operationStatus = MutableLiveData<String>()
    val operationStatus: LiveData<String> = _operationStatus

    fun insert(member: Member) = viewModelScope.launch {
        val success = repository.insert(member)
        if (success) {
            _operationStatus.value = "SUCCESS"
        } else {
            _operationStatus.value = "EXISTS"
        }
    }

    fun update(member: Member) = viewModelScope.launch {
        val success = repository.update(member)
        if (success) {
            _operationStatus.value = "SUCCESS_UPDATE"
        } else {
            _operationStatus.value = "EXISTS"
        }
    }

    fun delete(member: Member) = viewModelScope.launch {
        repository.delete(member)
    }
}

class MemberViewModelFactory(private val repository: MemberRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MemberViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MemberViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
