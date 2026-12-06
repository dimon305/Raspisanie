package ru.myschedule.timetable.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.glance.appwidget.updateAll
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

object WidgetUpdater {

    const val ACTION_AUTO_UPDATE = "ru.myschedule.timetable.AUTO_UPDATE"

    private const val REQUEST_CODE = 42
    private val WINDOW_START: LocalTime = LocalTime.of(6, 0)
    private val WINDOW_END: LocalTime = LocalTime.of(17, 30)

    fun nextTriggerMillis(now: ZonedDateTime): Long {
        val time = now.toLocalTime()
        val inWindow = !time.isBefore(WINDOW_START) && time.isBefore(WINDOW_END)
        return when {
            inWindow -> now.plusMinutes(1).truncatedTo(ChronoUnit.MINUTES).toInstant().toEpochMilli()
            time.isBefore(WINDOW_START) ->
                now.toLocalDate().atTime(WINDOW_START).atZone(now.zone).toInstant().toEpochMilli()
            else ->
                now.toLocalDate().plusDays(1).atTime(WINDOW_START).atZone(now.zone).toInstant().toEpochMilli()
        }
    }

    private fun pendingIntent(context: Context): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            Intent(context, TimetableWidgetReceiver::class.java).setAction(ACTION_AUTO_UPDATE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    fun scheduleNext(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val triggerAtMillis = nextTriggerMillis(ZonedDateTime.now())
        val operation = pendingIntent(context)
        val exactAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        if (exactAllowed) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, operation)
        } else {
            alarmManager.setWindow(AlarmManager.RTC_WAKEUP, triggerAtMillis, 60_000L, operation)
        }
    }

    fun cancel(context: Context) {
        context.getSystemService(AlarmManager::class.java)?.cancel(pendingIntent(context))
    }

    suspend fun refresh(context: Context) {
        TimetableWidget().updateAll(context)
        scheduleNext(context)
    }
}
