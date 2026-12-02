package com.ibfix.sixtytwo.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TextAndVersionTest {
    @Test fun hebrewDate() {
        assertEquals("יום רביעי, 2 בדצמבר", He.fullDate(dec(2)))
        assertEquals("שבת 5.12", He.shortDate(dec(5)))
        assertEquals("דצמבר 2026", He.monthTitle(DEC))
    }

    @Test fun durations() {
        assertEquals("3:17", He.hm(3 * HOUR_MS + 17 * MINUTE_MS))
        assertEquals("0:05", He.hm(5 * MINUTE_MS))
        assertEquals("2:00", He.hm(-2 * HOUR_MS))
        assertEquals("80", He.hours(80 * HOUR_MS))
        assertEquals("80.5", He.hours(80 * HOUR_MS + 30 * MINUTE_MS))
        assertEquals("08:02", He.clock(at(dec(2), 8, 2), TZ))
        assertEquals("07:05", He.clockMinutes(7 * 60 + 5))
    }

    @Test fun signedPercent() {
        assertEquals("+2.5", He.signedPercent(2.55))
        assertEquals("-1.2", He.signedPercent(-1.25))
        assertEquals("0", He.signedPercent(0.01))
        assertEquals("+3", He.signedPercent(3.0))
    }

    @Test fun daysAgo() {
        assertEquals("היום", He.daysAgo(0))
        assertEquals("אתמול", He.daysAgo(1))
        assertEquals("לפני 5 ימים", He.daysAgo(5))
    }

    @Test fun versions() {
        assertTrue(Versions.isNewer("v1.0.1", "1.0.0"))
        assertTrue(Versions.isNewer("1.10.0", "1.9.9"))
        assertFalse(Versions.isNewer("1.0.0", "1.0.0"))
        assertFalse(Versions.isNewer("v0.9", "1.0.0"))
        assertEquals(0, Versions.compare("1.0", "1.0.0"))
    }
}
