package com.example.remindrx.util

import com.example.remindrx.data.model.Medicine
import com.example.remindrx.data.model.Schedule
import com.example.remindrx.data.model.DoseLog
import com.example.remindrx.data.repository.MedicineRepository
import kotlinx.coroutines.flow.first
import java.util.Calendar

data class TimetableEntry(
    val medicine: Medicine,
    val schedule: Schedule,
    val time: String,
    val timeInMillis: Long,
    val isTaken: Boolean = false
)

suspend fun getTodayTimetable(
    medicines: List<Medicine>,
    medicineRepository: MedicineRepository
): List<TimetableEntry> {
    val calendar = Calendar.getInstance()
    val today = calendar.get(Calendar.DAY_OF_WEEK) // 1 = Sunday, 2 = Monday, etc.
    val now = System.currentTimeMillis()
    
    // Get start and end of today
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    val startOfDay = calendar.timeInMillis
    
    calendar.add(Calendar.DAY_OF_YEAR, 1)
    val endOfDay = calendar.timeInMillis
    
    val entries = mutableListOf<TimetableEntry>()
    
    for (medicine in medicines) {
        if (medicine.isArchived) continue
        
        val schedule = medicineRepository.getScheduleByMedId(medicine.medId) ?: continue
        
        // Check if medicine is active today
        if (schedule.startDate > endOfDay) continue
        if (schedule.endDate != null && schedule.endDate < startOfDay) continue
        
        // Get taken doses for today
        val takenDoses = medicineRepository.getTakenDosesInRange(
            medicine.medId,
            startOfDay,
            endOfDay
        )
        val takenTimes = takenDoses.map { dose ->
            val doseCal = Calendar.getInstance().apply {
                timeInMillis = dose.timestamp
            }
            String.format("%02d:%02d", doseCal.get(Calendar.HOUR_OF_DAY), doseCal.get(Calendar.MINUTE))
        }.toSet()
        
        // Check if today is in the schedule
        val isTodayScheduled = when (schedule.type) {
            "daily" -> true // Daily schedules apply every day
            "weekly" -> schedule.daysOfWeek.contains(today)
            else -> false
        }
        
        if (isTodayScheduled) {
            for (timeStr in schedule.times) {
                val (hour, minute) = timeStr.split(":").map { it.toInt() }
                val timeCal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val timeInMillis = timeCal.timeInMillis
                
                // Only include if time hasn't passed or if it's taken
                val isTaken = takenTimes.contains(timeStr)
                if (timeInMillis >= now || isTaken) {
                    entries.add(
                        TimetableEntry(
                            medicine = medicine,
                            schedule = schedule,
                            time = timeStr,
                            timeInMillis = timeInMillis,
                            isTaken = isTaken
                        )
                    )
                }
            }
        }
    }
    
    // Sort by time
    return entries.sortedBy { it.timeInMillis }
}

suspend fun getUpcomingMedicines(
    medicines: List<Medicine>,
    medicineRepository: MedicineRepository
): List<Medicine> {
    val timetable = getTodayTimetable(medicines, medicineRepository)
    // Filter out taken medicines and get unique medicines
    val upcomingMedIds = timetable
        .filter { !it.isTaken }
        .map { it.medicine.medId }
        .distinct()
    
    return medicines.filter { it.medId in upcomingMedIds }
}

