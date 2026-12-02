package com.ibfix.sixtytwo.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ibfix.sixtytwo.data.Repo
import com.ibfix.sixtytwo.domain.Calc
import com.ibfix.sixtytwo.domain.DaySummary
import com.ibfix.sixtytwo.domain.DayType
import com.ibfix.sixtytwo.domain.He
import com.ibfix.sixtytwo.domain.MonthSummary
import com.ibfix.sixtytwo.domain.Shift
import com.ibfix.sixtytwo.ui.C
import com.ibfix.sixtytwo.ui.CardShape
import com.ibfix.sixtytwo.ui.ConfirmDialog
import com.ibfix.sixtytwo.ui.DecoPercent
import com.ibfix.sixtytwo.ui.Ic
import com.ibfix.sixtytwo.ui.MainVm
import com.ibfix.sixtytwo.ui.MiniRing
import com.ibfix.sixtytwo.ui.PCard
import com.ibfix.sixtytwo.ui.PercentText
import com.ibfix.sixtytwo.ui.PillButton
import com.ibfix.sixtytwo.ui.Ring
import com.ibfix.sixtytwo.ui.RoundIconButton
import com.ibfix.sixtytwo.ui.SignedPercentText
import com.ibfix.sixtytwo.ui.TimePickerDialog
import com.ibfix.sixtytwo.ui.glow
import com.ibfix.sixtytwo.ui.heebo
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset

@Composable
fun rememberMonth(vm: MainVm, ym: YearMonth): MonthSummary? {
    val settings by vm.settings.collectAsState()
    val shifts by vm.shifts.collectAsState()
    val marks by vm.marks.collectAsState()
    val now by vm.now.collectAsState()
    val s = shifts ?: return null
    return Calc.monthSummary(ym, s, marks, settings, Repo.date(now), now)
}

@Composable
fun MonthNav(ym: YearMonth, onChange: (YearMonth) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        RoundIconButton(Ic.ChevronRight, "החודש הקודם", size = 44.dp) { onChange(ym.minusMonths(1)) }
        Text(
            He.monthTitle(ym),
            style = heebo(24, FontWeight.Black),
            modifier = Modifier.weight(1f).testTag("month_title"),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        RoundIconButton(Ic.ChevronLeft, "החודש הבא", size = 44.dp) { onChange(ym.plusMonths(1)) }
    }
}

@Composable
fun ReportScreen(vm: MainVm, initial: YearMonth) {
    var ym by remember { mutableStateOf(initial) }
    val month = rememberMonth(vm, ym) ?: return
    val shifts by vm.shifts.collectAsState()
    var editDate by remember { mutableStateOf<LocalDate?>(null) }
    var pickDate by remember { mutableStateOf(false) }

    LazyColumn(Modifier.fillMaxSize()) {
        item { com.ibfix.sixtytwo.ui.ScreenHeader("דוח חודשי", onBack = { vm.back() }) }
        item { MonthNav(ym) { ym = it } }
        item {
            Box(Modifier.fillMaxWidth().padding(vertical = 18.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.glow(C.Gold, 0.2f, 0.7f)) {
                    Ring((month.percent / 100).toFloat(), 230.dp, 20.dp) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            PercentText(Calc.displayPercent(month.percent), 66)
                            Text(
                                "${He.hours(month.accumulatedMillis)} מתוך ${He.hours(month.standardMillis)} שעות",
                                style = heebo(15, FontWeight.Medium, C.Sub),
                            )
                        }
                    }
                }
            }
        }
        item { BalanceCard(month, Modifier.padding(horizontal = 16.dp)) }
        item {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("ימי החודש", style = heebo(20, FontWeight.Black), modifier = Modifier.weight(1f))
                PillButton("הוסף יום", icon = Ic.Plus, color = C.Gold, outlined = true) { pickDate = true }
            }
        }
        items(month.days, key = { it.date.toString() }) { d ->
            DayRow(d, Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) { editDate = d.date }
        }
        item { VSpace(90) }
    }

    editDate?.let { date ->
        val d = month.days.firstOrNull { it.date == date }
            ?: Calc.daySummary(date, shifts.orEmpty(), vm.marks.value[date] ?: DayType.WORK, vm.settings.value, vm.today, vm.now.value)
        DayEditor(vm, d, month.dailyTargetMillis) { editDate = null }
    }

    if (pickDate) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = (if (YearMonth.from(vm.today) == ym) vm.today else ym.atDay(1))
                .atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { ms ->
                        val date = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()
                        ym = YearMonth.from(date)
                        editDate = date
                    }
                    pickDate = false
                }) { Text("בחירה", style = heebo(16, FontWeight.Bold, C.Gold)) }
            },
            dismissButton = { TextButton(onClick = { pickDate = false }) { Text("ביטול", style = heebo(16, color = C.Sub)) } },
            colors = DatePickerDefaults.colors(containerColor = C.Card),
        ) {
            DatePicker(
                state = state,
                colors = DatePickerDefaults.colors(
                    containerColor = C.Card,
                    selectedDayContainerColor = C.Gold,
                    selectedDayContentColor = C.Ink,
                    todayDateBorderColor = C.Gold,
                    todayContentColor = C.Gold,
                ),
            )
        }
    }
}

