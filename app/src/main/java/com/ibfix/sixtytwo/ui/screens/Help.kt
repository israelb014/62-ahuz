package com.ibfix.sixtytwo.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ibfix.sixtytwo.ui.C
import com.ibfix.sixtytwo.ui.Ic
import com.ibfix.sixtytwo.ui.MainVm
import com.ibfix.sixtytwo.ui.PCard
import com.ibfix.sixtytwo.ui.PillButton
import com.ibfix.sixtytwo.ui.ScreenHeader
import com.ibfix.sixtytwo.ui.Screen
import com.ibfix.sixtytwo.ui.heebo
import java.time.YearMonth

private data class Tip(val q: String, val a: String, val go: ((MainVm) -> Unit)? = null)

private val report: (MainVm) -> Unit = { vm -> vm.go(Screen.Report(YearMonth.from(vm.today))) }
private val settings: (MainVm) -> Unit = { vm -> vm.go(Screen.Settings) }

private val TIPS = listOf(
    Tip("הגעתי לעבודה, מה לוחצים?", "לוחצים על העיגול הירוק \"נכנסתי\". השעה נרשמת לבד."),
    Tip("סיימתי לעבוד, מה לוחצים?", "לוחצים על העיגול האדום \"יצאתי\". זהו, היום נשמר."),
    Tip("לחצתי בטעות", "אין בעיה. מיד אחרי הלחיצה מופיע למטה כפתור \"בטל\" לכמה שניות."),
    Tip("השעה שנרשמה לא נכונה", "לוחצים לחיצה ארוכה על העיגול שכבר סומן, ובוחרים את השעה הנכונה."),
    Tip("שכחתי ללחוץ יצאתי", "קורה. בפעם הבאה שתפתחי את האפליקציה היא תשאל אותך מתי יצאת."),
    Tip(
        "הייתי בחופשה, במחלה או בחג",
        "האפליקציה תשאל אותך על זה לבד, ביום שלא נרשם בו כלום. אפשר גם בדוח החודשי: לוחצים על היום ובוחרים.",
        report,
    ),
    Tip("שכחתי לסמן יום שלם", "בדוח החודשי יש כפתור \"הוסף יום\". בוחרים את התאריך ואת השעות.", report),
    Tip("כמה עבדתי החודש?", "בדוח החודשי רואים כמה עבדת החודש, וגם כל יום בנפרד.", report),
    Tip(
        "מה אומרים האחוזים?",
        "100% ביום זה יום עבודה מלא שלך. 100% בחודש זה כל השעות שאת אמורה לעבוד בחודש.",
    ),
    Tip("איך מגבים?", "בהגדרות לוחצים על \"גבה עכשיו\" ושומרים את הקובץ, למשל בגוגל דרייב.", settings),
    Tip("איך משנים תזכורות?", "בהגדרות אפשר להדליק תזכורת לכניסה וליציאה ולבחור שעה.", settings),
)

@Composable
fun HelpScreen(vm: MainVm) {
    LazyColumn(Modifier.fillMaxSize()) {
        item { ScreenHeader("איך עושים מה", onBack = { vm.back() }) }
        itemsIndexed(TIPS) { i, t ->
            PCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(34.dp).clip(CircleShape).background(C.Gold.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) { Text("${i + 1}", style = heebo(16, FontWeight.Black, C.Gold)) }
                    Spacer(Modifier.width(12.dp))
                    Text(t.q, style = heebo(20, FontWeight.Black), modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Text(t.a, style = heebo(17, color = C.Sub))
                t.go?.let { go ->
                    Spacer(Modifier.height(14.dp))
                    PillButton("קחי אותי לשם", color = C.Mint, outlined = true, icon = Ic.ChevronLeft) { go(vm) }
                }
            }
        }
        item { VSpace(90) }
    }
}

/** בועה חד-פעמית ליד סימן השאלה. נעלמת בלחיצה בכל מקום. */
@Composable
fun BoxScope.HelpHint(onDismiss: () -> Unit) {
    Box(
        Modifier.matchParentSize().testTag("help_hint")
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
    ) {
        // כפתור העזרה נמצא שני משמאל בסרגל העליון: 16 + 48 + 8 = 72dp, מרכזו ב-96dp
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(Modifier.align(AbsoluteAlignment.TopLeft).absoluteOffset(x = 40.dp, y = 62.dp)) {
            Canvas(Modifier.absoluteOffset(x = 46.dp).size(20.dp, 10.dp)) {
                val p = Path().apply {
                    moveTo(size.width / 2, 0f); lineTo(size.width, size.height); lineTo(0f, size.height); close()
                }
                drawPath(p, C.Gold)
            }
            Text(
                "לא בטוחה מה לעשות? לחצי כאן",
                style = heebo(17, FontWeight.Black, C.Ink).copy(textDirection = TextDirection.Rtl, textAlign = TextAlign.Right),
                modifier = Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(18.dp)).background(C.Gold)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        }
    }
}
