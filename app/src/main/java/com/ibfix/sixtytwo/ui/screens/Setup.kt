package com.ibfix.sixtytwo.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ibfix.sixtytwo.domain.DEFAULT_WORK_DAYS
import com.ibfix.sixtytwo.ui.C
import com.ibfix.sixtytwo.ui.DecoPercent
import com.ibfix.sixtytwo.ui.MainVm
import com.ibfix.sixtytwo.ui.PCard
import com.ibfix.sixtytwo.ui.PercentText
import com.ibfix.sixtytwo.ui.PillButton
import com.ibfix.sixtytwo.ui.glow
import com.ibfix.sixtytwo.ui.heebo

/** מסך הקמה - בהפעלה הראשונה בלבד */
@Composable
fun SetupScreen(vm: MainVm, onDone: () -> Unit) {
    var percent by remember { mutableIntStateOf(62) }
    var hours by remember { mutableIntStateOf(113) }
    var days by remember { mutableStateOf(DEFAULT_WORK_DAYS) }
    Box(Modifier.fillMaxSize()) {
        DecoPercent(Modifier.align(Alignment.TopStart).offset(x = (-30).dp, y = (-40).dp), size = 300, alpha = 0.035f)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            VSpace(24)
            Box(Modifier.glow(C.Gold, 0.25f, 0.9f)) { PercentText(percent, 96, color = C.Gold) }
            Text("ברוכה הבאה", style = heebo(30, FontWeight.Black))
            Text("שלוש הגדרות קטנות ומתחילים", style = heebo(17, color = C.Sub))
            VSpace(24)
            PCard(Modifier.fillMaxWidth()) {
                Label("אחוז משרה")
                NumberStepper(percent, 1..100, "%", { percent = it })
            }
            VSpace(12)
            PCard(Modifier.fillMaxWidth()) {
                Label("שעות תקן בחודש")
                NumberStepper(hours, 1..300, "ש׳", { hours = it })
            }
            VSpace(12)
            PCard(Modifier.fillMaxWidth()) {
                Label("ימי עבודה")
                WorkDaysPicker(days) { days = it }
            }
            VSpace(28)
            PillButton("יאללה", Modifier.fillMaxWidth().testTag("setup_go"), enabled = days.isNotEmpty()) {
                val now = System.currentTimeMillis()
                vm.saveSettings {
                    it.copy(percent = percent, monthlyHours = hours.toDouble(), workDays = days, setupDone = true, setupMillis = now)
                }
                onDone()
            }
            VSpace(24)
        }
    }
}
