package com.ibfix.sixtytwo.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.time.DayOfWeek

class BackupCsvTest {
    @Test fun backup_roundTrip() {
        val settings = AppSettings(
            percent = 70, monthlyHours = 120.0, workDays = setOf(DayOfWeek.SUNDAY, DayOfWeek.MONDAY),
            reminderInOn = true, reminderInMinutes = 7 * 60 + 30, backupReminderOn = false, setupDone = true,
        )
        val shifts = listOf(shift(dec(1), 8, 0, 13, 0, id = 5), shift(dec(2), 9, 0, null, id = 6))
        val marks = mapOf(dec(3) to DayType.SICK, dec(4) to DayType.WORK)
        val json = Backup.encode(settings, shifts, marks, 123L)
        val r = Backup.decode(json)
        val restored = r.settings(AppSettings())
        assertEquals(70, restored.percent)
        assertEquals(120.0, restored.monthlyHours, 0.0)
        assertEquals(setOf(DayOfWeek.SUNDAY, DayOfWeek.MONDAY), restored.workDays)
        assertEquals(true, restored.reminderInOn)
        assertEquals(450, restored.reminderInMinutes)
        assertEquals(false, restored.backupReminderOn)
        assertTrue(restored.setupDone)
        assertEquals(shifts.map { it.copy(id = 0) }, r.shifts)
        assertEquals(mapOf(dec(3) to DayType.SICK), r.marks)
    }

    @Test fun backup_rejectsForeignFiles() {
        for (bad in listOf("not json", "{\"app\":\"other\",\"exportedAt\":1,\"settings\":{},\"shifts\":[],\"days\":[]}")) {
            try {
                Backup.decode(bad); fail("should throw")
            } catch (e: BackupException) { /* ok */ }
        }
    }

    @Test fun backup_fileName() {
        assertEquals("62-ahuz-backup-2026-12-02.json", Backup.fileName(dec(2)))
    }

    @Test fun csv_hasBomHeaderRowsAndTotals() {
        val s = AppSettings(setupDone = true)
        val m = Calc.monthSummary(DEC, listOf(shift(dec(1), 8, 2, 13, 25)), mapOf(dec(2) to DayType.VACATION), s, dec(3), at(dec(3), 20))
        val csv = Csv.month(m, TZ)
        assertTrue(csv.startsWith("﻿תאריך,יום,סוג,כניסה,יציאה,שעות,אחוז"))
        assertTrue(csv.contains("2026-12-01,שלישי,עבודה,08:02,13:25,5:23,"))
        assertTrue(csv.contains("2026-12-02,רביעי,חופשה,,,"))
        assertTrue(csv.contains("2026-12-03,חמישי,עבודה,,,0:00,0%"))
        assertTrue(csv.contains("\"סה\"\"כ\""))
        assertTrue(!csv.contains("2026-12-04")) // עתיד
    }
}
