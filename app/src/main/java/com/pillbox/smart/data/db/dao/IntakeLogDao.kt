package com.pillbox.smart.data.db.dao

import androidx.room.*
import com.pillbox.smart.data.db.entity.IntakeLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IntakeLogDao {

    @Query("SELECT * FROM intake_logs WHERE date = :date ORDER BY timestamp ASC")
    fun getLogsForDate(date: String): Flow<List<IntakeLogEntity>>

    @Query("SELECT * FROM intake_logs WHERE scheduleId = :scheduleId AND date = :date LIMIT 1")
    suspend fun getLogForScheduleAndDate(scheduleId: Long, date: String): IntakeLogEntity?

    @Query("""
        SELECT * FROM intake_logs 
        WHERE date >= :startDate AND date <= :endDate
        ORDER BY date ASC, timestamp ASC
    """)
    fun getLogsForDateRange(startDate: String, endDate: String): Flow<List<IntakeLogEntity>>

    @Query("SELECT COUNT(*) FROM intake_logs WHERE date = :date AND status = 'TAKEN'")
    fun getTakenCountForDate(date: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM intake_logs WHERE date = :date AND status = 'MISSED'")
    fun getMissedCountForDate(date: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: IntakeLogEntity): Long

    @Update
    suspend fun updateLog(log: IntakeLogEntity)

    @Query("UPDATE intake_logs SET status = :status, timestamp = :timestamp WHERE id = :id")
    suspend fun updateLogStatus(id: Long, status: String, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM intake_logs WHERE date < :cutoffDate")
    suspend fun deleteOldLogs(cutoffDate: String)

    @Query("SELECT DISTINCT date FROM intake_logs WHERE status = 'TAKEN' ORDER BY date DESC")
    suspend fun getDatesWithTakenDoses(): List<String>

    @Query("""
        SELECT COUNT(*) FROM intake_logs 
        WHERE date >= :weekStart AND date <= :weekEnd AND status = 'TAKEN'
    """)
    suspend fun getTakenCountForWeek(weekStart: String, weekEnd: String): Int

    @Query("""
        SELECT COUNT(*) FROM intake_logs 
        WHERE date >= :weekStart AND date <= :weekEnd AND status = 'MISSED'
    """)
    suspend fun getMissedCountForWeek(weekStart: String, weekEnd: String): Int
}
