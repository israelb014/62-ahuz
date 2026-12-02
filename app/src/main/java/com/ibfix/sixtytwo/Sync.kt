package com.ibfix.sixtytwo

import android.content.Context
import com.ibfix.sixtytwo.data.Repo
import com.ibfix.sixtytwo.notify.Alarms
import com.ibfix.sixtytwo.notify.Notifier
import com.ibfix.sixtytwo.widget.ShiftWidget
import androidx.glance.appwidget.updateAll
import java.time.LocalDate

/** אחרי כל שינוי: מעדכן את ההתראה הקבועה, את התזכורות ואת הווידג'ט */
object Sync {
    suspend fun refresh(context: Context) {
        val app = context.applicationContext
        val repo = Repo.get(app)
        val shifts = repo.allShifts()
        val now = System.currentTimeMillis()
        val today = LocalDate.now()
        val s = repo.settings.current
        runCatching { Notifier.showShift(app, s, shifts, now, today) }
        runCatching { Alarms.scheduleAll(app, s, shifts.any { it.end == null && it.date == today }, now) }
        runCatching { ShiftWidget().updateAll(app) }
    }
}
