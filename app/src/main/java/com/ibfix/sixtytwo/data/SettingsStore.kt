package com.ibfix.sixtytwo.data

import android.content.Context
import android.content.SharedPreferences
import com.ibfix.sixtytwo.domain.AppSettings
import com.ibfix.sixtytwo.domain.DEFAULT_WORK_DAYS
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.DayOfWeek

class SettingsStore private constructor(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val _flow = MutableStateFlow(read())
    val flow: StateFlow<AppSettings> = _flow
    val current: AppSettings get() = _flow.value

    private fun read(): AppSettings {
        val d = AppSettings()
        return AppSettings(
            percent = prefs.getInt("percent", d.percent),
            monthlyHours = prefs.getFloat("monthlyHours", d.monthlyHours.toFloat()).toDouble(),
            workDays = prefs.getString("workDays", null)?.let { s ->
                s.split(",").mapNotNull { it.toIntOrNull()?.let { v -> runCatching { DayOfWeek.of(v) }.getOrNull() } }.toSet()
            } ?: DEFAULT_WORK_DAYS,
            reminderInOn = prefs.getBoolean("reminderInOn", d.reminderInOn),
            reminderInMinutes = prefs.getInt("reminderInMinutes", d.reminderInMinutes),
            reminderOutOn = prefs.getBoolean("reminderOutOn", d.reminderOutOn),
            reminderOutMinutes = prefs.getInt("reminderOutMinutes", d.reminderOutMinutes),
            backupReminderOn = prefs.getBoolean("backupReminderOn", d.backupReminderOn),
            lastBackupMillis = prefs.getLong("lastBackupMillis", -1L).takeIf { it > 0 },
            setupDone = prefs.getBoolean("setupDone", false),
            setupMillis = prefs.getLong("setupMillis", 0L),
            helpHintShown = prefs.getBoolean("helpHintShown", false),
        )
    }

    @Synchronized
    fun update(f: (AppSettings) -> AppSettings): AppSettings {
        val s = f(_flow.value)
        prefs.edit()
            .putInt("percent", s.percent)
            .putFloat("monthlyHours", s.monthlyHours.toFloat())
            .putString("workDays", s.workDays.map { it.value }.sorted().joinToString(","))
            .putBoolean("reminderInOn", s.reminderInOn)
            .putInt("reminderInMinutes", s.reminderInMinutes)
            .putBoolean("reminderOutOn", s.reminderOutOn)
            .putInt("reminderOutMinutes", s.reminderOutMinutes)
            .putBoolean("backupReminderOn", s.backupReminderOn)
            .putLong("lastBackupMillis", s.lastBackupMillis ?: -1L)
            .putBoolean("setupDone", s.setupDone)
            .putLong("setupMillis", s.setupMillis)
            .putBoolean("helpHintShown", s.helpHintShown)
            .commit()
        _flow.value = s
        return s
    }

    companion object {
        @Volatile private var instance: SettingsStore? = null
        fun get(context: Context): SettingsStore = instance ?: synchronized(this) {
            instance ?: SettingsStore(context).also { instance = it }
        }
    }
}
