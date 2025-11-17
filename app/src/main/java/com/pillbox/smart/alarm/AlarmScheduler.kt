package com.pillbox.smart.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.pillbox.smart.data.db.entity.ScheduleEntity
import com.pillbox.smart.util.DateTimeUtil
import java.util.Calendar

object AlarmScheduler {

    const val EXTRA_SCHEDULE_ID = "extra_schedule_id"
    const val EXTRA_MEDICATION_NAME = "extra_medication_name"
    const val EXTRA_DOSAGE_COUNT = "extra_dosage_count"
    const val EXTRA_DAY_OF_WEEK = "extra_day_of_week"

    fun scheduleAlarm(context: Context, schedule: ScheduleEntity, medicationName: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_ALARM
            putExtra(EXTRA_SCHEDULE_ID, schedule.id)
            putExtra(EXTRA_MEDICATION_NAME, medicationName)
            putExtra(EXTRA_DOSAGE_COUNT, schedule.dosageCount)
            putExtra(EXTRA_DAY_OF_WEEK, schedule.dayOfWeek)
        }

        val requestCode = schedule.alarmRequestCode.takeIf { it != 0 }
            ?: (schedule.id.toInt() * 100 + schedule.dayOfWeek * 10 + schedule.timeHour)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, schedule.timeHour)
            set(Calendar.MINUTE, schedule.timeMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            // Map our 0=Mon..6=Sun to Calendar.DAY_OF_WEEK (Sun=1, Mon=2, ..., Sat=7)
            val calDay = ((schedule.dayOfWeek + 1) % 7) + 1
            set(Calendar.DAY_OF_WEEK, calDay)
            // If already past, schedule for next week
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.WEEK_OF_YEAR, 1)
            }
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                !alarmManager.canScheduleExactAlarms()
            ) {
                // Fallback to inexact alarm
                alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    AlarmManager.INTERVAL_DAY * 7,
                    pendingIntent
                )
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
            Log.d("AlarmScheduler", "Alarm set for ${medicationName} at ${schedule.timeHour}:${schedule.timeMinute}")
        } catch (e: SecurityException) {
            Log.e("AlarmScheduler", "Cannot schedule exact alarm: ${e.message}")
        }
    }

    fun cancelAlarm(context: Context, requestCode: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
        Log.d("AlarmScheduler", "Alarm cancelled (code=$requestCode)")
    }
}
