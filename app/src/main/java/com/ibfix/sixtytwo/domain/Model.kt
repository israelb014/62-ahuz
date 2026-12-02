package com.ibfix.sixtytwo.domain

import java.time.DayOfWeek
import java.time.LocalDate

enum class DayType(val label: String) {
    WORK("עבודה"), VACATION("חופשה"), SICK("מחלה"), HOLIDAY("חג");

    companion object {
        fun parse(s: String?): DayType = entries.firstOrNull { it.name == s } ?: WORK
    }
}

/** משמרת: כניסה ויציאה. date הוא היום המקומי של הכניסה. end == null כשהמשמרת פתוחה. */
data class Shift(
    val id: Long,
    val date: LocalDate,
    val start: Long,
    val end: Long?,
)

val DEFAULT_WORK_DAYS: Set<DayOfWeek> = setOf(
    DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY,
)

data class AppSettings(
    val percent: Int = 62,
    val monthlyHours: Double = 113.0,
    val workDays: Set<DayOfWeek> = DEFAULT_WORK_DAYS,
    val reminderInOn: Boolean = false,
    val reminderInMinutes: Int = 8 * 60,
    val reminderOutOn: Boolean = false,
    val reminderOutMinutes: Int = 14 * 60,
    val backupReminderOn: Boolean = true,
    val lastBackupMillis: Long? = null,
    val setupDone: Boolean = false,
    val setupMillis: Long = 0L,
    /** הבועה "לא בטוחה מה לעשות?" כבר הוצגה */
    val helpHintShown: Boolean = false,
)

data class DaySummary(
    val date: LocalDate,
    val type: DayType,
    val isWorkDay: Boolean,
    /** זמן שנרשם בפועל (כולל משמרת פתוחה עד עכשיו) */
    val workedMillis: Long,
    /** מה שנזקף לחודש: זמן העבודה, או יעד מלא ביום חופשה/מחלה/חג */
    val creditedMillis: Long,
    /** היעד של היום: היעד היומי בימי עבודה, 0 בימים אחרים */
    val targetMillis: Long,
    val percent: Double,
    val firstIn: Long?,
    val lastOut: Long?,
    val open: Boolean,
    /** יום עבודה שעבר ולא נרשם בו כלום */
    val missed: Boolean,
    val future: Boolean,
    val shifts: List<Shift>,
) {
    val hasData: Boolean get() = shifts.isNotEmpty() || type != DayType.WORK
}

data class MonthSummary(
    val year: Int,
    val month: Int,
    val days: List<DaySummary>,
    val workDays: Int,
    val dailyTargetMillis: Long,
    val standardMillis: Long,
    val accumulatedMillis: Long,
    val percent: Double,
    val balanceMillis: Long,
    /** היתרה כאחוז מהתקן החודשי */
    val balancePercent: Double,
)
