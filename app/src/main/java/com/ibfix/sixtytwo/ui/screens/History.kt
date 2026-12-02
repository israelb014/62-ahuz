package com.ibfix.sixtytwo.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ibfix.sixtytwo.data.Repo
import com.ibfix.sixtytwo.domain.Calc
import com.ibfix.sixtytwo.domain.He
import com.ibfix.sixtytwo.ui.C
import com.ibfix.sixtytwo.ui.Ic
import com.ibfix.sixtytwo.ui.MainVm
import com.ibfix.sixtytwo.ui.MiniRing
import com.ibfix.sixtytwo.ui.PCard
import com.ibfix.sixtytwo.ui.PercentText
import com.ibfix.sixtytwo.ui.ScreenHeader
import com.ibfix.sixtytwo.ui.Screen
import com.ibfix.sixtytwo.ui.heebo

@Composable
fun HistoryScreen(vm: MainVm) {
    val settings by vm.settings.collectAsState()
    val shiftsN by vm.shifts.collectAsState()
    val marks by vm.marks.collectAsState()
    val now by vm.now.collectAsState()
    val shifts = shiftsN ?: return
    val today = Repo.date(now)
    val months = Calc.monthsWithData(shifts, marks, today)
    LazyColumn(Modifier.fillMaxSize()) {
        item { ScreenHeader("היסטוריה", onBack = { vm.back() }) }
        items(months, key = { it.toString() }) { ym ->
            val m = Calc.monthSummary(ym, shifts, marks, settings, today, now)
            PCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), onClick = { vm.go(Screen.Report(ym)) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MiniRing(m.percent, 64.dp)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(He.monthTitle(ym), style = heebo(20, FontWeight.Black))
                        Text(
                            "${He.hours(m.accumulatedMillis)} מתוך ${He.hours(m.standardMillis)} שעות",
                            style = heebo(14, FontWeight.Medium, C.Sub),
                        )
                    }
                    PercentText(Calc.displayPercent(m.percent), 30)
                    Spacer(Modifier.width(6.dp))
                    Icon(Ic.ChevronLeft, null, tint = C.Dim)
                }
            }
        }
        item { VSpace(90) }
    }
}
