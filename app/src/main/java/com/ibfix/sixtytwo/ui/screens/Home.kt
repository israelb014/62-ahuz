package com.ibfix.sixtytwo.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.Canvas
import androidx.compose.ui.Alignment
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ibfix.sixtytwo.domain.Calc
import com.ibfix.sixtytwo.domain.He
import com.ibfix.sixtytwo.domain.Shift
import com.ibfix.sixtytwo.ui.C
import com.ibfix.sixtytwo.ui.ConfirmDialog
import com.ibfix.sixtytwo.ui.DecoPercent
import com.ibfix.sixtytwo.ui.DecoLayer
import com.ibfix.sixtytwo.ui.Ic
import com.ibfix.sixtytwo.ui.MainVm
import com.ibfix.sixtytwo.ui.MiniRing
import com.ibfix.sixtytwo.ui.PCard
import com.ibfix.sixtytwo.ui.PercentText
import com.ibfix.sixtytwo.ui.PillButton
import com.ibfix.sixtytwo.ui.Ring
import com.ibfix.sixtytwo.ui.RoundIconButton
import com.ibfix.sixtytwo.ui.Screen
import com.ibfix.sixtytwo.ui.TimePickerDialog
import com.ibfix.sixtytwo.ui.glow
import com.ibfix.sixtytwo.ui.heebo
import com.ibfix.sixtytwo.ui.pulse
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

private enum class HomeState { Idle, InShift, Done }

/** מילישניות של שעה (בדקות מחצות) ביום נתון */
fun atMinutes(date: LocalDate, minutes: Int): Long =
    date.atTime(minutes / 60, minutes % 60).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun minutesOf(millis: Long): Int {
    val t = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalTime()
    return t.hour * 60 + t.minute
}

private data class EditTime(val title: String, val shift: Shift, val editEnd: Boolean)

@Composable
fun HomeScreen(vm: MainVm) {
    val settings by vm.settings.collectAsState()
    val shiftsOrNull by vm.shifts.collectAsState()
    val marks by vm.marks.collectAsState()
    val now by vm.now.collectAsState()
    val askExtra by vm.askExtra.collectAsState()
    val shifts = shiftsOrNull ?: return
    val today = com.ibfix.sixtytwo.data.Repo.date(now)
    val ym = YearMonth.from(today)
    val target = Calc.dailyTargetMillis(ym, settings)
    val todays = shifts.filter { it.date == today }.sortedBy { it.start }
    val open = todays.firstOrNull { it.end == null }
    val worked = Calc.workedMillis(shifts, today, now)
    val dayPct = Calc.percent(worked, target)
    val forgotten = Calc.forgottenShift(shifts, today)
    val state = when {
        open != null -> HomeState.InShift
        todays.isNotEmpty() -> HomeState.Done
        else -> HomeState.Idle
    }
    var edit by remember { mutableStateOf<EditTime?>(null) }
    var editError by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize()) {
        // סרגל עליון: "עוד" מימין, הגדרות משמאל, אחוז המשרה במרכז
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundIconButton(Ic.Grid, "עוד", Modifier.testTag("nav_more")) { vm.go(Screen.More) }
            Spacer(Modifier.width(56.dp))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                PercentText(settings.percent, 34, color = C.Gold)
                Text(He.fullDate(today), style = heebo(15, FontWeight.Medium, C.Sub))
            }
            RoundIconButton(Ic.Question, "איך עושים מה", Modifier.testTag("nav_help")) { vm.go(Screen.Help) }
            Spacer(Modifier.width(8.dp))
            RoundIconButton(Ic.Gear, "הגדרות", Modifier.testTag("nav_settings")) { vm.go(Screen.Settings) }
        }

        AnimatedContent(
            targetState = state,
            transitionSpec = { (fadeIn(tween(350)) + scaleIn(tween(350), initialScale = 0.94f)) togetherWith fadeOut(tween(200)) },
            label = "home",
            modifier = Modifier.weight(1f),
        ) { st ->
            when (st) {
                HomeState.Idle, HomeState.InShift -> Column(Modifier.fillMaxSize()) {
                    PercentSign(
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
                        open = open,
                        progress = (dayPct / 100.0).toFloat(),
                        onIn = {
                            if (forgotten == null) vm.clockIn(confirmed = false)
                        },
                        onOut = { vm.clockOut() },
                        onLongIn = { s -> edit = EditTime("מתי נכנסת?", s, editEnd = false) },
                    )
                    TodayCard(open != null, dayPct, worked, target)
                }
                HomeState.Done -> DoneView(vm, todays, dayPct, worked, target, today, shifts, marks, settings, now,
                    onEdit = { edit = it })
            }
        }
    }

    // שכחה לצאת: חלון חוסם עד שעונים
    if (forgotten != null) {
        TimePickerDialog(
            title = "מתי יצאת ב${He.fullDate(forgotten.date)}?",
            initialMinutes = (minutesOf(forgotten.start) + (target / 60_000).toInt()).coerceAtMost(23 * 60 + 59),
            error = editError,
            dismissible = false,
            onDismiss = {},
            onConfirm = { m ->
                val end = atMinutes(forgotten.date, m)
                if (end <= forgotten.start) editError = "היציאה חייבת להיות אחרי הכניסה (${He.clock(forgotten.start)})"
                else { editError = null; vm.updateShift(forgotten.id, forgotten.start, end) }
            },
        )
    }

    edit?.let { e ->
        val base = if (e.editEnd) e.shift.end ?: now else e.shift.start
        TimePickerDialog(
            title = e.title,
            initialMinutes = minutesOf(base),
            error = editError,
            onDismiss = { edit = null; editError = null },
            onConfirm = { m ->
                val t = atMinutes(e.shift.date, m)
                if (e.editEnd) {
                    if (t <= e.shift.start) editError = "היציאה חייבת להיות אחרי הכניסה"
                    else { vm.updateShift(e.shift.id, e.shift.start, t); edit = null; editError = null }
                } else {
                    val end = e.shift.end
                    if (end != null && t >= end) editError = "הכניסה חייבת להיות לפני היציאה"
                    else if (end == null && t > System.currentTimeMillis()) editError = "הכניסה לא יכולה להיות בעתיד"
                    else { vm.updateShift(e.shift.id, t, end); edit = null; editError = null }
                }
            },
        )
    }

    if (askExtra) {
        ConfirmDialog(
            title = "לפתוח משמרת נוספת היום?",
            text = "המשמרות של היום יסתכמו יחד",
            confirm = "כן, נכנסתי",
            onDismiss = { vm.askExtra.value = false },
            onConfirm = { vm.askExtra.value = false; vm.clockIn(confirmed = true) },
        )
    }
}

