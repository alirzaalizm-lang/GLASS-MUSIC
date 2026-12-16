package com.glassmusic.app.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.glassmusic.app.model.AppLanguage
import com.glassmusic.app.model.ControlStyle
import com.glassmusic.app.model.HomeScreen
import com.glassmusic.app.model.LightingColorMode
import com.glassmusic.app.model.SongSort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "glass_music_settings")

class SettingsRepository(private val context: Context) {

    private val store: DataStore<Preferences> get() = context.settingsDataStore

    val settings: Flow<AppSettings> = store.data.map(::decodeSettings)

    val savedThemes: Flow<List<SavedTheme>> = store.data.map { prefs ->
        decodeSavedThemes(prefs[Keys.SAVED_THEMES])
    }

    suspend fun updateLanguage(language: AppLanguage) = store.edit { it[Keys.LANGUAGE] = language.tag }

    suspend fun updateVisual(transform: (VisualPrefs) -> VisualPrefs) = store.edit { prefs ->
        val current = decodeSettings(prefs).visual
        writeVisual(prefs, transform(current))
    }

    suspend fun updateLighting(transform: (LightingPrefs) -> LightingPrefs) = store.edit { prefs ->
        val current = decodeSettings(prefs).lighting
        writeLighting(prefs, transform(current))
    }

    suspend fun updatePlayback(transform: (PlaybackPrefs) -> PlaybackPrefs) = store.edit { prefs ->
        val current = decodeSettings(prefs).playback
        val next = transform(current)
        prefs[Keys.SHUFFLE] = next.shuffle
        prefs[Keys.REPEAT_MODE] = next.repeatMode.toLong()
        prefs[Keys.RESTORE_PLAYBACK] = next.restoreOnLaunch
    }

    suspend fun updateDisplay(transform: (DisplayPrefs) -> DisplayPrefs) = store.edit { prefs ->
        val current = decodeSettings(prefs).display
        val next = transform(current)
        prefs[Keys.AUTO_ROTATE] = next.autoRotate
        prefs[Keys.SHOW_VISUALIZER] = next.showVisualizer
        prefs[Keys.LANDSCAPE_ALWAYS] = next.landscapeAlwaysOn
        prefs[Keys.CLOCK_24H] = next.clock24Hour
    }

    suspend fun updateLibrary(transform: (LibraryPrefs) -> LibraryPrefs) = store.edit { prefs ->
        val current = decodeSettings(prefs).library
        val next = transform(current)
        prefs[Keys.SORT] = next.sort.name
        prefs[Keys.SORT_ASCENDING] = next.ascending
    }

    suspend fun updateHome(transform: (HomePrefs) -> HomePrefs) = store.edit { prefs ->
        val current = decodeSettings(prefs).home
        val next = transform(current)
        prefs[Keys.START_SCREEN] = next.startScreen.name
        prefs[Keys.CUSTOM_SHOW_RECENT] = next.customShowRecent
        prefs[Keys.CUSTOM_SHOW_FAVORITES] = next.customShowFavorites
        prefs[Keys.CUSTOM_SHOW_PLAYLISTS] = next.customShowPlaylists
        prefs[Keys.CUSTOM_SHOW_VISUALIZER] = next.customShowVisualizer
    }

    suspend fun saveLastPlayed(songId: Long, positionMs: Long) = store.edit { prefs ->
        prefs[Keys.LAST_SONG_ID] = songId
        prefs[Keys.LAST_POSITION_MS] = positionMs
    }

    suspend fun saveTheme(theme: SavedTheme) = store.edit { prefs ->
        val existing = decodeSavedThemes(prefs[Keys.SAVED_THEMES]) + theme
        prefs[Keys.SAVED_THEMES] = encodeSavedThemes(existing)
    }

    suspend fun deleteTheme(themeId: String) = store.edit { prefs ->
        val next = decodeSavedThemes(prefs[Keys.SAVED_THEMES]).filterNot { it.id == themeId }
        prefs[Keys.SAVED_THEMES] = encodeSavedThemes(next)
    }

