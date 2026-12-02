package com.ibfix.sixtytwo.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.YearMonth

class CalcTest {
    private val s = AppSettings(setupDone = true)

    @Test fun workDaysInMonth_sundayToThursday() {
        assertEquals(23, Calc.workDaysInMonth(DEC, s))                 // דצמבר 2026
        assertEquals(20, Calc.workDaysInMonth(YearMonth.of(2026, 2), s)) // פברואר 2026 מתחיל ביום ראשון
    }

    @Test fun workDaysInMonth_customDays() {
        val three = s.copy(workDays = setOf(DayOfWeek.SUNDAY, DayOfWeek.TUESDAY, DayOfWeek.THURSDAY))
        assertEquals(14, Calc.workDaysInMonth(DEC, three))
    }

    @Test fun dailyTarget_isStandardDividedByWorkDays() {
        assertEquals(113 * HOUR_MS / 23, Calc.dailyTargetMillis(DEC, s))
        assertEquals(0L, Calc.dailyTargetMillis(DEC, s.copy(workDays = emptySet())))
    }

    @Test fun dailyTarget_followsMonthlyHours() {
        assertEquals(100 * HOUR_MS / 20, Calc.dailyTargetMillis(YearMonth.of(2026, 2), s.copy(monthlyHours = 100.0)))
    }

    @Test fun dayPercent_canPass100() {
        val target = Calc.dailyTargetMillis(DEC, s)
        val half = Shift(1, dec(2), at(dec(2), 8), at(dec(2), 8) + target / 2)
        val d1 = Calc.daySummary(dec(2), listOf(half), DayType.WORK, s, dec(10), 0)
        assertEquals(50.0, d1.percent, 0.01)
        val double = Shift(1, dec(2), at(dec(2), 8), at(dec(2), 8) + target * 2)
        val d2 = Calc.daySummary(dec(2), listOf(double), DayType.WORK, s, dec(10), 0)
        assertEquals(200.0, d2.percent, 0.01)
    }

    @Test fun multipleShifts_sumToSameDay() {
        val shifts = listOf(shift(dec(2), 8, 0, 10, 0), shift(dec(2), 14, 0, 15, 30))
        assertEquals(3 * HOUR_MS + 30 * MINUTE_MS, Calc.workedMillis(shifts, dec(2), 0))
        val d = Calc.daySummary(dec(2), shifts, DayType.WORK, s, dec(10), 0)
        assertEquals(at(dec(2), 8), d.firstIn)
        assertEquals(at(dec(2), 15, 30), d.lastOut)
    }

    @Test fun openShift_countsUntilNow() {
        val open = shift(dec(2), 8, 0, null)
        val now = at(dec(2), 11, 17)
        assertEquals(3 * HOUR_MS + 17 * MINUTE_MS, Calc.workedMillis(listOf(open), dec(2), now))
    }

    @Test fun vacationSickHoliday_countAsFullDay() {
        val target = Calc.dailyTargetMillis(DEC, s)
        for (t in listOf(DayType.VACATION, DayType.SICK, DayType.HOLIDAY)) {
            val d = Calc.daySummary(dec(3), emptyList(), t, s, dec(10), 0)
            assertEquals(100.0, d.percent, 0.001)
            assertEquals(target, d.creditedMillis)
            assertFalse(d.missed)
        }
    }

    @Test fun pastWorkDayWithoutData_isMissedZero() {
        val d = Calc.daySummary(dec(3), emptyList(), DayType.WORK, s, dec(10), 0)
        assertTrue(d.missed)
        assertEquals(0.0, d.percent, 0.0)
        // שבת שעברה אינה "פספוס"
        assertFalse(Calc.daySummary(dec(5), emptyList(), DayType.WORK, s, dec(10), 0).missed)
        // היום עצמו עוד לא פספוס
        assertFalse(Calc.daySummary(dec(10), emptyList(), DayType.WORK, s, dec(10), 0).missed)
    }

    @Test fun monthPercent_isAccumulatedOverStandard() {
        val shifts = listOf(shift(dec(1), 8, 0, 13, 0), shift(dec(2), 8, 0, 14, 0))
        val m = Calc.monthSummary(DEC, shifts, mapOf(dec(3) to DayType.VACATION), s, dec(3), at(dec(3), 20))
        val target = 113 * HOUR_MS / 23
        assertEquals(11 * HOUR_MS + target, m.accumulatedMillis)
        assertEquals((11 * HOUR_MS + target) * 100.0 / (113 * HOUR_MS), m.percent, 0.0001)
    }

    @Test fun balance_sumsDifferencesOfPastWorkDays() {
        val target = 113 * HOUR_MS / 23
        // 1.12: יעד + שעה. 2.12: לא נרשם. 3.12 (היום): משמרת פתוחה - לא נכנסת ליתרה
        val shifts = listOf(
            Shift(1, dec(1), at(dec(1), 8), at(dec(1), 8) + target + HOUR_MS),
            shift(dec(3), 8, 0, null),
        )
        val m = Calc.monthSummary(DEC, shifts, emptyMap(), s, dec(3), at(dec(3), 10))
        assertEquals(HOUR_MS - target, m.balanceMillis)
        assertEquals((HOUR_MS - target) * 100.0 / (113 * HOUR_MS), m.balancePercent, 0.0001)
    }

    @Test fun balance_includesTodayOnceClosed_andWeekendWork() {
        val target = 113 * HOUR_MS / 23
        val shifts = listOf(
            Shift(1, dec(1), at(dec(1), 8), at(dec(1), 8) + target),   // בדיוק היעד
            shift(dec(5), 9, 0, 11, 0),                                 // שבת: +2 שעות
            Shift(2, dec(6), at(dec(6), 8), at(dec(6), 8) + target / 2), // היום, סגור: חצי
        )
        val marks = mapOf(dec(2) to DayType.SICK, dec(3) to DayType.HOLIDAY, dec(4) to DayType.VACATION)
        val m = Calc.monthSummary(DEC, shifts, marks, s, dec(6), at(dec(6), 20))
        assertEquals(2 * HOUR_MS + target / 2 - target, m.balanceMillis)
    }

    @Test fun futureDays_notInAccumulated() {
        val m = Calc.monthSummary(DEC, emptyList(), mapOf(dec(20) to DayType.VACATION), s, dec(3), at(dec(3), 9))
        assertEquals(0L, m.accumulatedMillis)
        assertTrue(m.days.first { it.date == dec(20) }.future)
    }

    @Test fun forgottenShift_isOpenFromBeforeToday() {
        val open = shift(dec(2), 8, 0, null, id = 7)
        assertEquals(7L, Calc.forgottenShift(listOf(open), dec(3))?.id)
        assertNull(Calc.forgottenShift(listOf(open), dec(2)))
        assertNull(Calc.forgottenShift(listOf(shift(dec(2), 8, 0, 12)), dec(3)))
    }

    @Test fun displayPercent_floors() {
        assertEquals(99, Calc.displayPercent(99.99))
        assertEquals(100, Calc.displayPercent(100.0))
        assertEquals(0, Calc.displayPercent(0.0))
    }

    @Test fun monthsWithData_newestFirstAndIncludesCurrent() {
        val l = Calc.monthsWithData(listOf(shift(dec(2), 8, 0, 9)), mapOf(java.time.LocalDate.of(2026, 10, 4) to DayType.SICK), java.time.LocalDate.of(2027, 1, 5))
        assertEquals(listOf(YearMonth.of(2027, 1), DEC, YearMonth.of(2026, 10)), l)
    }
}
