package com.ibfix.sixtytwo.domain

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import kotlin.math.abs

object He {
    private val DAYS = listOf("ראשון", "שני", "שלישי", "רביעי", "חמישי", "שישי", "שבת")
    private val LETTERS = listOf("א", "ב", "ג", "ד", "ה", "ו", "ש")
    private val MONTHS = listOf(
        "ינואר", "פברואר", "מרץ", "אפריל", "מאי", "יוני",
        "יולי", "אוגוסט", "ספטמבר", "אוקטובר", "נובמבר", "דצמבר",
    )

    /** ראשון = 0 ... שבת = 6 */
    fun index(d: DayOfWeek): Int = d.value % 7

    /** ימי השבוע לפי הסדר הישראלי, מראשון עד שבת */
    val WEEK: List<DayOfWeek> = listOf(
        DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY,
    )

    fun dayName(d: DayOfWeek): String = DAYS[index(d)]
    fun dayLetter(d: DayOfWeek): String = LETTERS[index(d)]
    fun monthName(m: Int): String = MONTHS[m - 1]

    /** "יום רביעי, 2 בדצמבר" */
    fun fullDate(d: LocalDate): String = "יום ${dayName(d.dayOfWeek)}, ${d.dayOfMonth} ב${monthName(d.monthValue)}"

    /** "רביעי 2.12" */
    fun shortDate(d: LocalDate): String = "${dayName(d.dayOfWeek)} ${d.dayOfMonth}.${d.monthValue}"

    fun monthTitle(ym: YearMonth): String = "${monthName(ym.monthValue)} ${ym.year}"

    /** משך כ-"3:17" */
    fun hm(millis: Long): String {
        val totalMin = abs(millis) / MINUTE_MS
        return "${totalMin / 60}:${(totalMin % 60).toString().padStart(2, '0')}"
    }

    /** שעות עשרוניות כ-"80" או "80.5" */
    fun hours(millis: Long): String {
        val h = Math.round(millis / 360_000.0) / 10.0
        return if (h == Math.floor(h)) h.toLong().toString() else h.toString()
    }

    fun clock(millis: Long, zone: ZoneId = ZoneId.systemDefault()): String {
        val t = Instant.ofEpochMilli(millis).atZone(zone).toLocalTime()
        return "${t.hour.toString().padStart(2, '0')}:${t.minute.toString().padStart(2, '0')}"
    }

    fun clockMinutes(minutes: Int): String =
        "${(minutes / 60).toString().padStart(2, '0')}:${(minutes % 60).toString().padStart(2, '0')}"

    fun signedPercent(p: Double): String {
        val v = Calc.displayPercent(abs(p) * 10) / 10.0
        val s = if (v == Math.floor(v)) v.toLong().toString() else v.toString()
        return when {
            v == 0.0 -> "0"
            p > 0 -> "+$s"
            else -> "-$s"
        }
    }

    fun daysAgo(days: Long): String = when {
        days <= 0L -> "היום"
        days == 1L -> "אתמול"
        days == 2L -> "לפני יומיים"
        else -> "לפני $days ימים"
    }
}