    private fun decodeSettings(prefs: Preferences): AppSettings {
        val visual = VisualPrefs(
            accentColor = prefs[Keys.ACCENT_COLOR] ?: 0xFF76C7FF,
            glassTransparency = prefs[Keys.GLASS_TRANSPARENCY] ?: 0.56f,
            frostIntensity = prefs[Keys.FROST_INTENSITY] ?: 0.72f,
            backgroundBlur = prefs[Keys.BACKGROUND_BLUR] ?: 0.68f,
            glassReflections = prefs[Keys.GLASS_REFLECTIONS] ?: 0.65f,
            edgeHighlights = prefs[Keys.EDGE_HIGHLIGHTS] ?: 0.7f,
            glowIntensity = prefs[Keys.GLOW_INTENSITY] ?: 0.55f,
            cornerRoundness = prefs[Keys.CORNER_ROUNDNESS] ?: 0.62f,
            animationSpeed = prefs[Keys.ANIMATION_SPEED] ?: 0.6f,
            animationIntensity = prefs[Keys.ANIMATION_INTENSITY] ?: 0.65f,
            lightingMovement = prefs[Keys.LIGHTING_MOVEMENT] ?: 0.55f,
            typographyScale = prefs[Keys.TYPOGRAPHY_SCALE] ?: 1f,
            controlStyle = safeEnum(prefs[Keys.CONTROL_STYLE], ControlStyle.COMBINED),
            themeId = prefs[Keys.THEME_ID] ?: "dark_glass",
            themeName = prefs[Keys.THEME_NAME] ?: "Dark Glass",
        )
        val lighting = LightingPrefs(
            enabled = prefs[Keys.LIGHTING_ENABLED] ?: true,
            intensity = prefs[Keys.LIGHTING_INTENSITY] ?: 0.7f,
            speed = prefs[Keys.LIGHTING_SPEED] ?: 0.45f,
            visibility = prefs[Keys.LIGHTING_VISIBILITY] ?: 0.75f,
            effects = prefs[Keys.LIGHTING_EFFECTS] ?: true,
            colorMode = safeEnum(prefs[Keys.LIGHTING_COLOR_MODE], LightingColorMode.AUTOMATIC),
            primaryColor = prefs[Keys.LIGHTING_PRIMARY] ?: 0xFF7DD3FC,
            secondaryColor = prefs[Keys.LIGHTING_SECONDARY] ?: 0xFFC084FC,
        )
        val display = DisplayPrefs(
            autoRotate = prefs[Keys.AUTO_ROTATE] ?: true,
            showVisualizer = prefs[Keys.SHOW_VISUALIZER] ?: true,
            landscapeAlwaysOn = prefs[Keys.LANDSCAPE_ALWAYS] ?: false,
            clock24Hour = prefs[Keys.CLOCK_24H] ?: true,
        )
        val playback = PlaybackPrefs(
            shuffle = prefs[Keys.SHUFFLE] ?: false,
            repeatMode = (prefs[Keys.REPEAT_MODE] ?: 0L).toInt().coerceIn(0, 2),
            restoreOnLaunch = prefs[Keys.RESTORE_PLAYBACK] ?: true,
        )
        val library = LibraryPrefs(
            sort = safeEnum(prefs[Keys.SORT], SongSort.TITLE),
            ascending = prefs[Keys.SORT_ASCENDING] ?: true,
        )
        val home = HomePrefs(
            startScreen = safeEnum(prefs[Keys.START_SCREEN], HomeScreen.NOW_PLAYING),
            customShowRecent = prefs[Keys.CUSTOM_SHOW_RECENT] ?: true,
            customShowFavorites = prefs[Keys.CUSTOM_SHOW_FAVORITES] ?: true,
            customShowPlaylists = prefs[Keys.CUSTOM_SHOW_PLAYLISTS] ?: true,
            customShowVisualizer = prefs[Keys.CUSTOM_SHOW_VISUALIZER] ?: true,
        )
        return AppSettings(
            language = AppLanguage.entries.firstOrNull { it.tag == prefs[Keys.LANGUAGE] } ?: AppLanguage.ENGLISH,
            visual = visual,
            lighting = lighting,
            display = display,
            playback = playback,
            library = library,
            home = home,
            lastSongId = prefs[Keys.LAST_SONG_ID] ?: -1L,
            lastPositionMs = prefs[Keys.LAST_POSITION_MS] ?: 0L,
        )
    }

