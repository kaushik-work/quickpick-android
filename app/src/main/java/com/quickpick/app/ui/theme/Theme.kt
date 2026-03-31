package com.quickpick.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Purple = Color(0xFF8B5CF6)
val Yellow = Color(0xFFF59E0B)
val Green = Color(0xFF84CC16)

val ETAFast = Color(0xFF4ADE80)
val ETAMedium = Color(0xFFFACC15)
val ETASlow = Color(0xFF94A3B8)
val ETAUnavailable = Color(0xFFF87171)

val OverlayBg = Color(0xF21C1C1E)
val OverlayBorder = Color(0x14FFFFFF)
val TextPrimary = Color(0xFFFFFFFF)
val TextMuted = Color(0xFF4B5563)

private val DarkColors = darkColorScheme(
    background = Color.Black,
    surface = OverlayBg,
    primary = Purple,
)

@Composable
fun QuickPickTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}
