package com.pillbox.smart.data.repository

import com.pillbox.smart.data.db.dao.IntakeLogDao
import com.pillbox.smart.data.db.dao.ScheduleDao
import com.pillbox.smart.data.db.entity.IntakeLogEntity
import com.pillbox.smart.data.db.entity.IntakeStatus
import com.pillbox.smart.data.db.entity.ScheduleEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class ScheduleRepository(
    private val scheduleDao: ScheduleDao,
    private val intakeLogDao: IntakeLogDao
) {
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    // Schedules
    val allActiveSchedules: Flow<List<ScheduleEntity>> = scheduleDao.getAllActiveSchedules()

    fun getSchedulesForDay(day: Int): Flow<List<ScheduleEntity>> =
        scheduleDao.getSchedulesForDay(day)

    fun getSchedulesForMedication(medicationId: Long): Flow<List<ScheduleEntity>> =
        scheduleDao.getSchedulesForMedication(medicationId)

    suspend fun getScheduleById(id: Long): ScheduleEntity? = scheduleDao.getScheduleById(id)

    suspend fun insertSchedule(schedule: ScheduleEntity): Long =
        scheduleDao.insertSchedule(schedule)

    suspend fun updateSchedule(schedule: ScheduleEntity) = scheduleDao.updateSchedule(schedule)

    suspend fun deleteSchedule(schedule: ScheduleEntity) = scheduleDao.deleteSchedule(schedule)

    suspend fun deleteSchedulesForMedication(medicationId: Long) =
        scheduleDao.deleteSchedulesForMedication(medicationId)

    suspend fun getAllActiveSchedulesList(): List<ScheduleEntity> =
        scheduleDao.getAllActiveSchedulesList()

    suspend fun updateAlarmCode(scheduleId: Long, code: Int) =
        scheduleDao.updateAlarmCode(scheduleId, code)

    // Intake Logs
    fun getLogsForDate(date: String): Flow<List<IntakeLogEntity>> =
        intakeLogDao.getLogsForDate(date)

    fun getLogsForDateRange(startDate: String, endDate: String): Flow<List<IntakeLogEntity>> =
        intakeLogDao.getLogsForDateRange(startDate, endDate)

    fun getTakenCountForDate(date: String): Flow<Int> = intakeLogDao.getTakenCountForDate(date)
    fun getMissedCountForDate(date: String): Flow<Int> = intakeLogDao.getMissedCountForDate(date)

    suspend fun getOrCreateLog(scheduleId: Long, date: String): IntakeLogEntity {
        return intakeLogDao.getLogForScheduleAndDate(scheduleId, date)
            ?: IntakeLogEntity(
                scheduleId = scheduleId,
                date = date,
                status = IntakeStatus.PENDING
            ).also { log ->
                val id = intakeLogDao.insertLog(log)
                return log.copy(id = id)
            }
    }

    suspend fun markTaken(scheduleId: Long) {
        val today = LocalDate.now().format(dateFormatter)
        val log = intakeLogDao.getLogForScheduleAndDate(scheduleId, today)
        if (log != null) {
            intakeLogDao.updateLogStatus(log.id, IntakeStatus.TAKEN.name)
        } else {
            intakeLogDao.insertLog(
                IntakeLogEntity(scheduleId = scheduleId, date = today, status = IntakeStatus.TAKEN)
            )
        }
    }

    suspend fun markMissed(scheduleId: Long) {
        val today = LocalDate.now().format(dateFormatter)
        val log = intakeLogDao.getLogForScheduleAndDate(scheduleId, today)
        if (log != null) {
            intakeLogDao.updateLogStatus(log.id, IntakeStatus.MISSED.name)
        } else {
            intakeLogDao.insertLog(
                IntakeLogEntity(scheduleId = scheduleId, date = today, status = IntakeStatus.MISSED)
            )
        }
    }

    suspend fun markSnoozed(scheduleId: Long) {
        val today = LocalDate.now().format(dateFormatter)
        val log = intakeLogDao.getLogForScheduleAndDate(scheduleId, today)
        if (log != null) {
            intakeLogDao.updateLogStatus(log.id, IntakeStatus.SNOOZED.name)
        } else {
            intakeLogDao.insertLog(
                IntakeLogEntity(scheduleId = scheduleId, date = today, status = IntakeStatus.SNOOZED)
            )
        }
    }

    // Adherence stats
    suspend fun getWeeklyStats(weekStart: String, weekEnd: String): Pair<Int, Int> {
        val taken = intakeLogDao.getTakenCountForWeek(weekStart, weekEnd)
        val missed = intakeLogDao.getMissedCountForWeek(weekStart, weekEnd)
        return Pair(taken, missed)
    }

    suspend fun getStreak(): Int {
        val dates = intakeLogDao.getDatesWithTakenDoses()
        if (dates.isEmpty()) return 0
        var streak = 0
        var current = LocalDate.now()
        val sortedDates = dates.map { LocalDate.parse(it, dateFormatter) }.toSortedSet().toList().reversed()
        for (date in sortedDates) {
            if (date == current || date == current.minusDays(1)) {
                streak++
                current = date
            } else break
        }
        return streak
    }
}
