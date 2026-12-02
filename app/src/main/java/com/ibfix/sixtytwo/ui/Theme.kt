package com.ibfix.sixtytwo.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.ibfix.sixtytwo.R

object C {
    val Bg = Color(0xFF14121F)
    val Card = Color(0xFF1E1B2E)
    val CardHi = Color(0xFF272339)
    val Track = Color(0xFF2A263D)
    val Mint = Color(0xFF3DDC97)
    val Coral = Color(0xFFFF6B5E)
    val Gold = Color(0xFFFFC857)
    val Text = Color(0xFFFFFFFF)
    val Sub = Color(0xFFC9C2E0)
    val Dim = Color(0xFF6E6886)
    val Ink = Color(0xFF14121F)
}

val Heebo = FontFamily(
    Font(R.font.heebo_regular, FontWeight.Normal),
    Font(R.font.heebo_medium, FontWeight.Medium),
    Font(R.font.heebo_bold, FontWeight.Bold),
    Font(R.font.heebo_black, FontWeight.Black),
)

fun heebo(size: Int, weight: FontWeight = FontWeight.Normal, color: Color = C.Text) =
    TextStyle(fontFamily = Heebo, fontSize = size.sp, fontWeight = weight, color = color)

@Composable
fun SixtyTwoTheme(content: @Composable () -> Unit) {
    val scheme = darkColorScheme(
        primary = C.Gold,
        onPrimary = C.Ink,
        secondary = C.Mint,
        onSecondary = C.Ink,
        tertiary = C.Coral,
        background = C.Bg,
        onBackground = C.Text,
        surface = C.Card,
        onSurface = C.Text,
        surfaceVariant = C.CardHi,
        onSurfaceVariant = C.Sub,
        surfaceContainerHigh = C.Card,
        surfaceContainerHighest = C.CardHi,
        surfaceContainer = C.Card,
        outline = C.Dim,
        error = C.Coral,
    )
    val base = MaterialTheme.typography
    val typography = base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = Heebo),
        displayMedium = base.displayMedium.copy(fontFamily = Heebo),
        displaySmall = base.displaySmall.copy(fontFamily = Heebo),
        headlineLarge = base.headlineLarge.copy(fontFamily = Heebo),
        headlineMedium = base.headlineMedium.copy(fontFamily = Heebo),
        headlineSmall = base.headlineSmall.copy(fontFamily = Heebo),
        titleLarge = base.titleLarge.copy(fontFamily = Heebo),
        titleMedium = base.titleMedium.copy(fontFamily = Heebo),
        titleSmall = base.titleSmall.copy(fontFamily = Heebo),
        bodyLarge = base.bodyLarge.copy(fontFamily = Heebo),
        bodyMedium = base.bodyMedium.copy(fontFamily = Heebo),
        bodySmall = base.bodySmall.copy(fontFamily = Heebo),
        labelLarge = base.labelLarge.copy(fontFamily = Heebo),
        labelMedium = base.labelMedium.copy(fontFamily = Heebo),
        labelSmall = base.labelSmall.copy(fontFamily = Heebo),
    )
    MaterialTheme(colorScheme = scheme, typography = typography) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl, content = content)
    }
}
