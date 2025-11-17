package com.pillbox.smart.alarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.pillbox.smart.R
import com.pillbox.smart.data.db.PillBoxDatabase
import com.pillbox.smart.data.db.entity.IntakeStatus
import com.pillbox.smart.util.NotificationHelper
import com.pillbox.smart.util.TtsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_ALARM = "com.pillbox.smart.ALARM_ACTION"
        const val ACTION_TAKE = "com.pillbox.smart.TAKE_PILL_ACTION"
        const val ACTION_SNOOZE = "com.pillbox.smart.SNOOZE_ACTION"
        const val ACTION_ESCALATION = "com.pillbox.smart.ESCALATION_ACTION"
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_ALARM, ACTION_ESCALATION -> handleAlarm(context, intent)
            ACTION_TAKE -> handleTaken(context, intent)
            ACTION_SNOOZE -> handleSnooze(context, intent)
            Intent.ACTION_BOOT_COMPLETED -> rescheduleAll(context)
        }
    }

    private fun handleAlarm(context: Context, intent: Intent) {
        val scheduleId = intent.getLongExtra(AlarmScheduler.EXTRA_SCHEDULE_ID, -1)
        val medName = intent.getStringExtra(AlarmScheduler.EXTRA_MEDICATION_NAME) ?: "Medication"
        val dosageCount = intent.getIntExtra(AlarmScheduler.EXTRA_DOSAGE_COUNT, 1)
        val dayOfWeek = intent.getIntExtra(AlarmScheduler.EXTRA_DAY_OF_WEEK, 0)
        val isEscalation = intent.action == ACTION_ESCALATION

        val notifId = scheduleId.toInt() + (if (isEscalation) 10000 else 0)
        val title = if (isEscalation)
            "⚠️ Missed Dose Reminder"
        else
            context.getString(R.string.notif_take_title)

        val body = if (isEscalation)
            "You haven't taken your $medName yet. Please take it now."
        else
            "Take $medName — $dosageCount pill(s)"

        // Action: Taken
        val takenIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_TAKE
            putExtra(AlarmScheduler.EXTRA_SCHEDULE_ID, scheduleId)
            putExtra(AlarmScheduler.EXTRA_MEDICATION_NAME, medName)
        }
        val takenPi = PendingIntent.getBroadcast(
            context, notifId + 1, takenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action: Snooze
        val snoozeIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(AlarmScheduler.EXTRA_SCHEDULE_ID, scheduleId)
            putExtra(AlarmScheduler.EXTRA_MEDICATION_NAME, medName)
            putExtra(AlarmScheduler.EXTRA_DOSAGE_COUNT, dosageCount)
            putExtra(AlarmScheduler.EXTRA_DAY_OF_WEEK, dayOfWeek)
        }
        val snoozePi = PendingIntent.getBroadcast(
            context, notifId + 2, snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ALARMS)
            .setSmallIcon(R.drawable.ic_pill)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .setColor(context.getColor(R.color.primary))
            .addAction(R.drawable.ic_check_circle, "✅ Taken", takenPi)
            .addAction(0, "⏰ Snooze 15min", snoozePi)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(notifId, notification)

        // TTS alert
        val prefs = context.getSharedPreferences("pillbox_prefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean("tts_enabled", true)) {
            val tts = TtsManager(context)
            tts.speak("$title. $body")
        }

        // Schedule escalation after 15 min if not escalation already
        if (!isEscalation) {
            scheduleEscalation(context, scheduleId, medName, dosageCount, dayOfWeek)
        }
    }

    private fun handleTaken(context: Context, intent: Intent) {
        val scheduleId = intent.getLongExtra(AlarmScheduler.EXTRA_SCHEDULE_ID, -1)
        if (scheduleId == -1L) return

        // Dismiss notification
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(scheduleId.toInt())
        manager.cancel(scheduleId.toInt() + 10000)

        // Log as taken in DB
        CoroutineScope(Dispatchers.IO).launch {
            val db = PillBoxDatabase.getDatabase(context)
            val today = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            val existing = db.intakeLogDao().getLogForScheduleAndDate(scheduleId, today)
            if (existing != null) {
                db.intakeLogDao().updateLogStatus(existing.id, IntakeStatus.TAKEN.name)
            } else {
                db.intakeLogDao().insertLog(
                    com.pillbox.smart.data.db.entity.IntakeLogEntity(
                        scheduleId = scheduleId,
                        date = today,
                        status = IntakeStatus.TAKEN
                    )
                )
            }
        }
    }

    private fun handleSnooze(context: Context, intent: Intent) {
        val scheduleId = intent.getLongExtra(AlarmScheduler.EXTRA_SCHEDULE_ID, -1)
        val medName = intent.getStringExtra(AlarmScheduler.EXTRA_MEDICATION_NAME) ?: "Medication"
        val dosageCount = intent.getIntExtra(AlarmScheduler.EXTRA_DOSAGE_COUNT, 1)
        val dayOfWeek = intent.getIntExtra(AlarmScheduler.EXTRA_DAY_OF_WEEK, 0)

        if (scheduleId == -1L) return

        // Dismiss current notification
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(scheduleId.toInt())

        // Schedule new alarm 15 minutes later
        val snoozeIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_ALARM
            putExtra(AlarmScheduler.EXTRA_SCHEDULE_ID, scheduleId)
            putExtra(AlarmScheduler.EXTRA_MEDICATION_NAME, medName)
            putExtra(AlarmScheduler.EXTRA_DOSAGE_COUNT, dosageCount)
            putExtra(AlarmScheduler.EXTRA_DAY_OF_WEEK, dayOfWeek)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, scheduleId.toInt() + 5000, snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
        alarmManager.setExactAndAllowWhileIdle(
            android.app.AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + 15 * 60 * 1000,
            pendingIntent
        )

        CoroutineScope(Dispatchers.IO).launch {
            val db = PillBoxDatabase.getDatabase(context)
            val today = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            val existing = db.intakeLogDao().getLogForScheduleAndDate(scheduleId, today)
            if (existing != null) {
                db.intakeLogDao().updateLogStatus(existing.id, IntakeStatus.SNOOZED.name)
            }
        }
    }

    private fun scheduleEscalation(
        context: Context, scheduleId: Long, medName: String, dosageCount: Int, dayOfWeek: Int
    ) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_ESCALATION
            putExtra(AlarmScheduler.EXTRA_SCHEDULE_ID, scheduleId)
            putExtra(AlarmScheduler.EXTRA_MEDICATION_NAME, medName)
            putExtra(AlarmScheduler.EXTRA_DOSAGE_COUNT, dosageCount)
            putExtra(AlarmScheduler.EXTRA_DAY_OF_WEEK, dayOfWeek)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, scheduleId.toInt() + 20000, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
        alarmManager.setExactAndAllowWhileIdle(
            android.app.AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + 15 * 60 * 1000,
            pendingIntent
        )
    }

    private fun rescheduleAll(context: Context) {
        // Re-schedule all active alarms after device reboot
        CoroutineScope(Dispatchers.IO).launch {
            val db = PillBoxDatabase.getDatabase(context)
            val schedules = db.scheduleDao().getAllActiveSchedulesList()
            schedules.forEach { schedule ->
                val med = db.medicationDao().getMedicationById(schedule.medicationId)
                if (med != null) {
                    AlarmScheduler.scheduleAlarm(context, schedule, med.name)
                }
            }
        }
    }
}
