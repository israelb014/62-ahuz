package com.ibfix.sixtytwo.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit

object Schedule {
    const val BACKUP_EVERY_DAYS = 3L
    val BACKUP_TIME: LocalTime = LocalTime.of(20, 0)
    private val SHABBAT_START = LocalTime.of(15, 0)
    private val MOTZASH = LocalTime.of(21, 0)
    private val FRIDAY_EARLY = LocalTime.of(12, 0)

    /** תזכורת שנופלת בין שישי 15:00 למוצאי שבת מוקדמת לשישי 12:00 */
    fun avoidShabbat(t: LocalDateTime): LocalDateTime = when {
        t.dayOfWeek == DayOfWeek.FRIDAY && !t.toLocalTime().isBefore(SHABBAT_START) ->
            t.toLocalDate().atTime(FRIDAY_EARLY)
        t.dayOfWeek == DayOfWeek.SATURDAY && t.toLocalTime().isBefore(MOTZASH) ->
            t.toLocalDate().minusDays(1).atTime(FRIDAY_EARLY)
        else -> t
    }

    /** התזכורת הבאה לגיבוי: כל 3 ימים מהגיבוי האחרון (או מההקמה), ב-20:00 */
    fun nextBackupReminder(base: LocalDate, now: LocalDateTime): LocalDateTime {
        val elapsed = ChronoUnit.DAYS.between(base, now.toLocalDate()).coerceAtLeast(0)
        var k = maxOf(1L, elapsed / BACKUP_EVERY_DAYS)
        while (true) {
            val t = avoidShabbat(base.plusDays(k * BACKUP_EVERY_DAYS).atTime(BACKUP_TIME))
            if (t.isAfter(now)) return t
            k++
        }
    }

    /** הפעם הבאה אחרי now שבה השעה minutes חלה ביום עבודה */
    fun nextDaily(now: LocalDateTime, minutes: Int, workDays: Set<DayOfWeek>): LocalDateTime? {
        if (workDays.isEmpty()) return null
        val time = LocalTime.of(minutes / 60, minutes % 60)
        var d = now.toLocalDate()
        repeat(8) {
            val t = d.atTime(time)
            if (t.isAfter(now) && d.dayOfWeek in workDays) return t
            d = d.plusDays(1)
        }
        return null
    }
}
