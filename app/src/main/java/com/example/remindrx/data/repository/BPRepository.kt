package com.example.remindrx.data.repository

import com.example.remindrx.data.dao.BPReadingDao
import com.example.remindrx.data.model.BPReading
import kotlinx.coroutines.flow.Flow

class BPRepository(private val bpReadingDao: BPReadingDao) {
    fun getBPReadingsByUser(userId: String): Flow<List<BPReading>> =
        bpReadingDao.getBPReadingsByUser(userId)

    suspend fun getBPReadingsInRange(
        userId: String,
        startTimestamp: Long,
        endTimestamp: Long
    ): List<BPReading> =
        bpReadingDao.getBPReadingsInRange(userId, startTimestamp, endTimestamp)

    suspend fun insertBPReading(reading: BPReading) {
        bpReadingDao.insertBPReading(reading)
    }

    suspend fun deleteBPReading(readingId: Long) {
        bpReadingDao.deleteBPReading(readingId)
    }
}

