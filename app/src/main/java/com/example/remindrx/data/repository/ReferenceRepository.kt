package com.example.remindrx.data.repository

import com.example.remindrx.data.dao.MedicineReferenceDao
import com.example.remindrx.data.model.MedicineReference
import kotlinx.coroutines.flow.Flow

class ReferenceRepository(private val medicineReferenceDao: MedicineReferenceDao) {
    fun searchMedicines(query: String): Flow<List<MedicineReference>> {
        val searchQuery = "%$query%"
        return kotlinx.coroutines.flow.flow {
            medicineReferenceDao.searchMedicines(searchQuery).collect { results ->
                // Filter results to also match brand names
                val filtered = results.filter { reference ->
                    val matchesGeneric = reference.genericName.lowercase().contains(query.lowercase())
                    val matchesBrand = reference.brandNames.any { 
                        it.lowercase().contains(query.lowercase()) 
                    }
                    matchesGeneric || matchesBrand
                }
                emit(filtered)
            }
        }
    }

    suspend fun getMedicineReference(refId: String): MedicineReference? =
        medicineReferenceDao.getMedicineReference(refId)

    fun getMedicineReferenceFlow(refId: String): Flow<MedicineReference?> =
        medicineReferenceDao.getMedicineReferenceFlow(refId)

    suspend fun insertMedicineReferences(references: List<MedicineReference>) {
        medicineReferenceDao.insertMedicineReferences(references)
    }

    suspend fun getAllReferences(): List<MedicineReference> =
        medicineReferenceDao.getAllReferences()
}