/** סימן אחוז ענק: עיגול "נכנסתי" למעלה מימין, עיגול "יצאתי" למטה משמאל, וקו אלכסוני שמתמלא */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PercentSign(
    modifier: Modifier,
    open: Shift?,
    progress: Float,
    onIn: () -> Unit,
    onOut: () -> Unit,
    onLongIn: (Shift) -> Unit,
) {
    val p = pulse()
    val lineP by animateFloatAsState(progress.coerceIn(0f, 1f), tween(900), label = "line")
    BoxWithConstraints(modifier) {
        val w = maxWidth
        val h = maxHeight
        val d: Dp = minOf(w * 0.5f, h * 0.46f)
        val m = 6.dp
        val density = LocalDensity.current

        // הקו האלכסוני
        Canvas(Modifier.fillMaxSize()) {
            val sw = d.toPx() * 0.17f
            val a = Offset(size.width * 0.16f, size.height * 0.14f)
            val b = Offset(size.width * 0.84f, size.height * 0.86f)
            drawLine(C.Track, a, b, sw, StrokeCap.Round)
            if (lineP > 0f) {
                val e = Offset(a.x + (b.x - a.x) * lineP, a.y + (b.y - a.y) * lineP)
                drawCircle(
                    Brush.radialGradient(listOf(C.Gold.copy(alpha = 0.35f * p), Color.Transparent), center = e, radius = sw * 2.2f),
                    radius = sw * 2.2f, center = e,
                )
                drawLine(
                    Brush.linearGradient(listOf(C.Mint, C.Gold), start = a, end = b),
                    a, e, sw, StrokeCap.Round,
                )
            }
        }

        val inside = open != null
        // עיגול עליון - נכנסתי
        Box(
            Modifier
                .align(AbsoluteAlignment.TopLeft)
                .absoluteOffset(x = w - m - d, y = m)
                .size(d)
                .then(if (!inside) Modifier.glow(C.Mint, 0.35f * p, 0.95f) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .size(d)
                    .clip(CircleShape)
                    .background(if (inside) C.Bg else C.Mint)
                    .then(if (inside) Modifier.border(4.dp, C.Mint, CircleShape) else Modifier)
                    .combinedClickable(
                        onClick = { if (!inside) onIn() },
                        onLongClick = { open?.let(onLongIn) },
                    )
                    .testTag("btn_in"),
                contentAlignment = Alignment.Center,
            ) {
                if (inside) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Ic.Check, null, tint = C.Mint, modifier = Modifier.size(d * 0.24f))
                        Text(
                            "נכנסת ב-${He.clock(open!!.start)}",
                            style = heebo(with(density) { (d * 0.095f).toSp().value.toInt() }, FontWeight.Bold, C.Text),
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    Text("נכנסתי", style = heebo(with(density) { (d * 0.16f).toSp().value.toInt() }, FontWeight.Black, C.Ink))
                }
            }
        }

        // עיגול תחתון - יצאתי
        Box(
            Modifier
                .align(AbsoluteAlignment.TopLeft)
                .absoluteOffset(x = m, y = h - m - d)
                .size(d)
                .then(if (inside) Modifier.glow(C.Coral, 0.35f * p, 0.95f) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .size(d)
                    .clip(CircleShape)
                    .background(if (inside) C.Coral else C.Track)
                    .combinedClickable(enabled = inside, onClick = onOut)
                    .testTag("btn_out"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "יצאתי",
                    style = heebo(with(density) { (d * 0.16f).toSp().value.toInt() }, FontWeight.Black, if (inside) C.Ink else C.Dim),
                    modifier = Modifier.graphicsLayer { alpha = if (inside) 1f else 0.8f },
                )
            }
        }
    }
}

