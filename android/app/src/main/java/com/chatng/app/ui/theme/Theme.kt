package com.chatng.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val ChatNgBlue = Color(0xFF1463F3)
val ChatNgBlueDark = Color(0xFF0B4CC4)
val ChatNgBlueSoft = Color(0xFFEAF2FF)
val ChatNgTeal = Color(0xFF10B981)
val ChatNgRed = Color(0xFFEF4444)

val LightBg = Color(0xFFFFFFFF)
val LightSurface = Color(0xFFF3F6FB)
val LightBorder = Color(0xFFE2E8F0)
val LightTextPrimary = Color(0xFF0F172A)
val LightTextSecondary = Color(0xFF64748B)

val DarkBg = Color(0xFF0B1120)
val DarkSurface = Color(0xFF162033)
val DarkBorder = Color(0xFF26334D)
val DarkTextPrimary = Color(0xFFF8FAFC)
val DarkTextSecondary = Color(0xFF94A3B8)

private val LightColors = lightColorScheme(
    primary = ChatNgBlue,
    onPrimary = Color.White,
    secondary = ChatNgTeal,
    onSecondary = Color.White,
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightBg,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurface,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    error = ChatNgRed
)

private val DarkColors = darkColorScheme(
    primary = ChatNgBlue,
    onPrimary = Color.White,
    secondary = ChatNgTeal,
    onSecondary = Color.White,
    background = DarkBg,
    onBackground = DarkTextPrimary,
    surface = DarkBg,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    error = ChatNgRed
)

private val ChatNgTypography = Typography(
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun ChatNgTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = ChatNgTypography,
        content = content
    )
}
