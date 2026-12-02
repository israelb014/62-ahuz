package com.ibfix.sixtytwo.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ScheduleTest {
    @Test fun shabbat_movesToFridayNoon() {
        assertEquals(dec(4).atTime(12, 0), Schedule.avoidShabbat(dec(4).atTime(20, 0)))  // שישי 20:00
        assertEquals(dec(4).atTime(12, 0), Schedule.avoidShabbat(dec(5).atTime(20, 0)))  // שבת 20:00
        assertEquals(dec(4).atTime(14, 0), Schedule.avoidShabbat(dec(4).atTime(14, 0)))  // שישי לפני 15:00
        assertEquals(dec(5).atTime(21, 30), Schedule.avoidShabbat(dec(5).atTime(21, 30))) // מוצאי שבת
        assertEquals(dec(3).atTime(20, 0), Schedule.avoidShabbat(dec(3).atTime(20, 0)))  // חמישי
    }

    @Test fun backup_everyThreeDaysAt20() {
        assertEquals(dec(9).atTime(20, 0), Schedule.nextBackupReminder(dec(6), dec(6).atTime(10, 0)))
        assertEquals(dec(12).atTime(12, 0).minusDays(1), Schedule.nextBackupReminder(dec(8), dec(8).atTime(10, 0))) // 11.12 שישי -> 12:00
    }

    @Test fun backup_skipsShabbat() {
        // בסיס ברביעי 2.12 -> שבת 5.12 -> מוקדם לשישי 4.12 12:00
        assertEquals(dec(4).atTime(12, 0), Schedule.nextBackupReminder(dec(2), dec(2).atTime(9, 0)))
    }

    @Test fun backup_continuesAfterMissed() {
        // הגיבוי האחרון ב-1.12, עכשיו 10.12 בצהריים -> 10.12 20:00
        assertEquals(dec(10).atTime(20, 0), Schedule.nextBackupReminder(dec(1), dec(10).atTime(12, 0)))
        // אחרי ש-10.12 20:00 עבר -> 13.12
        assertEquals(dec(13).atTime(20, 0), Schedule.nextBackupReminder(dec(1), dec(10).atTime(20, 30)))
    }

    @Test fun backup_resetsWithNewBackup() {
        assertEquals(dec(13).atTime(20, 0), Schedule.nextBackupReminder(dec(10), dec(10).atTime(21, 0)))
    }

    @Test fun daily_onlyOnWorkDays() {
        val days = DEFAULT_WORK_DAYS
        assertEquals(dec(3).atTime(8, 0), Schedule.nextDaily(dec(3).atTime(7, 0), 8 * 60, days))
        assertEquals(dec(6).atTime(8, 0), Schedule.nextDaily(dec(3).atTime(9, 0), 8 * 60, days)) // חמישי -> ראשון
        assertEquals(null, Schedule.nextDaily(dec(3).atTime(9, 0), 8 * 60, emptySet()))
    }
}
