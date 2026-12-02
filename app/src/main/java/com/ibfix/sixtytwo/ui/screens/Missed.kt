package com.ibfix.sixtytwo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ibfix.sixtytwo.domain.DayType
import com.ibfix.sixtytwo.domain.He
import com.ibfix.sixtytwo.ui.C
import com.ibfix.sixtytwo.ui.CardShape
import com.ibfix.sixtytwo.ui.DecoLayer
import com.ibfix.sixtytwo.ui.MainVm
import com.ibfix.sixtytwo.ui.PillButton
import com.ibfix.sixtytwo.ui.TimePickerDialog
import com.ibfix.sixtytwo.ui.heebo
import java.time.LocalDate

/** "ביום X לא נרשם כלום. מה היה?" */
@Composable
fun MissedDayDialog(vm: MainVm, date: LocalDate, dailyTarget: Long) {
    var start by remember(date) { mutableStateOf<Int?>(null) }
    var picking by remember(date) { mutableStateOf(false) }
    var err by remember(date) { mutableStateOf<String?>(null) }

    if (!picking) {
        Dialog(onDismissRequest = { vm.missedLater() }) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.clip(CardShape).background(C.Card).testTag("missed_dialog")) {
                    DecoLayer(size = 160, x = -10, y = 40)
                    Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("ב${He.fullDate(date)} לא נרשם כלום. מה היה?", style = heebo(22, FontWeight.Black))
                        PillButton("עבדתי", Modifier.fillMaxWidth(), color = C.Mint) { picking = true }
                        PillButton("חופשה", Modifier.fillMaxWidth(), outlined = true) { vm.answerMissed(date, DayType.VACATION) }
                        PillButton("מחלה", Modifier.fillMaxWidth(), outlined = true) { vm.answerMissed(date, DayType.SICK) }
                        PillButton("חג", Modifier.fillMaxWidth(), outlined = true) { vm.answerMissed(date, DayType.HOLIDAY) }
                        PillButton("אחר כך", Modifier.fillMaxWidth(), color = C.Sub, outlined = true) { vm.missedLater() }
                    }
                }
            }
        }
    } else {
        val s = start
        TimePickerDialog(
            title = if (s == null) "מתי נכנסת?" else "מתי יצאת?",
            initialMinutes = s?.let { (it + (dailyTarget / 60_000).toInt()).coerceAtMost(23 * 60 + 59) } ?: (8 * 60),
            error = err,
            onDismiss = { picking = false; start = null; err = null },
            onConfirm = { m ->
                if (s == null) {
                    start = m; err = null
                } else if (m <= s) {
                    err = "היציאה חייבת להיות אחרי הכניסה"
                } else {
                    vm.answerMissedWorked(date, atMinutes(date, s), atMinutes(date, m))
                    picking = false; start = null; err = null
                }
            },
        )
    }
}
