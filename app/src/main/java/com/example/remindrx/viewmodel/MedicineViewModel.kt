package com.example.remindrx.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.remindrx.data.model.Medicine
import com.example.remindrx.data.model.Schedule
import com.example.remindrx.data.model.DoseLog
import com.example.remindrx.data.repository.MedicineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MedicineViewModel(
    private val medicineRepository: MedicineRepository,
    private val userId: String = "PRIMARY_USER"
) : ViewModel() {
    private val _medicines = MutableStateFlow<List<Medicine>>(emptyList())
    val medicines: StateFlow<List<Medicine>> = _medicines.asStateFlow()

    private val _selectedMedicine = MutableStateFlow<Medicine?>(null)
    val selectedMedicine: StateFlow<Medicine?> = _selectedMedicine.asStateFlow()

    private val _doseLogs = MutableStateFlow<List<DoseLog>>(emptyList())
    val doseLogs: StateFlow<List<DoseLog>> = _doseLogs.asStateFlow()

    init {
        viewModelScope.launch {
            medicineRepository.getMedicinesByUser(userId).collect { meds ->
                _medicines.value = meds
            }
        }
    }

    fun loadMedicine(medId: Long) {
        viewModelScope.launch {
            medicineRepository.getMedicineById(medId).collect { med ->
                _selectedMedicine.value = med
                if (med != null) {
                    medicineRepository.getDoseLogsByMedId(medId).collect { logs ->
                        _doseLogs.value = logs
                    }
                }
            }
        }
    }

    suspend fun addMedicine(medicine: Medicine, schedule: Schedule, context: Context? = null): Long {
        val medId = medicineRepository.insertMedicineWithSchedule(medicine, schedule)
        // Schedule reminders
        context?.let {
            val updatedMedicine = medicine.copy(medId = medId)
            com.example.remindrx.util.ReminderSchedulerHelper.scheduleMedicineReminders(
                it,
                updatedMedicine,
                schedule
            )
        }
        return medId
    }

    fun updateMedicine(medicine: Medicine, schedule: Schedule, context: Context? = null) {
        viewModelScope.launch {
            medicineRepository.updateMedicineWithSchedule(medicine, schedule)
            // Reschedule reminders
            context?.let {
                com.example.remindrx.util.ReminderSchedulerHelper.scheduleMedicineReminders(
                    it,
                    medicine,
                    schedule
                )
            }
        }
    }

    fun logDose(medId: Long, status: String) {
        viewModelScope.launch {
            val doseLog = DoseLog(
                medId = medId,
                timestamp = System.currentTimeMillis(),
                status = status
            )
            medicineRepository.logDose(doseLog)
        }
    }

    fun archiveMedicine(medId: Long) {
        viewModelScope.launch {
            medicineRepository.archiveMedicine(medId)
        }
    }

    fun deleteMedicine(medId: Long, context: Context? = null) {
        viewModelScope.launch {
            context?.let {
                com.example.remindrx.util.ReminderSchedulerHelper.cancelMedicineReminders(it, medId)
            }
            medicineRepository.deleteMedicine(medId)
        }
    }

    fun clearSelectedMedicine() {
        _selectedMedicine.value = null
        _doseLogs.value = emptyList()
    }
}

