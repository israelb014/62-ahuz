package com.ibfix.sixtytwo.widget

import android.content.Context
import android.content.Intent
import android.util.LayoutDirection
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.ibfix.sixtytwo.MainActivity
import com.ibfix.sixtytwo.R
import com.ibfix.sixtytwo.Sync
import com.ibfix.sixtytwo.data.Repo
import com.ibfix.sixtytwo.domain.Calc
import com.ibfix.sixtytwo.domain.He
import com.ibfix.sixtytwo.domain.Shift
import java.time.LocalDate
import java.time.YearMonth

class ShiftWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = Repo.get(context)
        val initialShifts = repo.allShifts()
        val rtl = context.resources.configuration.layoutDirection == LayoutDirection.RTL
        provideContent {
            val shifts by repo.shifts.collectAsState(initialShifts)
            val settings by repo.settings.flow.collectAsState()
            val now = System.currentTimeMillis()
            val today = LocalDate.now()
            val target = Calc.dailyTargetMillis(YearMonth.from(today), settings)
            val pct = Calc.displayPercent(Calc.percent(Calc.workedMillis(shifts, today, now), target))
            Content(context, shifts, today, pct, rtl)
        }
    }

    @Composable
    private fun Content(context: Context, shifts: List<Shift>, today: LocalDate, pct: Int, rtl: Boolean) {
        val forgotten = Calc.forgottenShift(shifts, today)
        val todays = shifts.filter { it.date == today }
        val open = todays.firstOrNull { it.end == null }
        val done = open == null && todays.isNotEmpty()
        val appIntent = Intent(context, MainActivity::class.java)
            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val extraIntent = Intent(appIntent).putExtra(MainActivity.EXTRA_CONFIRM_EXTRA, true)

        Box(
            modifier = GlanceModifier.fillMaxSize().background(ImageProvider(R.drawable.widget_bg)).padding(10.dp),
        ) {
            Image(
                provider = ImageProvider(if (open != null) R.drawable.widget_slash_active else R.drawable.widget_slash),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier.fillMaxSize(),
            )
            Column(modifier = GlanceModifier.fillMaxSize()) {
                // עיגול "נכנסתי" - למעלה מימין
                val inCircle: @Composable () -> Unit = {
                    when {
                        forgotten != null -> Circle(R.drawable.circle_outline_dim, "נכנסתי", null, Dim,
                            GlanceModifier.clickable(actionStartActivity(appIntent)))
                        open != null -> Circle(R.drawable.circle_outline_mint, He.clock(open.start), R.drawable.ic_w_check, Mint, GlanceModifier)
                        done -> Circle(R.drawable.circle_outline_mint, "נכנסתי", null, Mint,
                            GlanceModifier.clickable(actionStartActivity(extraIntent)))
                        else -> Circle(R.drawable.circle_mint, "נכנסתי", null, Ink,
                            GlanceModifier.clickable(actionRunCallback<ClockInAction>()))
                    }
                }
                val outCircle: @Composable () -> Unit = {
                    when {
                        open != null -> Circle(R.drawable.circle_coral, "יצאתי", null, Ink,
                            GlanceModifier.clickable(actionRunCallback<ClockOutAction>()))
                        done -> Circle(R.drawable.circle_gray, todays.last().end?.let { He.clock(it) } ?: "יצאתי", null, Sub, GlanceModifier)
                        else -> Circle(R.drawable.circle_gray, "יצאתי", null, Dim, GlanceModifier)
                    }
                }
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    if (rtl) { inCircle(); Spacer(GlanceModifier.defaultWeight()) } else { Spacer(GlanceModifier.defaultWeight()); inCircle() }
                }
                Spacer(GlanceModifier.defaultWeight())
                Row(modifier = GlanceModifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$pct%",
                        style = TextStyle(
                            color = ColorProvider(if (done) Gold else White),
                            fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                        ),
                    )
                }
                Spacer(GlanceModifier.defaultWeight())
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    if (rtl) { Spacer(GlanceModifier.defaultWeight()); outCircle() } else { outCircle(); Spacer(GlanceModifier.defaultWeight()) }
                }
            }
        }
    }

    @Composable
    private fun Circle(bg: Int, label: String, icon: Int?, color: Color, modifier: GlanceModifier) {
        Box(
            modifier = modifier.size(66.dp).background(ImageProvider(bg)),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Image(ImageProvider(icon), contentDescription = null, modifier = GlanceModifier.size(16.dp))
                    Spacer(GlanceModifier.height(1.dp))
                }
                Text(
                    text = label,
                    style = TextStyle(color = ColorProvider(color), fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                )
            }
        }
    }

    companion object {
        private val Mint = Color(0xFF3DDC97)
        private val Gold = Color(0xFFFFC857)
        private val White = Color.White
        private val Sub = Color(0xFFC9C2E0)
        private val Dim = Color(0xFF6E6886)
        private val Ink = Color(0xFF14121F)
    }
}

class ShiftWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ShiftWidget()
}

class ClockInAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        Repo.get(context).clockIn(System.currentTimeMillis(), confirmedExtra = false)
        Sync.refresh(context)
    }
}

class ClockOutAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        Repo.get(context).clockOut(System.currentTimeMillis())
        Sync.refresh(context)
    }
}
