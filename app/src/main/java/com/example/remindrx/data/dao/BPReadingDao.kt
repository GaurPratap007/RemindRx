package com.example.remindrx.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.remindrx.data.model.BPReading
import kotlinx.coroutines.flow.Flow

@Dao
interface BPReadingDao {
    @Query("SELECT * FROM BPReading WHERE userId = :userId ORDER BY timestamp DESC")
    fun getBPReadingsByUser(userId: String): Flow<List<BPReading>>

    @Query("SELECT * FROM BPReading WHERE userId = :userId AND timestamp >= :startTimestamp AND timestamp < :endTimestamp ORDER BY timestamp ASC")
    suspend fun getBPReadingsInRange(userId: String, startTimestamp: Long, endTimestamp: Long): List<BPReading>

    @Query("SELECT * FROM BPReading WHERE readingId = :readingId")
    suspend fun getBPReadingById(readingId: Long): BPReading?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBPReading(reading: BPReading)

    @Query("DELETE FROM BPReading WHERE readingId = :readingId")
    suspend fun deleteBPReading(readingId: Long)
}

