package com.ibfix.sixtytwo.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.DayOfWeek
import java.time.LocalDate

@Serializable
data class BackupSettings(
    val percent: Int,
    val monthlyHours: Double,
    val workDays: List<Int>,
    val reminderInOn: Boolean,
    val reminderInMinutes: Int,
    val reminderOutOn: Boolean,
    val reminderOutMinutes: Int,
    val backupReminderOn: Boolean,
)

@Serializable
data class BackupShift(val date: String, val start: Long, val end: Long? = null)

@Serializable
data class BackupDay(val date: String, val type: String)

@Serializable
data class BackupFile(
    val app: String = APP_ID,
    val format: Int = 1,
    val exportedAt: Long,
    val settings: BackupSettings,
    val shifts: List<BackupShift>,
    val days: List<BackupDay>,
) {
    companion object {
        const val APP_ID = "62-ahuz"
    }
}

class BackupException(msg: String) : Exception(msg)

object Backup {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true; encodeDefaults = true }

    fun fileName(date: LocalDate): String = "62-ahuz-backup-$date.json"

    fun encode(settings: AppSettings, shifts: List<Shift>, marks: Map<LocalDate, DayType>, now: Long): String =
        json.encodeToString(
            BackupFile.serializer(),
            BackupFile(
                exportedAt = now,
                settings = BackupSettings(
                    percent = settings.percent,
                    monthlyHours = settings.monthlyHours,
                    workDays = settings.workDays.map { it.value }.sorted(),
                    reminderInOn = settings.reminderInOn,
                    reminderInMinutes = settings.reminderInMinutes,
                    reminderOutOn = settings.reminderOutOn,
                    reminderOutMinutes = settings.reminderOutMinutes,
                    backupReminderOn = settings.backupReminderOn,
                ),
                shifts = shifts.sortedBy { it.start }.map { BackupShift(it.date.toString(), it.start, it.end) },
                days = marks.entries.sortedBy { it.key }.filter { it.value != DayType.WORK }
                    .map { BackupDay(it.key.toString(), it.value.name) },
            ),
        )

    data class Restored(
        val settings: (AppSettings) -> AppSettings,
        val shifts: List<Shift>,
        val marks: Map<LocalDate, DayType>,
    )

    fun decode(text: String): Restored {
        val f = try {
            json.decodeFromString(BackupFile.serializer(), text)
        } catch (e: Exception) {
            throw BackupException("הקובץ אינו גיבוי תקין")
        }
        if (f.app != BackupFile.APP_ID) throw BackupException("הקובץ אינו גיבוי של 62 אחוז")
        val shifts = try {
            f.shifts.map { Shift(0, LocalDate.parse(it.date), it.start, it.end) }
        } catch (e: Exception) {
            throw BackupException("הקובץ פגום")
        }
        val marks = f.days.mapNotNull { d ->
            runCatching { LocalDate.parse(d.date) to DayType.parse(d.type) }.getOrNull()
        }.toMap()
        val s = f.settings
        return Restored(
            settings = { cur ->
                cur.copy(
                    percent = s.percent,
                    monthlyHours = s.monthlyHours,
                    workDays = s.workDays.mapNotNull { v -> runCatching { DayOfWeek.of(v) }.getOrNull() }.toSet(),
                    reminderInOn = s.reminderInOn,
                    reminderInMinutes = s.reminderInMinutes,
                    reminderOutOn = s.reminderOutOn,
                    reminderOutMinutes = s.reminderOutMinutes,
                    backupReminderOn = s.backupReminderOn,
                    setupDone = true,
                )
            },
            shifts = shifts,
            marks = marks,
        )
    }
}