@Composable
fun BalanceCard(month: MonthSummary, modifier: Modifier = Modifier) {
    val pos = month.balanceMillis >= 0
    PCard(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("יתרה", style = heebo(16, FontWeight.Bold, C.Sub))
                Text(
                    "${if (pos) "+" else "-"}${He.hm(month.balanceMillis)} שעות",
                    style = heebo(15, FontWeight.Medium, C.Sub),
                )
            }
            SignedPercentText(He.signedPercent(month.balancePercent), 40, if (pos) C.Mint else C.Coral)
        }
    }
}

@Composable
private fun DayRow(d: DaySummary, modifier: Modifier, onClick: () -> Unit) {
    val quiet = !d.isWorkDay && !d.hasData
    val border = if (d.missed) BorderStroke(1.dp, C.Coral.copy(alpha = 0.35f)) else null
    val bg = if (d.missed) C.Coral.copy(alpha = 0.08f) else C.Card
    Row(
        modifier.fillMaxWidth().clip(CardShape).background(if (quiet) C.Bg else bg)
            .then(if (border != null) Modifier.border(border, CardShape) else Modifier)
            .then(if (quiet) Modifier.border(1.dp, C.Card, CardShape) else Modifier)
            .clickable(onClick = onClick)
            .alpha(if (d.future && !d.hasData) 0.5f else 1f)
            .padding(horizontal = 16.dp, vertical = if (quiet) 8.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(He.shortDate(d.date), style = heebo(if (quiet) 15 else 18, FontWeight.Black, if (quiet) C.Dim else C.Text))
            val sub = when {
                d.type != DayType.WORK -> d.type.label
                d.shifts.isNotEmpty() -> d.shifts.joinToString("  ·  ") { s ->
                    "${He.clock(s.start)}–${s.end?.let { He.clock(it) } ?: "…"}"
                }
                d.missed -> "לא נרשם"
                quiet -> "לא יום עבודה"
                else -> ""
            }
            if (sub.isNotEmpty()) Text(sub, style = heebo(14, FontWeight.Medium, if (d.missed) C.Coral else C.Sub))
        }
        if (!quiet && !(d.future && !d.hasData)) {
            MiniRing(
                d.percent, 50.dp,
                color = when {
                    d.missed -> C.Coral
                    d.type != DayType.WORK -> C.Sub
                    else -> null
                },
            )
        }
    }
}

