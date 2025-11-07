package com.pillbox.smart.data.db.dao

import androidx.room.*
import com.pillbox.smart.data.db.entity.CompartmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CompartmentDao {

    @Query("SELECT * FROM compartments ORDER BY dayOfWeek ASC")
    fun getAllCompartments(): Flow<List<CompartmentEntity>>

    @Query("SELECT * FROM compartments WHERE dayOfWeek = :day")
    suspend fun getCompartmentByDay(day: Int): CompartmentEntity?

    @Query("SELECT * FROM compartments WHERE dayOfWeek = :day")
    fun observeCompartmentByDay(day: Int): Flow<CompartmentEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompartment(compartment: CompartmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompartments(compartments: List<CompartmentEntity>)

    @Update
    suspend fun updateCompartment(compartment: CompartmentEntity)

    @Query("UPDATE compartments SET pillCount = :count WHERE dayOfWeek = :day")
    suspend fun updatePillCount(day: Int, count: Int)

    @Query("UPDATE compartments SET status = :status WHERE dayOfWeek = :day")
    suspend fun updateStatus(day: Int, status: String)

    @Query("UPDATE compartments SET medicationId = :medicationId, status = :status, pillCount = :pillCount WHERE dayOfWeek = :day")
    suspend fun assignMedication(day: Int, medicationId: Long, status: String, pillCount: Int)

    @Query("UPDATE compartments SET medicationId = NULL, pillCount = 0, status = 'EMPTY' WHERE dayOfWeek = :day")
    suspend fun clearCompartment(day: Int)

    @Query("SELECT * FROM compartments WHERE pillCount <= 2 AND status = 'FILLED'")
    fun getLowPillCompartments(): Flow<List<CompartmentEntity>>
}
