package com.glassmusic.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.glassmusic.app.data.settings.LightingPrefs
import com.glassmusic.app.data.settings.VisualPrefs
import com.glassmusic.app.playback.PlaybackSnapshot

val LocalVisualPrefs = compositionLocalOf { VisualPrefs() }
val LocalLightingPrefs = compositionLocalOf { LightingPrefs() }
val LocalPlaybackSnapshot = compositionLocalOf { PlaybackSnapshot() }

object GlassColors {
    val BackgroundTop = Color(0xFF070B16)
    val BackgroundMid = Color(0xFF0C1226)
    val BackgroundBottom = Color(0xFF05070F)
    val GlassTint = Color(0xCCFFFFFF)
    val GlassStroke = Color(0x40FFFFFF)
    val GlassReflection = Color(0x33FFFFFF)
    val TextPrimary = Color(0xFFF4F8FF)
    val TextSecondary = Color(0xB8D7E3FF)
    val TextMuted = Color(0x80B9C8E6)
    val Danger = Color(0xFFFF6B8A)
    val Success = Color(0xFF7CE8B5)
}

@Composable
fun GlassMusicTheme(
    visual: VisualPrefs,
    lighting: LightingPrefs,
    playback: PlaybackSnapshot,
    content: @Composable () -> Unit,
) {
    val accent = Color(visual.accentColor)
    val base = darkColorScheme(
        primary = accent,
        onPrimary = Color(0xFF071018),
        secondary = Color(lighting.secondaryColor),
        onSecondary = Color(0xFF10071A),
        tertiary = Color(lighting.primaryColor),
        background = GlassColors.BackgroundTop,
        onBackground = GlassColors.TextPrimary,
        surface = Color(0xFF121A30),
        onSurface = GlassColors.TextPrimary,
        surfaceVariant = Color(0xFF1A2440),
        onSurfaceVariant = GlassColors.TextSecondary,
        error = GlassColors.Danger,
    )
    val scale = visual.typographyScale.coerceIn(0.85f, 1.25f)
    val typography = Typography(
        displayLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Light, fontSize = (34 * scale).sp),
        headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = (24 * scale).sp),
        titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = (19 * scale).sp),
        titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = (16 * scale).sp),
        titleSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = (14 * scale).sp),
        bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = (15 * scale).sp, lineHeight = (22 * scale).sp),
        bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = (13 * scale).sp, lineHeight = (19 * scale).sp),
        bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = (12 * scale).sp, lineHeight = (17 * scale).sp),
        labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = (13 * scale).sp),
        labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = (12 * scale).sp),
        labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = (11 * scale).sp),
    )
    CompositionLocalProvider(
        LocalVisualPrefs provides visual,
        LocalLightingPrefs provides lighting,
        LocalPlaybackSnapshot provides playback,
    ) {
        MaterialTheme(colorScheme = base, typography = typography, content = content)
    }
}
