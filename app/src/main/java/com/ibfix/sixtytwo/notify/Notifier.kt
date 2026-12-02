package com.ibfix.sixtytwo.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ibfix.sixtytwo.MainActivity
import com.ibfix.sixtytwo.R
import com.ibfix.sixtytwo.domain.AppSettings
import com.ibfix.sixtytwo.domain.Calc
import com.ibfix.sixtytwo.domain.He
import com.ibfix.sixtytwo.domain.Shift
import java.time.LocalDate
import java.time.YearMonth

object Notifier {
    const val CH_SHIFT = "shift"
    const val CH_REMIND = "reminders"
    const val CH_BACKUP = "backup"
    const val ID_SHIFT = 1
    const val ID_REMIND_IN = 2
    const val ID_REMIND_OUT = 3
    const val ID_BACKUP = 4

    const val EXTRA_OPEN = "open"
    const val OPEN_BACKUP = "backup"
    const val OPEN_TODAY = "today"
    const val ID_NOTHING_TODAY = 5

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CH_SHIFT, "משמרת פעילה", NotificationManager.IMPORTANCE_LOW).apply {
                description = "האחוז של היום בזמן משמרת"
                setShowBadge(false)
            },
        )
        nm.createNotificationChannel(
            NotificationChannel(CH_REMIND, "תזכורות כניסה ויציאה", NotificationManager.IMPORTANCE_HIGH),
        )
        nm.createNotificationChannel(
            NotificationChannel(CH_BACKUP, "תזכורת גיבוי", NotificationManager.IMPORTANCE_DEFAULT),
        )
    }

    private fun canPost(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun openApp(context: Context, req: Int, open: String? = null): PendingIntent {
        val i = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (open != null) putExtra(EXTRA_OPEN, open)
        }
        return PendingIntent.getActivity(context, req, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun base(context: Context, channel: String) = NotificationCompat.Builder(context, channel)
        .setSmallIcon(R.drawable.ic_stat_percent)
        .setColor(0xFFFFC857.toInt())

    @Suppress("MissingPermission")
    fun showShift(context: Context, settings: AppSettings, shifts: List<Shift>, now: Long, today: LocalDate) {
        val nm = NotificationManagerCompat.from(context)
        val open = shifts.firstOrNull { it.end == null && it.date == today }
        if (open == null || !canPost(context)) {
            nm.cancel(ID_SHIFT)
            return
        }
        val target = Calc.dailyTargetMillis(YearMonth.from(today), settings)
        val worked = Calc.workedMillis(shifts, today, now)
        val pct = Calc.displayPercent(Calc.percent(worked, target))
        val outIntent = PendingIntent.getBroadcast(
            context, 10,
            Intent(context, ActionReceiver::class.java).setAction(ActionReceiver.ACTION_CLOCK_OUT),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val n = base(context, CH_SHIFT)
            .setContentTitle("$pct% מהיום")
            .setContentText("${He.hm(worked)} מתוך ${He.hm(target)} · נכנסת ב-${He.clock(open.start)}")
            .setProgress(100, pct.coerceIn(0, 100), false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(false)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setContentIntent(openApp(context, 11))
            .addAction(R.drawable.ic_stat_out, "יצאתי", outIntent)
            .build()
        nm.notify(ID_SHIFT, n)
    }

    @Suppress("MissingPermission")
    fun remind(context: Context, id: Int, title: String, text: String) {
        if (!canPost(context)) return
        val n = base(context, CH_REMIND)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openApp(context, 20 + id))
            .build()
        NotificationManagerCompat.from(context).notify(id, n)
    }

    @Suppress("MissingPermission")
    fun backup(context: Context) {
        if (!canPost(context)) return
        val n = base(context, CH_BACKUP)
            .setContentTitle("הגיע הזמן לגבות את 62 אחוז")
            .setContentText("לחיצה אחת ושומרים את כל הנתונים")
            .setAutoCancel(true)
            .setContentIntent(openApp(context, 30, OPEN_BACKUP))
            .build()
        NotificationManagerCompat.from(context).notify(ID_BACKUP, n)
    }

    @Suppress("MissingPermission")
    fun nothingToday(context: Context) {
        if (!canPost(context)) return
        val n = base(context, CH_REMIND)
            .setContentTitle("לא נרשם כלום היום. מה היה?")
            .setContentText("לחיצה אחת ומסמנים")
            .setAutoCancel(true)
            .setContentIntent(openApp(context, 40, OPEN_TODAY))
            .build()
        NotificationManagerCompat.from(context).notify(ID_NOTHING_TODAY, n)
    }

    fun cancel(context: Context, id: Int) = NotificationManagerCompat.from(context).cancel(id)
}
