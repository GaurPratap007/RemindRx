package com.example.remindrx.data.repository

import com.example.remindrx.data.dao.MedicineDao
import com.example.remindrx.data.dao.ScheduleDao
import com.example.remindrx.data.dao.DoseLogDao
import com.example.remindrx.data.model.Medicine
import com.example.remindrx.data.model.Schedule
import com.example.remindrx.data.model.DoseLog
import kotlinx.coroutines.flow.Flow

class MedicineRepository(
    private val medicineDao: MedicineDao,
    private val scheduleDao: ScheduleDao,
    private val doseLogDao: DoseLogDao
) {
    fun getMedicinesByUser(userId: String): Flow<List<Medicine>> =
        medicineDao.getMedicinesByUser(userId)

    fun getMedicineById(medId: Long): Flow<Medicine?> = medicineDao.getMedicineById(medId)

    suspend fun getMedicineByIdSync(medId: Long): Medicine? = medicineDao.getMedicineByIdSync(medId)

    suspend fun insertMedicineWithSchedule(medicine: Medicine, schedule: Schedule): Long {
        val medId = medicineDao.insertMedicine(medicine)
        val scheduleWithMedId = schedule.copy(medId = medId)
        scheduleDao.insertSchedule(scheduleWithMedId)
        return medId
    }

    suspend fun updateMedicineWithSchedule(medicine: Medicine, schedule: Schedule) {
        medicineDao.updateMedicine(medicine)
        scheduleDao.updateSchedule(schedule)
    }

    suspend fun getScheduleByMedId(medId: Long): Schedule? =
        scheduleDao.getScheduleByMedIdSync(medId)

    fun getDoseLogsByMedId(medId: Long): Flow<List<DoseLog>> =
        doseLogDao.getDoseLogsByMedId(medId)

    suspend fun logDose(doseLog: DoseLog) {
        doseLogDao.insertDoseLog(doseLog)
    }

    suspend fun getTakenDosesInRange(medId: Long, startTimestamp: Long, endTimestamp: Long): List<DoseLog> {
        return doseLogDao.getTakenDosesInRange(medId, startTimestamp, endTimestamp)
    }

    suspend fun archiveMedicine(medId: Long) {
        medicineDao.archiveMedicine(medId)
    }

    suspend fun deleteMedicine(medId: Long) {
        scheduleDao.deleteScheduleByMedId(medId)
        medicineDao.deleteMedicine(medId)
    }
}

