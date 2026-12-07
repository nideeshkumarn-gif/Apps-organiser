package com.apporganiser.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color.White,
    background = Color(0xFFF1F2FF),
    onBackground = Color(0xFF14152B),
    surface = Color(0xFFF1F2FF),
    onSurface = Color(0xFF14152B),
    onSurfaceVariant = Color(0xFF63658A),
    surfaceContainerLow = Color(0xFFFFFFFF),
    outlineVariant = Color(0xFFDADCF5),
    error = Color(0xFFC0392B),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9DA7FF),
    onPrimary = Color(0xFF14163F),
    background = Color(0xFF090B1A),
    onBackground = Color(0xFFEDEEFF),
    surface = Color(0xFF14163A),
    onSurface = Color(0xFFEDEEFF),
    onSurfaceVariant = Color(0xFF9A9CC4),
    surfaceContainerLow = Color(0xFF1B1D46),
    outlineVariant = Color(0xFF30336E),
    error = Color(0xFFFF8A80),
)

private val AppTypography = Typography().run {
    copy(
        headlineLarge = headlineLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.8).sp),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
    )
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun OrganiserTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}

/** Soft gradient backdrop: deep indigo-to-midnight at night, pale lavender by day. */
@Composable
fun backdropBrush(): Brush =
    if (isSystemInDarkTheme()) {
        Brush.linearGradient(listOf(Color(0xFF0A0C1F), Color(0xFF181548), Color(0xFF0B1B3A)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFF6F7FF), Color(0xFFE7E9FF), Color(0xFFF1E9FF)))
    }

@Composable
fun glowColor(): Color =
    if (isSystemInDarkTheme()) Color(0xFF6D5BFF).copy(alpha = 0.28f) else Color(0xFF8B83FF).copy(alpha = 0.25f)
