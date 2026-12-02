package com.ibfix.sixtytwo.notify

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.ibfix.sixtytwo.domain.AppSettings
import com.ibfix.sixtytwo.domain.MissedDays
import com.ibfix.sixtytwo.domain.Schedule
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

object Alarms {
    const val REMIND_IN = "com.ibfix.sixtytwo.REMIND_IN"
    const val REMIND_OUT = "com.ibfix.sixtytwo.REMIND_OUT"
    const val BACKUP = "com.ibfix.sixtytwo.BACKUP"
    const val TICK = "com.ibfix.sixtytwo.TICK"
    const val NOTHING_TODAY = "com.ibfix.sixtytwo.NOTHING_TODAY"
    const val TICK_MS = 5 * 60_000L

    private fun pi(context: Context, action: String, req: Int, create: Boolean = true): PendingIntent? =
        PendingIntent.getBroadcast(
            context, req,
            Intent(context, AlarmReceiver::class.java).setAction(action),
            PendingIntent.FLAG_IMMUTABLE or (if (create) PendingIntent.FLAG_UPDATE_CURRENT else PendingIntent.FLAG_NO_CREATE),
        )

    private fun set(context: Context, action: String, req: Int, at: Long) {
        val am = context.getSystemService(AlarmManager::class.java)
        val p = pi(context, action, req)!!
        val exact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()
        if (exact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
        else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
    }

    private fun cancel(context: Context, action: String, req: Int) {
        val am = context.getSystemService(AlarmManager::class.java)
        pi(context, action, req, create = false)?.let { am.cancel(it); it.cancel() }
    }

    private fun LocalDateTime.millis(zone: ZoneId) = atZone(zone).toInstant().toEpochMilli()

    /** קובע מחדש את כל התזכורות לפי ההגדרות והמצב הנוכחי */
    fun scheduleAll(context: Context, s: AppSettings, hasOpenShift: Boolean, now: Long = System.currentTimeMillis()) {
        val zone = ZoneId.systemDefault()
        // מרווח קטן, כדי שתזכורת שהתעוררה רגע לפני הזמן לא תיקבע שוב לאותה דקה
        val nowLdt = LocalDateTime.ofInstant(Instant.ofEpochMilli(now), zone).plusMinutes(1)

        val inAt = if (s.setupDone && s.reminderInOn) Schedule.nextDaily(nowLdt, s.reminderInMinutes, s.workDays) else null
        if (inAt != null) set(context, REMIND_IN, 1, inAt.millis(zone)) else cancel(context, REMIND_IN, 1)

        val outAt = if (s.setupDone && s.reminderOutOn) Schedule.nextDaily(nowLdt, s.reminderOutMinutes, s.workDays) else null
        if (outAt != null) set(context, REMIND_OUT, 2, outAt.millis(zone)) else cancel(context, REMIND_OUT, 2)

        if (s.setupDone && s.backupReminderOn) {
            val baseMillis = s.lastBackupMillis ?: s.setupMillis.takeIf { it > 0 } ?: now
            val base = Instant.ofEpochMilli(baseMillis).atZone(zone).toLocalDate()
            set(context, BACKUP, 3, Schedule.nextBackupReminder(base, nowLdt).millis(zone))
        } else {
            cancel(context, BACKUP, 3)
        }

        val eveningAt = if (s.setupDone) Schedule.nextDaily(nowLdt, MissedDays.EVENING_MINUTES, s.workDays) else null
        if (eveningAt != null) set(context, NOTHING_TODAY, 5, eveningAt.millis(zone)) else cancel(context, NOTHING_TODAY, 5)

        if (hasOpenShift) set(context, TICK, 4, now + TICK_MS) else cancel(context, TICK, 4)
    }
}
