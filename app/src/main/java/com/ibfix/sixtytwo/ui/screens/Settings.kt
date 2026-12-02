package com.ibfix.sixtytwo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ibfix.sixtytwo.domain.He
import com.ibfix.sixtytwo.ui.C
import com.ibfix.sixtytwo.ui.Ic
import com.ibfix.sixtytwo.ui.MainVm
import com.ibfix.sixtytwo.ui.PCard
import com.ibfix.sixtytwo.ui.PillButton
import com.ibfix.sixtytwo.ui.ScreenHeader
import com.ibfix.sixtytwo.ui.TimePickerDialog
import com.ibfix.sixtytwo.ui.heebo
import java.util.concurrent.TimeUnit

@Composable
fun SettingsScreen(vm: MainVm, onBackup: () -> Unit, onRestore: () -> Unit) {
    val s by vm.settings.collectAsState()
    val now by vm.now.collectAsState()
    var pick by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("הגדרות", onBack = { vm.back() })
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PCard(Modifier.fillMaxWidth()) {
                Label("אחוז משרה")
                NumberStepper(s.percent, 1..100, "%", { v -> vm.saveSettings { it.copy(percent = v) } })
            }
            PCard(Modifier.fillMaxWidth()) {
                Label("שעות תקן בחודש")
                NumberStepper(hoursInt(s.monthlyHours), 1..300, "ש׳", { v -> vm.saveSettings { it.copy(monthlyHours = v.toDouble()) } })
            }
            PCard(Modifier.fillMaxWidth()) {
                Label("ימי עבודה")
                WorkDaysPicker(s.workDays) { d -> if (d.isNotEmpty()) vm.saveSettings { it.copy(workDays = d) } }
            }
            PCard(Modifier.fillMaxWidth()) {
                SwitchRow("תזכורת כניסה", s.reminderInOn, { v -> vm.saveSettings { it.copy(reminderInOn = v) } }, "רק בימי עבודה, אם עוד לא נכנסת")
                Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    TimeChip(s.reminderInMinutes, s.reminderInOn) { pick = "in" }
                }
                VSpace(18)
                SwitchRow("תזכורת יציאה", s.reminderOutOn, { v -> vm.saveSettings { it.copy(reminderOutOn = v) } }, "רק אם יש משמרת פתוחה")
                Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    TimeChip(s.reminderOutMinutes, s.reminderOutOn) { pick = "out" }
                }
            }
            PCard(Modifier.fillMaxWidth()) {
                SwitchRow("תזכורת גיבוי", s.backupReminderOn, { v -> vm.saveSettings { it.copy(backupReminderOn = v) } }, "כל 3 ימים ב-20:00")
                VSpace(14)
                val last = s.lastBackupMillis
                Text(
                    if (last == null) "עדיין לא גיבית" else "גיבוי אחרון: ${He.daysAgo(TimeUnit.MILLISECONDS.toDays(now - last))}",
                    style = heebo(16, FontWeight.Medium, if (last == null) C.Coral else C.Sub),
                )
                VSpace(14)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    PillButton("גבה עכשיו", Modifier.weight(1f), icon = Ic.Download, onClick = onBackup)
                    PillButton("שחזר מגיבוי", Modifier.weight(1f), color = C.Sub, outlined = true, icon = Ic.Upload, onClick = onRestore)
                }
            }
            VSpace(90)
        }
    }

    pick?.let { which ->
        TimePickerDialog(
            title = if (which == "in") "תזכורת כניסה" else "תזכורת יציאה",
            initialMinutes = if (which == "in") s.reminderInMinutes else s.reminderOutMinutes,
            onDismiss = { pick = null },
            onConfirm = { m ->
                vm.saveSettings { if (which == "in") it.copy(reminderInMinutes = m) else it.copy(reminderOutMinutes = m) }
                pick = null
            },
        )
    }
}
