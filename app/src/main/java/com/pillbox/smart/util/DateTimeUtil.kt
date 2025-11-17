package com.pillbox.smart.util

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object DateTimeUtil {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val displayDateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun today(): String = LocalDate.now().format(dateFormatter)

    fun todayDisplay(): String = LocalDate.now().format(displayDateFormatter)

    fun formatDate(date: LocalDate): String = date.format(dateFormatter)

    fun weekStart(): String = LocalDate.now()
        .with(DayOfWeek.MONDAY)
        .format(dateFormatter)

    fun weekEnd(): String = LocalDate.now()
        .with(DayOfWeek.SUNDAY)
        .format(dateFormatter)

    fun formatTime(hour: Int, minute: Int): String =
        LocalTime.of(hour, minute).format(timeFormatter)

    /**
     * Maps our 0=Monday … 6=Sunday to Android Calendar DAY_OF_WEEK equivalent.
     * Returns the day label for display.
     */
    fun dayLabel(dayOfWeek: Int): String = when (dayOfWeek) {
        0 -> "Monday"
        1 -> "Tuesday"
        2 -> "Wednesday"
        3 -> "Thursday"
        4 -> "Friday"
        5 -> "Saturday"
        6 -> "Sunday"
        else -> "Unknown"
    }

    fun dayShort(dayOfWeek: Int): String = when (dayOfWeek) {
        0 -> "MON"; 1 -> "TUE"; 2 -> "WED"; 3 -> "THU"
        4 -> "FRI"; 5 -> "SAT"; 6 -> "SUN"; else -> "?"
    }

    /** Returns our 0–6 index for today (0=Monday) */
    fun todayIndex(): Int = (LocalDate.now().dayOfWeek.value - 1).coerceIn(0, 6)

    /** Returns greeting based on current hour */
    fun greeting(): String = when (LocalTime.now().hour) {
        in 5..11 -> "Good Morning"
        in 12..17 -> "Good Afternoon"
        else -> "Good Evening"
    }

    fun getWeekDates(): List<String> {
        val monday = LocalDate.now().with(DayOfWeek.MONDAY)
        return (0..6).map { monday.plusDays(it.toLong()).format(dateFormatter) }
    }
}
