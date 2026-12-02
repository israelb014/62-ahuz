package com.ibfix.sixtytwo.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek

class MissedDaysTest {
    private val s = AppSettings(setupDone = true)

    @Test fun asksOnlyPastWorkDaysWithoutData() {
        // התקנה ב-1.12 (שלישי), היום 8.12 (שלישי). ימי עבודה: 1,2,3,6,7. שישי-שבת לא נשאלים.
        val shifts = listOf(shift(dec(2), 8, 0, 13, 0))
        val marks = mapOf(dec(3) to DayType.SICK)
        val l = MissedDays.pending(dec(8), dec(1), s, shifts, marks, limit = 10)
        assertEquals(listOf(dec(1), dec(6), dec(7)), l)
    }

    @Test fun oldestFirstAndAtMostThree() {
        val l = MissedDays.pending(dec(20), dec(1), s, emptyList(), emptyMap())
        assertEquals(listOf(dec(1), dec(2), dec(3)), l)
        assertEquals(3, MissedDays.MAX_PER_OPEN)
    }

    @Test fun neverBeforeInstallDate() {
        val l = MissedDays.pending(dec(10), dec(7), s, emptyList(), emptyMap())
        assertEquals(listOf(dec(7), dec(8), dec(9)), l)
        // הותקנה היום - אין על מה לשאול
        assertEquals(emptyList<java.time.LocalDate>(), MissedDays.pending(dec(10), dec(10), s, emptyList(), emptyMap()))
    }

    @Test fun todayIsNeverInPending() {
        val l = MissedDays.pending(dec(2), dec(1), s, emptyList(), emptyMap(), limit = 10)
        assertEquals(listOf(dec(1)), l)
    }

    @Test fun followsWorkDaysFromSettings() {
        val sunOnly = s.copy(workDays = setOf(DayOfWeek.SUNDAY))
        assertEquals(listOf(dec(6), dec(13)), MissedDays.pending(dec(15), dec(1), sunOnly, emptyList(), emptyMap()))
        assertEquals(emptyList<java.time.LocalDate>(), MissedDays.pending(dec(15), dec(1), s.copy(workDays = emptySet()), emptyList(), emptyMap()))
    }

    @Test fun workMarkWithoutShiftsStillAsked() {
        val l = MissedDays.pending(dec(2), dec(1), s, emptyList(), mapOf(dec(1) to DayType.WORK))
        assertEquals(listOf(dec(1)), l)
    }

    @Test fun nothingToday() {
        assertTrue(MissedDays.nothingToday(dec(2), s, emptyList(), emptyMap()))
        assertFalse(MissedDays.nothingToday(dec(2), s, listOf(shift(dec(2), 8, 0, null)), emptyMap()))
        assertFalse(MissedDays.nothingToday(dec(2), s, emptyList(), mapOf(dec(2) to DayType.VACATION)))
        assertFalse(MissedDays.nothingToday(dec(5), s, emptyList(), emptyMap())) // שבת
    }
}
