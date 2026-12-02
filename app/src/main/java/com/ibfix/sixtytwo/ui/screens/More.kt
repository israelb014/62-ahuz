package com.ibfix.sixtytwo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ibfix.sixtytwo.ui.C
import com.ibfix.sixtytwo.ui.CardShape
import com.ibfix.sixtytwo.ui.DecoPercent
import com.ibfix.sixtytwo.ui.Ic
import com.ibfix.sixtytwo.ui.MainVm
import com.ibfix.sixtytwo.ui.ScreenHeader
import com.ibfix.sixtytwo.ui.Screen
import com.ibfix.sixtytwo.ui.heebo
import java.time.YearMonth

@Composable
fun MoreScreen(vm: MainVm) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("עוד", onBack = { vm.back() })
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Tile("דוח חודשי", Ic.Calendar, C.Gold, Modifier.weight(1f).testTag("tile_report")) {
                    vm.go(Screen.Report(YearMonth.from(vm.today)))
                }
                Tile("היסטוריה", Ic.History, C.Mint, Modifier.weight(1f)) { vm.go(Screen.History) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Tile("ייצוא דוח", Ic.Share, C.Coral, Modifier.weight(1f)) { vm.go(Screen.Export) }
                Tile("על האפליקציה", Ic.Info, C.Sub, Modifier.weight(1f)) { vm.go(Screen.About) }
            }
            Tile("איך משתמשים", Ic.Question, C.Mint, Modifier.fillMaxWidth(), ratio = 2.6f) { vm.go(Screen.Help) }
        }
    }
}

@Composable
private fun Tile(title: String, icon: ImageVector, accent: Color, modifier: Modifier, ratio: Float = 0.9f, onClick: () -> Unit) {
    Box(modifier.aspectRatio(ratio).clip(CardShape).background(C.Card).clickable(onClick = onClick)) {
        DecoPercent(Modifier.align(Alignment.BottomStart).offset(x = (-12).dp, y = 40.dp), size = 150, alpha = 0.05f)
        Column(Modifier.fillMaxSize().padding(18.dp)) {
            Box(
                Modifier.size(56.dp).clip(CircleShape).background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) { Icon(icon, null, tint = accent, modifier = Modifier.size(28.dp)) }
            Box(Modifier.weight(1f))
            Text(title, style = heebo(22, FontWeight.Black), modifier = Modifier.fillMaxWidth())
        }
    }
}
