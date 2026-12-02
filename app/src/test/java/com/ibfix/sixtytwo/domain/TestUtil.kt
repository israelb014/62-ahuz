package com.ibfix.sixtytwo.domain

import java.time.LocalDate
import java.time.ZoneId

val TZ: ZoneId = ZoneId.of("Asia/Jerusalem")

fun at(date: LocalDate, h: Int, m: Int = 0): Long = date.atTime(h, m).atZone(TZ).toInstant().toEpochMilli()

fun shift(date: LocalDate, h1: Int, m1: Int, h2: Int?, m2: Int = 0, id: Long = 0) =
    Shift(id, date, at(date, h1, m1), h2?.let { at(date, it, m2) })

val DEC = java.time.YearMonth.of(2026, 12)
fun dec(d: Int): LocalDate = DEC.atDay(d)
