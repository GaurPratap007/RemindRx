package com.example.remindrx.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.remindrx.data.model.MedicineReference
import com.example.remindrx.data.repository.ReferenceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReferenceViewModel(
    private val referenceRepository: ReferenceRepository,
    private val currentMedicines: List<String> = emptyList() // List of generic names
) : ViewModel() {
    private val _searchResults = MutableStateFlow<List<MedicineReference>>(emptyList())
    val searchResults: StateFlow<List<MedicineReference>> = _searchResults.asStateFlow()

    private val _selectedReference = MutableStateFlow<MedicineReference?>(null)
    val selectedReference: StateFlow<MedicineReference?> = _selectedReference.asStateFlow()

    fun searchMedicines(query: String) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            referenceRepository.searchMedicines(query).collect { results ->
                _searchResults.value = results
            }
        }
    }

    fun loadReference(refId: String) {
        viewModelScope.launch {
            val reference = referenceRepository.getMedicineReference(refId)
            _selectedReference.value = reference
        }
    }

    fun checkInteractions(reference: MedicineReference): List<String> {
        return reference.interactions.filter { it in currentMedicines }
    }

    fun clearSearch() {
        _searchResults.value = emptyList()
        _selectedReference.value = null
    }
}

