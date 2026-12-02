package com.ibfix.sixtytwo.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ibfix.sixtytwo.domain.Calc

val CardShape = RoundedCornerShape(24.dp)

/** זוהר רדיאלי עדין מאחורי האלמנט */
fun Modifier.glow(color: Color, alpha: Float = 0.18f, radiusFactor: Float = 0.75f) = drawBehind {
    val r = size.maxDimension * radiusFactor
    drawCircle(
        brush = Brush.radialGradient(listOf(color.copy(alpha = alpha), Color.Transparent), center = center, radius = r),
        radius = r,
        center = center,
    )
}

/** אחוז גדול: המספר בלבן וסימן האחוז בזהב */
@Composable
fun PercentText(
    value: Int,
    size: Int,
    modifier: Modifier = Modifier,
    color: Color = C.Text,
    pctColor: Color = C.Gold,
    prefix: String = "",
) {
    Text(
        text = buildAnnotatedString {
            append(prefix + value.toString())
            withStyle(SpanStyle(color = pctColor, fontSize = (size * 0.6f).sp)) { append("%") }
        },
        style = heebo(size, FontWeight.Black, color).copy(textDirection = TextDirection.Ltr, lineHeight = (size * 1.05f).sp),
        modifier = modifier,
    )
}

@Composable
fun SignedPercentText(text: String, size: Int, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = buildAnnotatedString {
            append(text)
            withStyle(SpanStyle(fontSize = (size * 0.6f).sp)) { append("%") }
        },
        style = heebo(size, FontWeight.Black, color).copy(textDirection = TextDirection.Ltr),
        modifier = modifier,
    )
}

/** כרטיס ברדיוס 24 עם סימן אחוז ענק וכמעט שקוף ברקע */
@Composable
fun PCard(
    modifier: Modifier = Modifier,
    deco: Boolean = true,
    color: Color = C.Card,
    border: BorderStroke? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    var m = modifier.clip(CardShape).background(color)
    if (border != null) m = m.border(border, CardShape)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Box(m) {
        if (deco) DecoLayer()
        Column(Modifier.padding(18.dp), content = content)
    }
}

/** סימן אחוז ענק כשכבת רקע שלא משפיעה על גודל הכרטיס */
@Composable
fun BoxScope.DecoLayer(size: Int = 120, alpha: Float = 0.05f, x: Int = -14, y: Int = 34) {
    Box(Modifier.matchParentSize(), contentAlignment = Alignment.BottomStart) {
        DecoPercent(Modifier.wrapContentSize(unbounded = true, align = Alignment.BottomStart).offset(x = x.dp, y = y.dp), size, alpha)
    }
}

@Composable
fun DecoPercent(modifier: Modifier = Modifier, size: Int = 120, alpha: Float = 0.05f) {
    Text("%", style = heebo(size, FontWeight.Black, C.Text.copy(alpha = alpha)), modifier = modifier)
}

/** טבעת התקדמות עגולה ומונפשת */
@Composable
fun Ring(
    progress: Float,
    size: Dp,
    stroke: Dp,
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(C.Mint, C.Gold),
    track: Color = C.Track,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(progress) {
        anim.animateTo(progress.coerceIn(0f, 1f), tween(900, easing = FastOutSlowInEasing))
    }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val sw = stroke.toPx()
            val d = this.size.minDimension - sw
            val tl = Offset((this.size.width - d) / 2, (this.size.height - d) / 2)
            drawArc(track, 0f, 360f, false, tl, Size(d, d), style = Stroke(sw))
            val p = anim.value
            if (p > 0f) {
                rotate(-90f) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            0f to colors.first(), (p * 0.999f).coerceAtLeast(0.01f) to colors.last(), 1f to colors.last(),
                            center = center,
                        ),
                        startAngle = 0f,
                        sweepAngle = 360f * p,
                        useCenter = false,
                        topLeft = tl,
                        size = Size(d, d),
                        style = Stroke(sw, cap = StrokeCap.Round),
                    )
                }
            }
        }
        content()
    }
}

