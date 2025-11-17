package com.pillbox.smart.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.content.ContextCompat
import com.pillbox.smart.R

object NotificationHelper {

    const val CHANNEL_ALARMS = "pillbox_alarms"
    const val CHANNEL_ALERTS = "pillbox_alerts"

    fun createNotificationChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Alarm channel — high priority, sound + vibration
        val alarmChannel = NotificationChannel(
            CHANNEL_ALARMS,
            context.getString(R.string.notif_channel_alarms),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Medication dose reminders"
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 500, 200, 500)
            enableLights(true)
            lightColor = ContextCompat.getColor(context, R.color.primary)
        }

        // Alert channel — default priority, for refill + smart warnings
        val alertChannel = NotificationChannel(
            CHANNEL_ALERTS,
            context.getString(R.string.notif_channel_alerts),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Smart alerts and refill warnings"
        }

        manager.createNotificationChannel(alarmChannel)
        manager.createNotificationChannel(alertChannel)
    }
}
