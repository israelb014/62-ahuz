package com.ibfix.sixtytwo.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ibfix.sixtytwo.Sync
import com.ibfix.sixtytwo.data.Repo
import com.ibfix.sixtytwo.domain.MissedDays
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate

private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

fun BroadcastReceiver.async(block: suspend () -> Unit) {
    val pending = goAsync()
    scope.launch {
        try {
            block()
        } finally {
            pending.finish()
        }
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = async {
        val repo = Repo.get(context)
        val s = repo.settings.current
        val today = LocalDate.now()
        val todays = repo.allShifts().filter { it.date == today }
        val isWorkDay = today.dayOfWeek in s.workDays && repo.allMarks()[today].let { it == null || it.name == "WORK" }
        when (intent.action) {
            Alarms.REMIND_IN -> if (s.reminderInOn && isWorkDay && todays.isEmpty()) {
                Notifier.remind(context, Notifier.ID_REMIND_IN, "בוקר טוב", "לא לשכוח לסמן כניסה")
            }
            Alarms.REMIND_OUT -> if (s.reminderOutOn && todays.any { it.end == null }) {
                Notifier.remind(context, Notifier.ID_REMIND_OUT, "עדיין במשמרת", "לא לשכוח לסמן יציאה")
            }
            Alarms.NOTHING_TODAY -> if (MissedDays.nothingToday(today, s, repo.allShifts(), repo.allMarks())) {
                Notifier.nothingToday(context)
            }
            Alarms.BACKUP -> if (s.backupReminderOn) Notifier.backup(context)
        }
        Sync.refresh(context)
    }
}

class ActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = async {
        if (intent.action == ACTION_CLOCK_OUT) {
            Repo.get(context).clockOut(System.currentTimeMillis())
            Sync.refresh(context)
        }
    }

    companion object {
        const val ACTION_CLOCK_OUT = "com.ibfix.sixtytwo.CLOCK_OUT"
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = async {
        Notifier.createChannels(context)
        Sync.refresh(context)
    }
}
