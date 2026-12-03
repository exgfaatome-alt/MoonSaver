package com.moonsaver.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Night = Color(0xFF080B16)
val NightDeep = Color(0xFF0D1330)
val CardTop = Color(0xFF1A2240)
val CardBottom = Color(0xFF121830)
val Moon = Color(0xFF9DB8FF)
val Lavender = Color(0xFFB79CFF)
val Mint = Color(0xFF4FE3B0)
val Amber = Color(0xFFFFC65C)
val Coral = Color(0xFFFF6B7A)
val Sky = Color(0xFF5CC8FF)
val TextMain = Color(0xFFE7EBFA)
val TextDim = Color(0xFF8A93B0)

private val MoonColors = darkColorScheme(
    primary = Moon,
    onPrimary = Night,
    secondary = Lavender,
    onSecondary = Night,
    tertiary = Mint,
    background = Night,
    onBackground = TextMain,
    surface = CardBottom,
    onSurface = TextMain,
    surfaceVariant = CardTop,
    onSurfaceVariant = TextDim,
    surfaceContainer = CardBottom,
    surfaceContainerLow = CardBottom,
    surfaceContainerHigh = CardTop,
    surfaceContainerHighest = CardTop,
    outline = Color(0xFF39425F),
    error = Coral,
)

@Composable
fun MoonSaverTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = MoonColors, typography = Typography(), content = content)
}

fun levelColor(level: Int): Color = when {
    level <= 15 -> Coral
    level <= 40 -> Amber
    else -> Mint
}

fun tempColor(t: Float): Color = when {
    t >= 42f -> Coral
    t >= 37f -> Amber
    else -> Sky
}
