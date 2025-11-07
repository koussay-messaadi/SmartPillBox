package com.pillbox.smart.data.db.dao

import androidx.room.*
import com.pillbox.smart.data.db.entity.ScheduleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {

    @Query("SELECT * FROM schedules WHERE isActive = 1 ORDER BY dayOfWeek ASC, timeHour ASC, timeMinute ASC")
    fun getAllActiveSchedules(): Flow<List<ScheduleEntity>>

    @Query("SELECT * FROM schedules WHERE medicationId = :medicationId AND isActive = 1")
    fun getSchedulesForMedication(medicationId: Long): Flow<List<ScheduleEntity>>

    @Query("SELECT * FROM schedules WHERE dayOfWeek = :day AND isActive = 1 ORDER BY timeHour ASC, timeMinute ASC")
    fun getSchedulesForDay(day: Int): Flow<List<ScheduleEntity>>

    @Query("SELECT * FROM schedules WHERE id = :id")
    suspend fun getScheduleById(id: Long): ScheduleEntity?

    @Query("SELECT * FROM schedules WHERE dayOfWeek = :day AND timeHour = :hour AND timeMinute = :minute AND isActive = 1")
    suspend fun getScheduleByDayAndTime(day: Int, hour: Int, minute: Int): ScheduleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: ScheduleEntity): Long

    @Update
    suspend fun updateSchedule(schedule: ScheduleEntity)

    @Delete
    suspend fun deleteSchedule(schedule: ScheduleEntity)

    @Query("DELETE FROM schedules WHERE medicationId = :medicationId")
    suspend fun deleteSchedulesForMedication(medicationId: Long)

    @Query("UPDATE schedules SET alarmRequestCode = :code WHERE id = :id")
    suspend fun updateAlarmCode(id: Long, code: Int)

    @Query("SELECT * FROM schedules WHERE isActive = 1")
    suspend fun getAllActiveSchedulesList(): List<ScheduleEntity>
}
