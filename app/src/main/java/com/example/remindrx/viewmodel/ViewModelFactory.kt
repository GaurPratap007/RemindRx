package com.example.remindrx.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.remindrx.data.repository.*

class MedicineViewModelFactory(
    private val medicineRepository: MedicineRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MedicineViewModel::class.java)) {
            return MedicineViewModel(medicineRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class BPViewModelFactory(
    private val bpRepository: BPRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BPViewModel::class.java)) {
            return BPViewModel(bpRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class ReferenceViewModelFactory(
    private val referenceRepository: ReferenceRepository,
    private val currentMedicines: List<String> = emptyList()
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReferenceViewModel::class.java)) {
            return ReferenceViewModel(referenceRepository, currentMedicines) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class UserViewModelFactory(
    private val userRepository: UserRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            return UserViewModel(userRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

