package com.example.campusconnect

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.text.SimpleDateFormat
import java.util.Locale


// Schedules event reminder broadcasts
object EventReminderScheduler {

    // Calculates the reminder time 30 minutes before the event
    fun getReminderTime(event: RSOEvent): Long? {
        val formatter = SimpleDateFormat(
            "MMMM d yyyy h:mm a",
            Locale.US
        )

        formatter.isLenient = false

        return try {
            val eventDate = formatter.parse(
                "${event.date.replace(",", "")} ${event.time}"
            )

            eventDate?.let {
                it.time - (30 * 60 * 1000L)
            }
        } catch (e: Exception) {
            null
        }
    }

    fun scheduleReminder(
        context: Context,
        event: RSOEvent,
        triggerTime: Long
    ) {
        val intent = Intent(
            context,
            EventReminderReceiver::class.java
        )

        // Passes event information to the receiver
        intent.putExtra("eventName", event.name)
        intent.putExtra("eventLocation", event.location)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            event.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        // Schedules the reminder through Android
        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE)
                    as AlarmManager

        alarmManager.set(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )
    }
}