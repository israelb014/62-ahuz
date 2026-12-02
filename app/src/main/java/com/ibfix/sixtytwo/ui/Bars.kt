package com.ibfix.sixtytwo.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** הודעה תחתונה ל-10 שניות עם "בטל", והודעות קצרות */
@Composable
fun BoxScope.MessageBar(vm: MainVm) {
    val undo by vm.undo.collectAsState()
    val message by vm.message.collectAsState()
    LaunchedEffect(undo?.token) {
        val u = undo ?: return@LaunchedEffect
        delay(10_000)
        vm.clearUndo(u.token)
    }
    LaunchedEffect(message) {
        if (message != null) {
            delay(3_500)
            vm.message.value = null
        }
    }
    Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp)) {
        AnimatedVisibility(
            visible = undo != null || message != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            val u = undo
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(C.CardHi)
                    .padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (u != null) {
                    Countdown(u.token)
                    Spacer(Modifier.width(12.dp))
                }
                Text(
                    u?.message ?: message.orEmpty(),
                    style = heebo(16, FontWeight.Bold),
                    modifier = Modifier.weight(1f).padding(vertical = 10.dp),
                )
                if (u != null) {
                    Text(
                        "בטל",
                        style = heebo(16, FontWeight.Black, C.Gold),
                        modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable { vm.runUndo() }
                            .padding(horizontal = 16.dp, vertical = 10.dp).testTag("undo"),
                    )
                }
            }
        }
    }
}

/** טבעת קטנה שמתרוקנת במשך 10 השניות של הביטול */
@Composable
private fun Countdown(token: Long) {
    val a = remember(token) { Animatable(1f) }
    LaunchedEffect(token) { a.animateTo(0f, tween(10_000, easing = LinearEasing)) }
    Canvas(Modifier.size(28.dp)) {
        val sw = 3.dp.toPx()
        val d = size.minDimension - sw
        val tl = Offset(sw / 2, sw / 2)
        drawArc(C.Track, 0f, 360f, false, tl, Size(d, d), style = Stroke(sw))
        drawArc(C.Gold, -90f, 360f * a.value, false, tl, Size(d, d), style = Stroke(sw, cap = StrokeCap.Round))
    }
}
