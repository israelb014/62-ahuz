package com.ibfix.sixtytwo.domain

import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.floor
import kotlin.math.roundToLong

const val HOUR_MS = 3_600_000L
const val MINUTE_MS = 60_000L

object Calc {

    fun workDaysInMonth(ym: YearMonth, settings: AppSettings): Int =
        (1..ym.lengthOfMonth()).count { ym.atDay(it).dayOfWeek in settings.workDays }

    fun standardMillis(settings: AppSettings): Long = (settings.monthlyHours * HOUR_MS).roundToLong()

    /** יעד יומי = התקן החודשי חלקי מספר ימי העבודה בחודש הלוח */
    fun dailyTargetMillis(ym: YearMonth, settings: AppSettings): Long {
        val n = workDaysInMonth(ym, settings)
        return if (n == 0) 0L else standardMillis(settings) / n
    }

    fun percent(part: Long, whole: Long): Double = if (whole <= 0L) 0.0 else part * 100.0 / whole

    /** אחוז להצגה: מעוגל כלפי מטה, כדי ש-100% יופיע רק כשבאמת הושלם */
    fun displayPercent(p: Double): Int = floor(p + 1e-9).toInt()

    fun shiftMillis(s: Shift, now: Long): Long = ((s.end ?: now) - s.start).coerceAtLeast(0L)

    fun workedMillis(shifts: List<Shift>, date: LocalDate, now: Long): Long =
        shifts.filter { it.date == date }.sumOf { shiftMillis(it, now) }

    /** משמרת שנשארה פתוחה אחרי חצות = שכחה לצאת */
    fun forgottenShift(shifts: List<Shift>, today: LocalDate): Shift? =
        shifts.filter { it.end == null && it.date.isBefore(today) }.minByOrNull { it.start }

    fun openShift(shifts: List<Shift>): Shift? = shifts.filter { it.end == null }.maxByOrNull { it.start }

    fun daySummary(
        date: LocalDate,
        shifts: List<Shift>,
        type: DayType,
        settings: AppSettings,
        today: LocalDate,
        now: Long,
    ): DaySummary {
        val ym = YearMonth.from(date)
        val daily = dailyTargetMillis(ym, settings)
        val isWorkDay = date.dayOfWeek in settings.workDays
        val dayShifts = shifts.filter { it.date == date }.sortedBy { it.start }
        val worked = dayShifts.sumOf { shiftMillis(it, now) }
        val target = if (isWorkDay) daily else 0L
        val credited = if (type != DayType.WORK) maxOf(worked, target) else worked
        val pct = when {
            type != DayType.WORK && isWorkDay -> percent(credited, daily)
            type != DayType.WORK -> if (worked > 0) percent(worked, daily) else 100.0
            else -> percent(worked, daily)
        }
        val future = date.isAfter(today)
        return DaySummary(
            date = date,
            type = type,
            isWorkDay = isWorkDay,
            workedMillis = worked,
            creditedMillis = credited,
            targetMillis = target,
            percent = pct,
            firstIn = dayShifts.firstOrNull()?.start,
            lastOut = dayShifts.lastOrNull()?.end,
            open = dayShifts.any { it.end == null },
            missed = isWorkDay && type == DayType.WORK && dayShifts.isEmpty() && date.isBefore(today),
            future = future,
            shifts = dayShifts,
        )
    }

    fun monthSummary(
        ym: YearMonth,
        shifts: List<Shift>,
        marks: Map<LocalDate, DayType>,
        settings: AppSettings,
        today: LocalDate,
        now: Long,
    ): MonthSummary {
        val days = (1..ym.lengthOfMonth()).map { d ->
            val date = ym.atDay(d)
            daySummary(date, shifts, marks[date] ?: DayType.WORK, settings, today, now)
        }
        val standard = standardMillis(settings)
        val accumulated = days.filter { !it.future }.sumOf { it.creditedMillis }
        // יתרה: רק ימים שהסתיימו. היום נכלל רק אם יש בו נתונים ואין משמרת פתוחה.
        val balance = days.filter { d ->
            when {
                d.date.isBefore(today) -> d.isWorkDay || d.hasData
                d.date == today -> d.hasData && !d.open
                else -> false
            }
        }.sumOf { it.creditedMillis - it.targetMillis }
        return MonthSummary(
            year = ym.year,
            month = ym.monthValue,
            days = days,
            workDays = workDaysInMonth(ym, settings),
            dailyTargetMillis = dailyTargetMillis(ym, settings),
            standardMillis = standard,
            accumulatedMillis = accumulated,
            percent = percent(accumulated, standard),
            balanceMillis = balance,
            balancePercent = percent(balance, standard),
        )
    }

    /** החודשים שיש בהם נתונים, מהחדש לישן. החודש הנוכחי תמיד נכלל. */
    fun monthsWithData(shifts: List<Shift>, marks: Map<LocalDate, DayType>, today: LocalDate): List<YearMonth> =
        (shifts.map { YearMonth.from(it.date) } + marks.keys.map { YearMonth.from(it) } + YearMonth.from(today))
            .distinct().sortedDescending()
}
