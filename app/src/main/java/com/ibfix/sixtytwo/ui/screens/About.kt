package com.ibfix.sixtytwo.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ibfix.sixtytwo.update.Updater
import com.ibfix.sixtytwo.ui.C
import com.ibfix.sixtytwo.ui.ConfirmDialog
import com.ibfix.sixtytwo.ui.DecoPercent
import com.ibfix.sixtytwo.ui.Ic
import com.ibfix.sixtytwo.ui.MainVm
import com.ibfix.sixtytwo.ui.PercentText
import com.ibfix.sixtytwo.ui.PillButton
import com.ibfix.sixtytwo.ui.Ring
import com.ibfix.sixtytwo.ui.ScreenHeader
import com.ibfix.sixtytwo.ui.UpdateState
import com.ibfix.sixtytwo.ui.glow
import com.ibfix.sixtytwo.ui.heebo

@Composable
fun AboutScreen(vm: MainVm) {
    val st by vm.update.collectAsState()
    Box(Modifier.fillMaxSize()) {
        DecoPercent(Modifier.align(Alignment.BottomStart).offset(x = (-40).dp, y = 60.dp), size = 340, alpha = 0.035f)
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            ScreenHeader("על האפליקציה", onBack = { vm.back() })
            Spacer(Modifier.size(30.dp))
            Box(Modifier.glow(C.Gold, 0.28f, 0.9f)) { PercentText(62, 120, color = C.Gold) }
            Text("62 אחוז", style = heebo(34, FontWeight.Black))
            Text("גרסה ${Updater.currentVersion}", style = heebo(17, FontWeight.Medium, C.Sub))
            Spacer(Modifier.size(30.dp))
            Column(Modifier.padding(horizontal = 24.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                when (val s = st) {
                    is UpdateState.Downloading -> {
                        Ring(s.progress, 110.dp, 10.dp) {
                            PercentText((s.progress * 100).toInt(), 28)
                        }
                        Text("מורידה את גרסה ${s.info.version}", style = heebo(16, color = C.Sub))
                    }
                    is UpdateState.Available -> PillButton("עדכון לגרסה ${s.info.version}", Modifier.fillMaxWidth(), color = C.Mint, icon = Ic.Download) {
                        vm.installUpdate(s.info)
                    }
                    else -> {
                        PillButton(
                            if (st == UpdateState.Checking) "בודקת…" else "בדוק עדכון",
                            Modifier.fillMaxWidth(), icon = Ic.Refresh, enabled = st != UpdateState.Checking,
                        ) { vm.checkUpdate() }
                        Spacer(Modifier.size(10.dp))
                        when (st) {
                            UpdateState.UpToDate -> Text("יש לך את הגרסה העדכנית", style = heebo(16, FontWeight.Medium, C.Mint))
                            UpdateState.Failed -> Text("אין חיבור כרגע, נסי שוב מאוחר יותר", style = heebo(16, FontWeight.Medium, C.Coral), textAlign = TextAlign.Center)
                            else -> Unit
                        }
                    }
                }
            }
            Box(Modifier.weight(1f))
            Row(Modifier.padding(bottom = 40.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("נבנה באהבה לשרית", style = heebo(18, FontWeight.Bold, C.Sub))
                Spacer(Modifier.width(8.dp))
                Icon(Ic.Heart, null, tint = C.Coral, modifier = Modifier.size(22.dp))
            }
        }
    }
}

/** חלון "גרסה חדשה" שמופיע בפתיחת האפליקציה */
@Composable
fun UpdateDialog(vm: MainVm) {
    val show by vm.showUpdateDialog.collectAsState()
    val st by vm.update.collectAsState()
    val info = (st as? UpdateState.Available)?.info ?: return
    if (!show) return
    ConfirmDialog(
        title = "גרסה ${info.version} זמינה",
        text = "אפשר לעדכן עכשיו. כל הנתונים נשמרים.",
        confirm = "עדכון",
        cancel = "אחר כך",
        onDismiss = { vm.showUpdateDialog.value = false },
        onConfirm = {
            vm.showUpdateDialog.value = false
            vm.goHome()
            vm.go(com.ibfix.sixtytwo.ui.Screen.About)
            vm.installUpdate(info)
        },
    )
}
