package com.example.remindrx.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.remindrx.data.model.DoseLog
import kotlinx.coroutines.flow.Flow

@Dao
interface DoseLogDao {
    @Query("SELECT * FROM DoseLog WHERE medId = :medId ORDER BY timestamp DESC")
    fun getDoseLogsByMedId(medId: Long): Flow<List<DoseLog>>

    @Query("SELECT * FROM DoseLog WHERE medId = :medId AND timestamp >= :startTimestamp AND timestamp < :endTimestamp")
    suspend fun getDoseLogsInRange(medId: Long, startTimestamp: Long, endTimestamp: Long): List<DoseLog>

    @Query("SELECT * FROM DoseLog WHERE medId = :medId AND timestamp >= :startTimestamp ORDER BY timestamp DESC")
    fun getRecentDoseLogs(medId: Long, startTimestamp: Long): Flow<List<DoseLog>>

    @Query("SELECT * FROM DoseLog WHERE medId = :medId AND timestamp >= :startTimestamp AND timestamp < :endTimestamp AND status = 'taken'")
    suspend fun getTakenDosesInRange(medId: Long, startTimestamp: Long, endTimestamp: Long): List<DoseLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoseLog(doseLog: DoseLog)

    @Query("DELETE FROM DoseLog WHERE logId = :logId")
    suspend fun deleteDoseLog(logId: Long)
}

