package com.ibfix.sixtytwo.domain

import java.time.LocalDate

/** ימי עבודה שעברו ולא נרשם בהם כלום - האפליקציה שואלת עליהם */
object MissedDays {
    const val MAX_PER_OPEN = 3
    const val EVENING_MINUTES = 20 * 60

    private fun recorded(date: LocalDate, shifts: List<Shift>, marks: Map<LocalDate, DayType>): Boolean =
        shifts.any { it.date == date } || (marks[date] ?: DayType.WORK) != DayType.WORK

    /** ימי עבודה מיום ההתקנה ועד אתמול שלא נרשם בהם כלום, מהישן לחדש, לכל היותר limit */
    fun pending(
        today: LocalDate,
        installDate: LocalDate,
        settings: AppSettings,
        shifts: List<Shift>,
        marks: Map<LocalDate, DayType>,
        limit: Int = MAX_PER_OPEN,
    ): List<LocalDate> {
        if (settings.workDays.isEmpty() || limit <= 0) return emptyList()
        val out = mutableListOf<LocalDate>()
        var d = installDate
        while (d.isBefore(today) && out.size < limit) {
            if (d.dayOfWeek in settings.workDays && !recorded(d, shifts, marks)) out += d
            d = d.plusDays(1)
        }
        return out
    }

    /** האם היום הוא יום עבודה שעוד לא נרשם בו כלום (להתראה של 20:00) */
    fun nothingToday(today: LocalDate, settings: AppSettings, shifts: List<Shift>, marks: Map<LocalDate, DayType>): Boolean =
        today.dayOfWeek in settings.workDays && !recorded(today, shifts, marks)

    fun isUnrecorded(date: LocalDate, shifts: List<Shift>, marks: Map<LocalDate, DayType>): Boolean =
        !recorded(date, shifts, marks)
}
