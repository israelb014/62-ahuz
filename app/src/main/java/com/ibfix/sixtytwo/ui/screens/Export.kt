package com.ibfix.sixtytwo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ibfix.sixtytwo.domain.Calc
import com.ibfix.sixtytwo.domain.He
import com.ibfix.sixtytwo.ui.C
import com.ibfix.sixtytwo.ui.Ic
import com.ibfix.sixtytwo.ui.MainVm
import com.ibfix.sixtytwo.ui.PCard
import com.ibfix.sixtytwo.ui.PercentText
import com.ibfix.sixtytwo.ui.PillButton
import com.ibfix.sixtytwo.ui.ReportImage
import com.ibfix.sixtytwo.ui.Ring
import com.ibfix.sixtytwo.ui.ScreenHeader
import com.ibfix.sixtytwo.ui.glow
import com.ibfix.sixtytwo.ui.heebo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.YearMonth

@Composable
fun ExportScreen(vm: MainVm) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var ym by remember { mutableStateOf(YearMonth.from(vm.today)) }
    val m = rememberMonth(vm, ym) ?: return
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ScreenHeader("ייצוא דוח", onBack = { vm.back() })
        MonthNav(ym) { ym = it }
        Box(Modifier.fillMaxWidth().padding(vertical = 20.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.glow(C.Gold, 0.2f, 0.7f)) {
                Ring((m.percent / 100).toFloat(), 190.dp, 16.dp) {
                    PercentText(Calc.displayPercent(m.percent), 54)
                }
            }
        }
        PCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Text(He.monthTitle(ym), style = heebo(20, FontWeight.Black))
            Text(
                "${He.hours(m.accumulatedMillis)} מתוך ${He.hours(m.standardMillis)} שעות · יתרה ${He.signedPercent(m.balancePercent)}%",
                style = heebo(15, FontWeight.Medium, C.Sub),
            )
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PillButton("שתף כתמונה", Modifier.fillMaxWidth(), icon = Ic.Image) {
                scope.launch {
                    runCatching { withContext(Dispatchers.Default) { ReportImage.shareImage(context, m) } }
                        .onFailure { vm.message.value = "יצירת התמונה נכשלה" }
                }
            }
            PillButton("שתף כקובץ CSV", Modifier.fillMaxWidth(), color = C.Mint, outlined = true, icon = Ic.Table) {
                runCatching { ReportImage.shareCsv(context, m) }.onFailure { vm.message.value = "יצירת הקובץ נכשלה" }
            }
        }
    }
}
