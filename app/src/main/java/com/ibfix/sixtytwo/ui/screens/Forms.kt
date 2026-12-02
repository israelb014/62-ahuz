package com.ibfix.sixtytwo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.ibfix.sixtytwo.domain.He
import com.ibfix.sixtytwo.ui.C
import com.ibfix.sixtytwo.ui.Ic
import com.ibfix.sixtytwo.ui.heebo
import java.time.DayOfWeek
import kotlin.math.roundToInt

/** שדה מספר עם פלוס ומינוס */
@Composable
fun NumberStepper(
    value: Int,
    range: IntRange,
    suffix: String,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var text by remember { mutableStateOf(value.toString()) }
    LaunchedEffect(value) { if (text.toIntOrNull() != value) text = value.toString() }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        StepButton(Ic.Plus) { (value + 1).coerceIn(range).let(onChange) }
        val dir = if (suffix == "%") androidx.compose.ui.unit.LayoutDirection.Ltr else androidx.compose.ui.unit.LayoutDirection.Rtl
        androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides dir) {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.Bottom) {
            BasicTextField(
                value = text,
                onValueChange = { t ->
                    val clean = t.filter { it.isDigit() }.take(3)
                    text = clean
                    clean.toIntOrNull()?.let { if (it in range) onChange(it) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = heebo(40, FontWeight.Black).copy(textAlign = TextAlign.Center, textDirection = TextDirection.Ltr),
                cursorBrush = SolidColor(C.Gold),
                modifier = Modifier.width(IntrinsicSize.Min).widthIn(min = 40.dp),
            )
            Text(suffix, style = heebo(20, FontWeight.Black, C.Gold), modifier = Modifier.padding(bottom = 8.dp))
        }
        }
        StepButton(Ic.Minus) { (value - 1).coerceIn(range).let(onChange) }
    }
}

@Composable
private fun StepButton(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(
        Modifier.size(48.dp).clip(CircleShape).background(C.Track).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = C.Text, modifier = Modifier.size(22.dp)) }
}

@Composable
fun WorkDaysPicker(days: Set<DayOfWeek>, onChange: (Set<DayOfWeek>) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        He.WEEK.forEach { d ->
            val on = d in days
            Box(
                Modifier.weight(1f).aspectRatio(1f).clip(CircleShape)
                    .background(if (on) C.Gold else C.Bg)
                    .border(1.5.dp, if (on) C.Gold else C.Track, CircleShape)
                    .clickable { onChange(if (on) days - d else days + d) },
                contentAlignment = Alignment.Center,
            ) {
                Text(He.dayLetter(d), style = heebo(18, FontWeight.Black, if (on) C.Ink else C.Sub))
            }
        }
    }
}

@Composable
fun Label(text: String, modifier: Modifier = Modifier) {
    Text(text, style = heebo(15, FontWeight.Bold, C.Sub), modifier = modifier.padding(bottom = 8.dp))
}

@Composable
fun SwitchRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit, subtitle: String? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = heebo(18, FontWeight.Bold))
            if (subtitle != null) Text(subtitle, style = heebo(14, color = C.Sub))
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = C.Ink, checkedTrackColor = C.Gold,
                uncheckedThumbColor = C.Sub, uncheckedTrackColor = C.Bg, uncheckedBorderColor = C.Track,
            ),
        )
    }
}

@Composable
fun TimeChip(minutes: Int, enabled: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(14.dp)).background(C.Bg).border(1.dp, C.Track, RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Ic.Clock, null, tint = if (enabled) C.Gold else C.Dim, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(He.clockMinutes(minutes), style = heebo(18, FontWeight.Black, if (enabled) C.Text else C.Dim))
    }
}

fun hoursInt(h: Double): Int = h.roundToInt()

@Composable
fun VSpace(h: Int) = Spacer(Modifier.height(h.dp))