    private fun writeVisual(prefs: MutablePreferences, v: VisualPrefs) {
        prefs[Keys.ACCENT_COLOR] = v.accentColor
        prefs[Keys.GLASS_TRANSPARENCY] = v.glassTransparency
        prefs[Keys.FROST_INTENSITY] = v.frostIntensity
        prefs[Keys.BACKGROUND_BLUR] = v.backgroundBlur
        prefs[Keys.GLASS_REFLECTIONS] = v.glassReflections
        prefs[Keys.EDGE_HIGHLIGHTS] = v.edgeHighlights
        prefs[Keys.GLOW_INTENSITY] = v.glowIntensity
        prefs[Keys.CORNER_ROUNDNESS] = v.cornerRoundness
        prefs[Keys.ANIMATION_SPEED] = v.animationSpeed
        prefs[Keys.ANIMATION_INTENSITY] = v.animationIntensity
        prefs[Keys.LIGHTING_MOVEMENT] = v.lightingMovement
        prefs[Keys.TYPOGRAPHY_SCALE] = v.typographyScale
        prefs[Keys.CONTROL_STYLE] = v.controlStyle.name
        prefs[Keys.THEME_ID] = v.themeId
        prefs[Keys.THEME_NAME] = v.themeName
    }

    private fun writeLighting(prefs: MutablePreferences, l: LightingPrefs) {
        prefs[Keys.LIGHTING_ENABLED] = l.enabled
        prefs[Keys.LIGHTING_INTENSITY] = l.intensity
        prefs[Keys.LIGHTING_SPEED] = l.speed
        prefs[Keys.LIGHTING_VISIBILITY] = l.visibility
        prefs[Keys.LIGHTING_EFFECTS] = l.effects
        prefs[Keys.LIGHTING_COLOR_MODE] = l.colorMode.name
        prefs[Keys.LIGHTING_PRIMARY] = l.primaryColor
        prefs[Keys.LIGHTING_SECONDARY] = l.secondaryColor
    }