@Composable
private fun TodayCard(inShift: Boolean, pct: Double, worked: Long, target: Long) {
    PCard(Modifier.fillMaxWidth().padding(16.dp)) {
        if (!inShift) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("היום:", style = heebo(26, FontWeight.Black, C.Sub))
                Spacer(Modifier.width(10.dp))
                PercentText(0, 34)
                Spacer(Modifier.weight(1f))
                Text("יעד ${He.hm(target)}", style = heebo(15, FontWeight.Medium, C.Dim))
            }
        } else {
            Row(verticalAlignment = Alignment.Bottom) {
                PercentText(Calc.displayPercent(pct), 64, modifier = Modifier.testTag("today_pct"))
                Spacer(Modifier.width(10.dp))
                Text("מהיום", style = heebo(22, FontWeight.Bold, C.Sub), modifier = Modifier.padding(bottom = 12.dp))
            }
            Text("${He.hm(worked)} מתוך ${He.hm(target)}", style = heebo(16, FontWeight.Medium, C.Sub))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DoneView(
    vm: MainVm,
    todays: List<Shift>,
    dayPct: Double,
    worked: Long,
    target: Long,
    today: LocalDate,
    shifts: List<Shift>,
    marks: Map<LocalDate, com.ibfix.sixtytwo.domain.DayType>,
    settings: com.ibfix.sixtytwo.domain.AppSettings,
    now: Long,
    onEdit: (EditTime) -> Unit,
) {
    val month = Calc.monthSummary(YearMonth.from(today), shifts, marks, settings, today, now)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(8.dp))
        Box(Modifier.glow(C.Gold, 0.22f, 0.7f), contentAlignment = Alignment.Center) {
            Ring((dayPct / 100).toFloat(), 250.dp, 22.dp, colors = listOf(C.Gold.copy(alpha = 0.75f), C.Gold)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    PercentText(Calc.displayPercent(dayPct), 72, modifier = Modifier.testTag("done_pct"))
                    Text("מהיום", style = heebo(20, FontWeight.Bold, C.Sub))
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        PillButton("נכנסתי", color = C.Mint, outlined = true, icon = Ic.Plus, modifier = Modifier.testTag("btn_in_again")) {
            vm.clockIn(confirmed = false)
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SmallStat("כניסה", He.clock(todays.first().start), C.Mint, Modifier.weight(1f)) {
                onEdit(EditTime("מתי נכנסת?", todays.first(), editEnd = false))
            }
            SmallStat("יציאה", todays.last().end?.let { He.clock(it) } ?: "--", C.Coral, Modifier.weight(1f)) {
                onEdit(EditTime("מתי יצאת?", todays.last(), editEnd = true))
            }
            SmallStat("סה\"כ", He.hm(worked), C.Gold, Modifier.weight(1f), null)
        }
        Spacer(Modifier.height(12.dp))
        PCard(Modifier.fillMaxWidth().padding(bottom = 90.dp), onClick = { vm.go(Screen.Report(YearMonth.from(today))) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MiniRing(month.percent, 64.dp)
                Spacer(Modifier.width(14.dp))
                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        PercentText(Calc.displayPercent(month.percent), 30)
                        Spacer(Modifier.width(6.dp))
                        Text("מהחודש הושלם", style = heebo(18, FontWeight.Bold), modifier = Modifier.padding(bottom = 4.dp))
                    }
                    Text(
                        "${He.hours(month.accumulatedMillis)} מתוך ${He.hours(month.standardMillis)} שעות",
                        style = heebo(14, FontWeight.Medium, C.Sub),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SmallStat(label: String, value: String, accent: Color, modifier: Modifier, onLong: (() -> Unit)?) {
    Box(
        modifier
            .clip(com.ibfix.sixtytwo.ui.CardShape)
            .background(C.Card)
            .combinedClickable(onClick = {}, onLongClick = onLong),
    ) {
        DecoLayer(size = 70, alpha = 0.04f, x = -6, y = 22)
        Column(Modifier.padding(vertical = 14.dp, horizontal = 12.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.height(6.dp))
            Text(label, style = heebo(14, FontWeight.Medium, C.Sub))
            Text(value, style = heebo(24, FontWeight.Black), textAlign = TextAlign.Center)
        }
    }
}
