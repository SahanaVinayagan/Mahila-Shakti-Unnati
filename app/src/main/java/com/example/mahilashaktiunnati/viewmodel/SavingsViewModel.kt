package com.example.mahilashaktiunnati.viewmodel

import androidx.lifecycle.*
import com.example.mahilashaktiunnati.data.model.Savings
import com.example.mahilashaktiunnati.data.model.SavingsWithMember
import com.example.mahilashaktiunnati.data.repository.SavingsRepository
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class SavingsViewModel(private val repository: SavingsRepository) : ViewModel() {
    val totalSavings: LiveData<Double> = repository.totalGroupSavings
        .map { it ?: 0.0 }
        .asLiveData()

    val allSavings: LiveData<List<Savings>> = repository.getAllSavings().asLiveData()
    
    val allSavingsWithMember: LiveData<List<SavingsWithMember>> = repository.allSavingsWithMember.asLiveData()

    fun getSavingsForMember(memberId: Int): LiveData<List<Savings>> {
        return repository.getSavingsForMember(memberId).asLiveData()
    }

    fun insert(savings: Savings) = viewModelScope.launch {
        repository.insert(savings)
    }
}