    private fun encodeSavedThemes(themes: List<SavedTheme>): String {
        val array = JSONArray()
        themes.forEach { theme ->
            val obj = JSONObject()
            obj.put("id", theme.id)
            obj.put("name", theme.name)
            obj.put("visual", JSONObject().apply {
                put("accentColor", theme.visual.accentColor)
                put("glassTransparency", theme.visual.glassTransparency.toDouble())
                put("frostIntensity", theme.visual.frostIntensity.toDouble())
                put("backgroundBlur", theme.visual.backgroundBlur.toDouble())
                put("glassReflections", theme.visual.glassReflections.toDouble())
                put("edgeHighlights", theme.visual.edgeHighlights.toDouble())
                put("glowIntensity", theme.visual.glowIntensity.toDouble())
                put("cornerRoundness", theme.visual.cornerRoundness.toDouble())
                put("animationSpeed", theme.visual.animationSpeed.toDouble())
                put("animationIntensity", theme.visual.animationIntensity.toDouble())
                put("lightingMovement", theme.visual.lightingMovement.toDouble())
                put("typographyScale", theme.visual.typographyScale.toDouble())
                put("controlStyle", theme.visual.controlStyle.name)
                put("themeId", theme.visual.themeId)
                put("themeName", theme.visual.themeName)
            })
            obj.put("lighting", JSONObject().apply {
                put("enabled", theme.lighting.enabled)
                put("intensity", theme.lighting.intensity.toDouble())
                put("speed", theme.lighting.speed.toDouble())
                put("visibility", theme.lighting.visibility.toDouble())
                put("effects", theme.lighting.effects)
                put("colorMode", theme.lighting.colorMode.name)
                put("primaryColor", theme.lighting.primaryColor)
                put("secondaryColor", theme.lighting.secondaryColor)
            })
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeSavedThemes(raw: String?): List<SavedTheme> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val v = obj.optJSONObject("visual") ?: continue
                    val l = obj.optJSONObject("lighting")
                    val visual = VisualPrefs(
                        accentColor = v.optLong("accentColor", 0xFF76C7FF),
                        glassTransparency = v.optDouble("glassTransparency", 0.56).toFloat(),
                        frostIntensity = v.optDouble("frostIntensity", 0.72).toFloat(),
                        backgroundBlur = v.optDouble("backgroundBlur", 0.68).toFloat(),
                        glassReflections = v.optDouble("glassReflections", 0.65).toFloat(),
                        edgeHighlights = v.optDouble("edgeHighlights", 0.7).toFloat(),
                        glowIntensity = v.optDouble("glowIntensity", 0.55).toFloat(),
                        cornerRoundness = v.optDouble("cornerRoundness", 0.62).toFloat(),
                        animationSpeed = v.optDouble("animationSpeed", 0.6).toFloat(),
                        animationIntensity = v.optDouble("animationIntensity", 0.65).toFloat(),
                        lightingMovement = v.optDouble("lightingMovement", 0.55).toFloat(),
                        typographyScale = v.optDouble("typographyScale", 1.0).toFloat(),
                        controlStyle = safeEnum(v.optString("controlStyle"), ControlStyle.COMBINED),
                        themeId = v.optString("themeId", "custom"),
                        themeName = v.optString("themeName", obj.optString("name", "Custom")),
                    )
                    val lighting = LightingPrefs(
                        enabled = l?.optBoolean("enabled", true) ?: true,
                        intensity = (l?.optDouble("intensity", 0.7) ?: 0.7).toFloat(),
                        speed = (l?.optDouble("speed", 0.45) ?: 0.45).toFloat(),
                        visibility = (l?.optDouble("visibility", 0.75) ?: 0.75).toFloat(),
                        effects = l?.optBoolean("effects", true) ?: true,
                        colorMode = safeEnum(l?.optString("colorMode"), LightingColorMode.AUTOMATIC),
                        primaryColor = l?.optLong("primaryColor", 0xFF7DD3FC) ?: 0xFF7DD3FC,
                        secondaryColor = l?.optLong("secondaryColor", 0xFFC084FC) ?: 0xFFC084FC,
                    )
                    add(SavedTheme(obj.optString("id"), obj.optString("name"), visual, lighting))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private inline fun <reified T : Enum<T>> safeEnum(name: String?, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: fallback

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val ACCENT_COLOR = longPreferencesKey("accent_color")
        val GLASS_TRANSPARENCY = floatPreferencesKey("glass_transparency")
        val FROST_INTENSITY = floatPreferencesKey("frost_intensity")
        val BACKGROUND_BLUR = floatPreferencesKey("background_blur")
        val GLASS_REFLECTIONS = floatPreferencesKey("glass_reflections")
        val EDGE_HIGHLIGHTS = floatPreferencesKey("edge_highlights")
        val GLOW_INTENSITY = floatPreferencesKey("glow_intensity")
        val CORNER_ROUNDNESS = floatPreferencesKey("corner_roundness")
        val ANIMATION_SPEED = floatPreferencesKey("animation_speed")
        val ANIMATION_INTENSITY = floatPreferencesKey("animation_intensity")
        val LIGHTING_MOVEMENT = floatPreferencesKey("lighting_movement")
        val TYPOGRAPHY_SCALE = floatPreferencesKey("typography_scale")
        val CONTROL_STYLE = stringPreferencesKey("control_style")
        val THEME_ID = stringPreferencesKey("theme_id")
        val THEME_NAME = stringPreferencesKey("theme_name")
        val LIGHTING_ENABLED = booleanPreferencesKey("lighting_enabled")
        val LIGHTING_INTENSITY = floatPreferencesKey("lighting_intensity")
        val LIGHTING_SPEED = floatPreferencesKey("lighting_speed")
        val LIGHTING_VISIBILITY = floatPreferencesKey("lighting_visibility")
        val LIGHTING_EFFECTS = booleanPreferencesKey("lighting_effects")
        val LIGHTING_COLOR_MODE = stringPreferencesKey("lighting_color_mode")
        val LIGHTING_PRIMARY = longPreferencesKey("lighting_primary")
        val LIGHTING_SECONDARY = longPreferencesKey("lighting_secondary")
        val AUTO_ROTATE = booleanPreferencesKey("auto_rotate")
        val SHOW_VISUALIZER = booleanPreferencesKey("show_visualizer")
        val LANDSCAPE_ALWAYS = booleanPreferencesKey("landscape_always")
        val CLOCK_24H = booleanPreferencesKey("clock_24h")
        val SHUFFLE = booleanPreferencesKey("shuffle")
        val REPEAT_MODE = longPreferencesKey("repeat_mode")
        val RESTORE_PLAYBACK = booleanPreferencesKey("restore_playback")
        val SORT = stringPreferencesKey("sort")
        val SORT_ASCENDING = booleanPreferencesKey("sort_ascending")
        val START_SCREEN = stringPreferencesKey("start_screen")
        val CUSTOM_SHOW_RECENT = booleanPreferencesKey("custom_show_recent")
        val CUSTOM_SHOW_FAVORITES = booleanPreferencesKey("custom_show_favorites")
        val CUSTOM_SHOW_PLAYLISTS = booleanPreferencesKey("custom_show_playlists")
        val CUSTOM_SHOW_VISUALIZER = booleanPreferencesKey("custom_show_visualizer")
        val LAST_SONG_ID = longPreferencesKey("last_song_id")
        val LAST_POSITION_MS = longPreferencesKey("last_position_ms")
        val SAVED_THEMES = stringPreferencesKey("saved_themes")
    }
}
