package com.example.remindrx.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.remindrx.data.model.Medicine
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {
    @Query("SELECT * FROM Medicine WHERE userId = :userId AND isArchived = 0 ORDER BY brandName ASC")
    fun getMedicinesByUser(userId: String): Flow<List<Medicine>>

    @Query("SELECT * FROM Medicine WHERE medId = :medId")
    fun getMedicineById(medId: Long): Flow<Medicine?>

    @Query("SELECT * FROM Medicine WHERE medId = :medId")
    suspend fun getMedicineByIdSync(medId: Long): Medicine?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: Medicine): Long

    @Update
    suspend fun updateMedicine(medicine: Medicine)

    @Query("UPDATE Medicine SET isArchived = 1 WHERE medId = :medId")
    suspend fun archiveMedicine(medId: Long)

    @Query("DELETE FROM Medicine WHERE medId = :medId")
    suspend fun deleteMedicine(medId: Long)
}

