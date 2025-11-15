package com.example.remindrx.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.remindrx.data.model.Schedule
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM Schedule WHERE medId = :medId")
    fun getScheduleByMedId(medId: Long): Flow<Schedule?>

    @Query("SELECT * FROM Schedule WHERE medId = :medId")
    suspend fun getScheduleByMedIdSync(medId: Long): Schedule?

    @Query("SELECT * FROM Schedule WHERE scheduleId = :scheduleId")
    suspend fun getScheduleById(scheduleId: Long): Schedule?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: Schedule): Long

    @Update
    suspend fun updateSchedule(schedule: Schedule)

    @Query("DELETE FROM Schedule WHERE medId = :medId")
    suspend fun deleteScheduleByMedId(medId: Long)
}

