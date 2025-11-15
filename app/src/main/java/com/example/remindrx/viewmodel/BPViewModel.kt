package com.example.remindrx.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.remindrx.data.model.BPReading
import com.example.remindrx.data.repository.BPRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class BPViewModel(
    private val bpRepository: BPRepository,
    private val userId: String = "PRIMARY_USER"
) : ViewModel() {
    private val _bpReadings = MutableStateFlow<List<BPReading>>(emptyList())
    val bpReadings: StateFlow<List<BPReading>> = _bpReadings.asStateFlow()

    init {
        viewModelScope.launch {
            bpRepository.getBPReadingsByUser(userId).collect { readings ->
                _bpReadings.value = readings
            }
        }
    }

    fun addBPReading(reading: BPReading) {
        viewModelScope.launch {
            bpRepository.insertBPReading(reading)
        }
    }

    fun deleteBPReading(readingId: Long) {
        viewModelScope.launch {
            bpRepository.deleteBPReading(readingId)
        }
    }

    fun getBPReadingsForChart(days: Int): List<BPReading> {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -days)
        val startTimestamp = calendar.timeInMillis
        val endTimestamp = System.currentTimeMillis()

        return _bpReadings.value.filter {
            it.timestamp >= startTimestamp && it.timestamp <= endTimestamp
        }.sortedBy { it.timestamp }
    }
}

