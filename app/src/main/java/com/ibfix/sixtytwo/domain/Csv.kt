package com.ibfix.sixtytwo.domain

import java.time.ZoneId

object Csv {
    private fun cell(s: String): String =
        if (s.any { it == ',' || it == '"' || it == '\n' }) "\"" + s.replace("\"", "\"\"") + "\"" else s

    /** דוח חודשי כ-CSV עם BOM, כדי שאקסל יציג עברית נכון */
    fun month(m: MonthSummary, zone: ZoneId = ZoneId.systemDefault()): String {
        val sb = StringBuilder("﻿")
        sb.append(listOf("תאריך", "יום", "סוג", "כניסה", "יציאה", "שעות", "אחוז").joinToString(",")).append("\r\n")
        for (d in m.days) {
            if (d.future || (!d.isWorkDay && !d.hasData)) continue
            val shifts = d.shifts
            val ins = shifts.joinToString(" | ") { He.clock(it.start, zone) }
            val outs = shifts.joinToString(" | ") { s -> s.end?.let { He.clock(it, zone) } ?: "" }
            sb.append(
                listOf(
                    d.date.toString(),
                    He.dayName(d.date.dayOfWeek),
                    d.type.label,
                    ins,
                    outs,
                    He.hm(d.creditedMillis),
                    "${Calc.displayPercent(d.percent)}%",
                ).joinToString(",") { cell(it) },
            ).append("\r\n")
        }
        sb.append("\r\n")
        sb.append(cell("סה\"כ")).append(",,,,,").append(He.hm(m.accumulatedMillis)).append(",")
            .append("${Calc.displayPercent(m.percent)}%").append("\r\n")
        sb.append("תקן,,,,,").append(He.hm(m.standardMillis)).append(",100%\r\n")
        sb.append("יתרה,,,,,").append(if (m.balanceMillis < 0) "-" else "+").append(He.hm(m.balanceMillis))
            .append(",").append(He.signedPercent(m.balancePercent)).append("%\r\n")
        return sb.toString()
    }
}