/** טבעת קטנה עם אחוז במרכז */
@Composable
fun MiniRing(percent: Double, size: Dp = 52.dp, color: Color? = null, textColor: Color = C.Text) {
    val p = (percent / 100.0).toFloat()
    val cols = when {
        color != null -> listOf(color, color)
        p >= 1f -> listOf(C.Gold, C.Gold)
        else -> listOf(C.Mint, C.Gold)
    }
    Ring(p, size, (size.value / 10f).dp, colors = cols) {
        Text(
            "${Calc.displayPercent(percent)}%",
            style = heebo((size.value / 4.2f).toInt(), FontWeight.Black, textColor).copy(textDirection = TextDirection.Ltr),
        )
    }
}

@Composable
fun RoundIconButton(icon: ImageVector, desc: String, modifier: Modifier = Modifier, size: Dp = 48.dp, onClick: () -> Unit) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(C.Card)
            .border(1.dp, C.Track, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = desc, tint = C.Sub, modifier = Modifier.size(size * 0.46f))
    }
}

@Composable
fun PillButton(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = C.Gold,
    textColor: Color = C.Ink,
    icon: ImageVector? = null,
    outlined: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(50)
    var m = modifier.height(56.dp).clip(shape)
    m = if (outlined) m.border(2.dp, color, shape) else m.background(if (enabled) color else C.Track)
    Row(
        m.clickable(enabled = enabled, onClick = onClick).padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        val tc = if (outlined) color else if (enabled) textColor else C.Dim
        if (icon != null) {
            Icon(icon, null, tint = tc, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = heebo(17, FontWeight.Bold, tc))
    }
}

@Composable
fun ScreenHeader(title: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundIconButton(Ic.Back, "חזרה", onClick = onBack)
        Spacer(Modifier.width(14.dp))
        Text(title, style = heebo(26, FontWeight.Black))
    }
}

/** פעימה עדינה לאלמנט הפעיל */
@Composable
fun pulse(): Float {
    val t = rememberInfiniteTransition(label = "pulse")
    val v by t.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse",
    )
    return v
}

/** בורר שעה בחלון. השעה מוצגת תמיד משמאל לימין (שעות:דקות). */
@Composable
fun TimePickerDialog(
    title: String,
    initialMinutes: Int,
    error: String? = null,
    dismissible: Boolean = true,
    confirmText: String = "שמירה",
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    key(title, initialMinutes) {
    val state = rememberTimePickerState(initialMinutes / 60, initialMinutes % 60, is24Hour = true)
    Dialog(
        onDismissRequest = { if (dismissible) onDismiss() },
        properties = DialogProperties(dismissOnBackPress = dismissible, dismissOnClickOutside = dismissible),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                Modifier.clip(CardShape).background(C.Card).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(title, style = heebo(22, FontWeight.Black), textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    TimePicker(state = state)
                }
                if (error != null) {
                    Text(error, style = heebo(15, FontWeight.Bold, C.Coral), textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PillButton(confirmText, Modifier.weight(1f)) { onConfirm(state.hour * 60 + state.minute) }
                    if (dismissible) PillButton("ביטול", Modifier.weight(1f), color = C.Sub, outlined = true) { onDismiss() }
                }
            }
        }
    }
    }
}

/** חלון אישור בסגנון האפליקציה */
@Composable
fun ConfirmDialog(
    title: String,
    text: String?,
    confirm: String,
    cancel: String = "ביטול",
    danger: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(Modifier.clip(CardShape).background(C.Card)) {
                DecoLayer(x = -10, y = 30)
                Column(Modifier.padding(22.dp)) {
                    Text(title, style = heebo(22, FontWeight.Black))
                    if (text != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(text, style = heebo(16, color = C.Sub))
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PillButton(confirm, Modifier.weight(1f), color = if (danger) C.Coral else C.Gold, onClick = onConfirm)
                        PillButton(cancel, Modifier.weight(1f), color = C.Sub, outlined = true, onClick = onDismiss)
                    }
                }
            }
        }
    }
}
