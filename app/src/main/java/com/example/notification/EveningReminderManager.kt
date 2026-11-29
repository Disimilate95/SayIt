package com.example.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.model.AppLanguage
import java.util.Calendar

/**
 * 5.2: Optional Evening Reminder via local AlarmManager.
 * Zero network, zero storage of thoughts, neutral prompt: "Хочешь что-то отпустить?".
 */
object EveningReminderManager {
    private const val PREFS_NAME = "sayit_prefs"
    private const val KEY_ENABLED = "key_evening_reminder_enabled"
    private const val KEY_HOUR = "key_evening_reminder_hour"
    private const val KEY_MINUTE = "key_evening_reminder_minute"
    const val CHANNEL_ID = "sayit_evening_reminder_channel"
    private const val ALARM_REQUEST_CODE = 4040

    fun isEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_ENABLED, false)
    }

    fun getTime(context: Context): Pair<Int, Int> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hour = prefs.getInt(KEY_HOUR, 21) // 21:00 (9 PM) default
        val minute = prefs.getInt(KEY_MINUTE, 0)
        return Pair(hour, minute)
    }

    fun setReminder(context: Context, enabled: Boolean, hour: Int = 21, minute: Int = 0) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_ENABLED, enabled)
            .putInt(KEY_HOUR, hour)
            .putInt(KEY_MINUTE, minute)
            .apply()

        if (enabled) {
            scheduleAlarm(context, hour, minute)
        } else {
            cancelAlarm(context)
        }
    }

    fun scheduleAlarm(context: Context, hour: Int, minute: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, SayItReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            // If time already passed today, schedule for tomorrow
            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } catch (e: SecurityException) {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    fun cancelAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, SayItReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}

class SayItReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (!EveningReminderManager.isEnabled(context)) return

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        // Create Channel if Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                EveningReminderManager.CHANNEL_ID,
                "Вечернее напоминание",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Мягкое напоминание выговориться и отпустить мысли"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val prefs = context.getSharedPreferences("sayit_prefs", Context.MODE_PRIVATE)
        val langCode = prefs.getString("key_language", AppLanguage.RUSSIAN.code) ?: AppLanguage.RUSSIAN.code

        val contentText = when (langCode) {
            AppLanguage.KYRGYZ.code -> "Бир нерсени коё бергиңиз келеби?"
            AppLanguage.ENGLISH.code -> "Want to let something go?"
            else -> "Хочешь что-то отпустить?"
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("EXTRA_FOCUS_INPUT", true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, EveningReminderManager.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("SayIt")
            .setContentText(contentText)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        try {
            notificationManager.notify(4041, notification)
        } catch (e: Exception) {
            // In case of permission rejection on Android 13+
        }

        // Reschedule for next day
        val time = EveningReminderManager.getTime(context)
        EveningReminderManager.scheduleAlarm(context, time.first, time.second)
    }
}