/** עריכת יום: שעות, סוג יום, מחיקה */
@Composable
fun DayEditor(vm: MainVm, d: DaySummary, dailyTarget: Long, onClose: () -> Unit) {
    var pick by remember { mutableStateOf<Triple<Shift?, Boolean, String>?>(null) } // (shift, isEnd, title)
    var newStart by remember { mutableStateOf<Int?>(null) }
    var err by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(Modifier.fillMaxWidth().padding(16.dp).clip(CardShape).background(C.Card)) {
                DecoPercent(Modifier.align(Alignment.BottomStart).offset(x = (-14).dp, y = 40.dp), size = 160)
                Column(Modifier.heightIn(max = 640.dp).verticalScroll(rememberScrollState()).padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(He.fullDate(d.date), style = heebo(22, FontWeight.Black))
                            Text("${He.hm(d.creditedMillis)} שעות", style = heebo(15, color = C.Sub))
                        }
                        MiniRing(d.percent, 60.dp)
                    }
                    VSpace(18)
                    Label("סוג היום")
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DayType.entries.forEach { t ->
                            val on = d.type == t
                            Box(
                                Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                                    .background(if (on) C.Gold else C.Bg)
                                    .border(1.dp, if (on) C.Gold else C.Track, RoundedCornerShape(14.dp))
                                    .clickable { vm.setDayType(d.date, t) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) { Text(t.label, style = heebo(15, FontWeight.Bold, if (on) C.Ink else C.Sub)) }
                        }
                    }
                    VSpace(18)
                    Label("משמרות")
                    if (d.shifts.isEmpty()) Text("אין משמרות ביום הזה", style = heebo(15, color = C.Dim))
                    d.shifts.forEach { s ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(16.dp)).background(C.Bg)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TimeBox("כניסה", He.clock(s.start), C.Mint, Modifier.weight(1f)) { pick = Triple(s, false, "שעת כניסה") }
                            TimeBox("יציאה", s.end?.let { He.clock(it) } ?: "פתוחה", C.Coral, Modifier.weight(1f)) {
                                pick = Triple(s, true, "שעת יציאה")
                            }
                            Box(
                                Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).clickable { vm.deleteShift(s.id) },
                                contentAlignment = Alignment.Center,
                            ) { Icon(Ic.Trash, "מחיקת משמרת", tint = C.Coral, modifier = Modifier.size(20.dp)) }
                        }
                    }
                    VSpace(10)
                    PillButton("הוסף משמרת", Modifier.fillMaxWidth(), color = C.Mint, outlined = true, icon = Ic.Plus) {
                        pick = Triple(null, false, "מתי נכנסת?")
                    }
                    VSpace(18)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PillButton("סגירה", Modifier.weight(1f), onClick = onClose)
                        PillButton("מחק יום", Modifier.weight(1f), color = C.Coral, outlined = true, icon = Ic.Trash) {
                            confirmDelete = true
                        }
                    }
                }
            }
        }
    }

    pick?.let { (shift, isEnd, title) ->
        val init = when {
            shift == null && newStart == null -> 8 * 60
            shift == null -> (newStart!! + (dailyTarget / 60_000).toInt()).coerceAtMost(23 * 60 + 59)
            isEnd -> shift.end?.let { minutesOf(it) } ?: minutesOf(System.currentTimeMillis())
            else -> minutesOf(shift.start)
        }
        TimePickerDialog(
            title = if (shift == null && newStart != null) "מתי יצאת?" else title,
            initialMinutes = init,
            error = err,
            onDismiss = { pick = null; newStart = null; err = null },
            onConfirm = { m ->
                val t = atMinutes(d.date, m)
                when {
                    shift == null && newStart == null -> { newStart = m; err = null }
                    shift == null -> {
                        val st = atMinutes(d.date, newStart!!)
                        if (t <= st) err = "היציאה חייבת להיות אחרי הכניסה"
                        else { vm.addShift(d.date, st, t); pick = null; newStart = null; err = null }
                    }
                    isEnd -> if (t <= shift.start) err = "היציאה חייבת להיות אחרי הכניסה"
                    else { vm.updateShift(shift.id, shift.start, t); pick = null; err = null }
                    else -> {
                        val end = shift.end
                        if (end != null && t >= end) err = "הכניסה חייבת להיות לפני היציאה"
                        else { vm.updateShift(shift.id, t, end); pick = null; err = null }
                    }
                }
            },
        )
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = "למחוק את היום?",
            text = "כל המשמרות וסוג היום יימחקו",
            confirm = "מחיקה",
            danger = true,
            onDismiss = { confirmDelete = false },
            onConfirm = { confirmDelete = false; vm.deleteDay(d.date); onClose() },
        )
    }
}

@Composable
private fun TimeBox(label: String, value: String, accent: androidx.compose.ui.graphics.Color, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(7.dp).clip(androidx.compose.foundation.shape.CircleShape).background(accent))
            Spacer(Modifier.width(5.dp))
            Text(label, style = heebo(13, FontWeight.Medium, C.Sub))
        }
        Text(value, style = heebo(22, FontWeight.Black))
    }
}
