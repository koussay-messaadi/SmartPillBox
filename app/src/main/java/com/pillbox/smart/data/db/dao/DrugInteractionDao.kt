package com.pillbox.smart.data.db.dao

import androidx.room.*
import com.pillbox.smart.data.db.entity.DrugInteractionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DrugInteractionDao {

    @Query("""
        SELECT * FROM drug_interactions 
        WHERE (medicationId1 = :id1 AND medicationId2 = :id2) 
           OR (medicationId1 = :id2 AND medicationId2 = :id1)
    """)
    suspend fun getInteraction(id1: Long, id2: Long): DrugInteractionEntity?

    @Query("""
        SELECT * FROM drug_interactions
        WHERE medicationId1 = :medicationId OR medicationId2 = :medicationId
    """)
    fun getInteractionsForMedication(medicationId: Long): Flow<List<DrugInteractionEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertInteractions(interactions: List<DrugInteractionEntity>)

    @Delete
    suspend fun deleteInteraction(interaction: DrugInteractionEntity)
}
