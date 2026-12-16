package com.glassmusic.app.data.settings

import com.glassmusic.app.model.AppLanguage
import com.glassmusic.app.model.ControlStyle
import com.glassmusic.app.model.HomeScreen
import com.glassmusic.app.model.LightingColorMode
import com.glassmusic.app.model.SongSort

data class CustomThemeColors(
    val accent: Long = 0xFF76C7FF,
    val primaryLight: Long = 0xFF7DD3FC,
    val secondaryLight: Long = 0xFFC084FC,
)

data class PlaybackPrefs(
    val shuffle: Boolean = false,
    val repeatMode: Int = 0,
    val restoreOnLaunch: Boolean = true,
)

data class VisualPrefs(
    val accentColor: Long = 0xFF76C7FF,
    val glassTransparency: Float = 0.56f,
    val frostIntensity: Float = 0.72f,
    val backgroundBlur: Float = 0.68f,
    val glassReflections: Float = 0.65f,
    val edgeHighlights: Float = 0.7f,
    val glowIntensity: Float = 0.55f,
    val cornerRoundness: Float = 0.62f,
    val animationSpeed: Float = 0.6f,
    val animationIntensity: Float = 0.65f,
    val lightingMovement: Float = 0.55f,
    val typographyScale: Float = 1f,
    val controlStyle: ControlStyle = ControlStyle.COMBINED,
    val themeId: String = "dark_glass",
    val themeName: String = "Dark Glass",
)

data class LightingPrefs(
    val enabled: Boolean = true,
    val intensity: Float = 0.7f,
    val speed: Float = 0.45f,
    val visibility: Float = 0.75f,
    val effects: Boolean = true,
    val colorMode: LightingColorMode = LightingColorMode.AUTOMATIC,
    val primaryColor: Long = 0xFF7DD3FC,
    val secondaryColor: Long = 0xFFC084FC,
)

data class DisplayPrefs(
    val autoRotate: Boolean = true,
    val showVisualizer: Boolean = true,
    val landscapeAlwaysOn: Boolean = false,
    val clock24Hour: Boolean = true,
)

data class LibraryPrefs(
    val sort: SongSort = SongSort.TITLE,
    val ascending: Boolean = true,
)

data class HomePrefs(
    val startScreen: HomeScreen = HomeScreen.NOW_PLAYING,
    val customShowRecent: Boolean = true,
    val customShowFavorites: Boolean = true,
    val customShowPlaylists: Boolean = true,
    val customShowVisualizer: Boolean = true,
)

data class AppSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val visual: VisualPrefs = VisualPrefs(),
    val lighting: LightingPrefs = LightingPrefs(),
    val display: DisplayPrefs = DisplayPrefs(),
    val playback: PlaybackPrefs = PlaybackPrefs(),
    val library: LibraryPrefs = LibraryPrefs(),
    val home: HomePrefs = HomePrefs(),
    val lastSongId: Long = -1L,
    val lastPositionMs: Long = 0L,
)

data class SavedTheme(
    val id: String,
    val name: String,
    val visual: VisualPrefs,
    val lighting: LightingPrefs,
)
