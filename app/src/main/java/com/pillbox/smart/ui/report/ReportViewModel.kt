package com.pillbox.smart.ui.report

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pillbox.smart.PillBoxApplication
import com.pillbox.smart.util.DateTimeUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class WeeklyStats(
    val taken: Int,
    val missed: Int,
    val streak: Int,
    val adherencePercent: Int,
    val dailyTaken: List<Int>  // 7 values Mon–Sun
)

class ReportViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PillBoxApplication
    private val scheduleRepo = app.scheduleRepository
    private val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    private val _stats = MutableStateFlow(WeeklyStats(0, 0, 0, 0, List(7) { 0 }))
    val stats: StateFlow<WeeklyStats> = _stats

    val weekRangeDisplay: String
        get() {
            val monday = LocalDate.now().with(DayOfWeek.MONDAY)
            val sunday = monday.plusDays(6)
            val f = DateTimeFormatter.ofPattern("d MMM")
            return "${monday.format(f)} – ${sunday.format(f)}"
        }

    init { loadStats() }

    fun loadStats() {
        viewModelScope.launch {
            val weekStart = DateTimeUtil.weekStart()
            val weekEnd = DateTimeUtil.weekEnd()
            val (taken, missed) = scheduleRepo.getWeeklyStats(weekStart, weekEnd)
            val streak = scheduleRepo.getStreak()
            val total = taken + missed
            val adherence = if (total > 0) (taken * 100 / total) else 0

            // Daily breakdown — use .first() to get a single snapshot
            val monday = LocalDate.now().with(DayOfWeek.MONDAY)
            val dailyTaken = (0..6).map { offset ->
                val date = monday.plusDays(offset.toLong()).format(fmt)
                try {
                    scheduleRepo.getTakenCountForDate(date).first()
                } catch (e: Exception) {
                    0
                }
            }

            _stats.value = WeeklyStats(
                taken = taken,
                missed = missed,
                streak = streak,
                adherencePercent = adherence,
                dailyTaken = dailyTaken
            )
        }
    }
}
