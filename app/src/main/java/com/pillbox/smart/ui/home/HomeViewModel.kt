package com.pillbox.smart.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pillbox.smart.PillBoxApplication
import com.pillbox.smart.data.db.entity.IntakeStatus
import com.pillbox.smart.data.db.entity.ScheduleEntity
import com.pillbox.smart.util.DateTimeUtil
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ScheduleUiItem(
    val scheduleId: Long,
    val medicationName: String,
    val dosage: String,
    val colorHex: String,
    val timeHour: Int,
    val timeMinute: Int,
    val dosageCount: Int,
    val status: IntakeStatus
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PillBoxApplication
    private val scheduleRepo = app.scheduleRepository
    private val medRepo = app.medicationRepository

    val greeting: String get() = DateTimeUtil.greeting()
    val todayDisplay: String get() = DateTimeUtil.todayDisplay()

    private val _scheduleItems = MutableStateFlow<List<ScheduleUiItem>>(emptyList())
    val scheduleItems: StateFlow<List<ScheduleUiItem>> = _scheduleItems

    private val _takenCount = MutableStateFlow(0)
    val takenCount: StateFlow<Int> = _takenCount

    private val _missedCount = MutableStateFlow(0)
    val missedCount: StateFlow<Int> = _missedCount

    private val _streak = MutableStateFlow(0)
    val streak: StateFlow<Int> = _streak

    init {
        loadTodaySchedule()
        loadStats()
    }

    private fun loadTodaySchedule() {
        viewModelScope.launch {
            val todayIndex = DateTimeUtil.todayIndex()
            val today = DateTimeUtil.today()

            scheduleRepo.getSchedulesForDay(todayIndex).collect { schedules ->
                val items = schedules.mapNotNull { schedule ->
                    val med = medRepo.getMedicationById(schedule.medicationId) ?: return@mapNotNull null
                    val log = scheduleRepo.getOrCreateLog(schedule.id, today)
                    ScheduleUiItem(
                        scheduleId = schedule.id,
                        medicationName = med.name,
                        dosage = "${med.dosage} · ${schedule.dosageCount} pill(s)",
                        colorHex = med.colorHex,
                        timeHour = schedule.timeHour,
                        timeMinute = schedule.timeMinute,
                        dosageCount = schedule.dosageCount,
                        status = log.status
                    )
                }.sortedWith(compareBy({ it.timeHour }, { it.timeMinute }))
                _scheduleItems.value = items
            }
        }
    }

    private fun loadStats() {
        viewModelScope.launch {
            val today = DateTimeUtil.today()
            scheduleRepo.getTakenCountForDate(today).collect { _takenCount.value = it }
        }
        viewModelScope.launch {
            val today = DateTimeUtil.today()
            scheduleRepo.getMissedCountForDate(today).collect { _missedCount.value = it }
        }
        viewModelScope.launch {
            _streak.value = scheduleRepo.getStreak()
        }
    }

    fun refresh() {
        loadTodaySchedule()
        loadStats()
    }
}
