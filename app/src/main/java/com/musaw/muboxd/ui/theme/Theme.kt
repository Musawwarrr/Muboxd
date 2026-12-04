package com.musaw.muboxd.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Amber = Color(0xFFF0B429)
val AmberDim = Color(0xFFB98A1C)
val Ink = Color(0xFF000000)
val Surface = Color(0xFF000000)
val SurfaceRaised = Color(0xFF1B1E25)
val SurfaceHigh = Color(0xFF23272F)
val TextPrimary = Color(0xFFE8E9EC)
val TextMuted = Color(0xFF9AA0A9)
val Hairline = Color(0xFF2A2E37)
val Danger = Color(0xFFF2B8B5)

private val AppColors = darkColorScheme(
    primary = Amber,
    onPrimary = Color(0xFF1C1403),
    primaryContainer = Color(0xFF3B2C08),
    onPrimaryContainer = Color(0xFFFFE2A8),
    secondary = Color(0xFF9FB3C8),
    onSecondary = Color(0xFF0B1620),
    secondaryContainer = Color(0xFF243040),
    onSecondaryContainer = Color(0xFFD6E4F0),
    background = Ink,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceHigh,
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = Ink,
    surfaceContainerLow = Surface,
    surfaceContainer = SurfaceRaised,
    surfaceContainerHigh = SurfaceHigh,
    surfaceContainerHighest = Color(0xFF2B3039),
    outline = Hairline,
    outlineVariant = Color(0xFF22252C),
    error = Danger,
    onError = Color(0xFF3A0A08),
    errorContainer = Color(0xFF4A1512),
    onErrorContainer = Color(0xFFFFDAD6),
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp,
    ),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun MuboxdTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
