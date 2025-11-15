package com.example.remindrx.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.remindrx.data.model.MedicineReference
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineReferenceDao {
    @Query("SELECT * FROM MedicineReference WHERE LOWER(genericName) LIKE LOWER(:query)")
    fun searchMedicines(query: String): Flow<List<MedicineReference>>

    @Query("SELECT * FROM MedicineReference WHERE refId = :refId")
    suspend fun getMedicineReference(refId: String): MedicineReference?

    @Query("SELECT * FROM MedicineReference WHERE refId = :refId")
    fun getMedicineReferenceFlow(refId: String): Flow<MedicineReference?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicineReference(reference: MedicineReference)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicineReferences(references: List<MedicineReference>)

    @Query("SELECT * FROM MedicineReference")
    suspend fun getAllReferences(): List<MedicineReference>
}

