package com.pillbox.smart.data.repository

import com.pillbox.smart.data.db.dao.CompartmentDao
import com.pillbox.smart.data.db.dao.DrugInteractionDao
import com.pillbox.smart.data.db.dao.MedicationDao
import com.pillbox.smart.data.db.entity.CompartmentEntity
import com.pillbox.smart.data.db.entity.CompartmentStatus
import com.pillbox.smart.data.db.entity.DrugInteractionEntity
import com.pillbox.smart.data.db.entity.MedicationEntity
import kotlinx.coroutines.flow.Flow

class MedicationRepository(
    private val medicationDao: MedicationDao,
    private val compartmentDao: CompartmentDao,
    private val drugInteractionDao: DrugInteractionDao
) {
    // Medications
    val allMedications: Flow<List<MedicationEntity>> = medicationDao.getAllMedications()
    val preloadedMedications: Flow<List<MedicationEntity>> = medicationDao.getPreloadedMedications()

    suspend fun getMedicationById(id: Long): MedicationEntity? =
        medicationDao.getMedicationById(id)

    suspend fun insertMedication(medication: MedicationEntity): Long =
        medicationDao.insertMedication(medication)

    suspend fun updateMedication(medication: MedicationEntity) =
        medicationDao.updateMedication(medication)

    suspend fun deleteMedication(medication: MedicationEntity) =
        medicationDao.deleteMedication(medication)

    // Compartments
    val allCompartments: Flow<List<CompartmentEntity>> = compartmentDao.getAllCompartments()

    suspend fun getCompartmentByDay(day: Int): CompartmentEntity? =
        compartmentDao.getCompartmentByDay(day)

    fun observeCompartmentByDay(day: Int): Flow<CompartmentEntity?> =
        compartmentDao.observeCompartmentByDay(day)

    suspend fun assignMedicationToCompartment(day: Int, medicationId: Long, pillCount: Int) {
        compartmentDao.assignMedication(day, medicationId, CompartmentStatus.FILLED.name, pillCount)
    }

    suspend fun updatePillCount(day: Int, count: Int) {
        compartmentDao.updatePillCount(day, count)
        val newStatus = if (count > 0) CompartmentStatus.FILLED.name else CompartmentStatus.EMPTY.name
        compartmentDao.updateStatus(day, newStatus)
    }

    suspend fun markCompartmentTaken(day: Int) =
        compartmentDao.updateStatus(day, CompartmentStatus.TAKEN.name)

    suspend fun clearCompartment(day: Int) = compartmentDao.clearCompartment(day)

    val lowPillCompartments: Flow<List<CompartmentEntity>> = compartmentDao.getLowPillCompartments()

    // Drug Interactions
    suspend fun checkInteraction(id1: Long, id2: Long): DrugInteractionEntity? =
        drugInteractionDao.getInteraction(id1, id2)

    fun getInteractionsForMedication(medicationId: Long): Flow<List<DrugInteractionEntity>> =
        drugInteractionDao.getInteractionsForMedication(medicationId)
}
