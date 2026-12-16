package com.glassmusic.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.glassmusic.app.BuildConfig
import com.glassmusic.app.data.settings.AppSettings
import com.glassmusic.app.data.settings.DisplayPrefs
import com.glassmusic.app.data.settings.HomePrefs
import com.glassmusic.app.data.settings.LightingPrefs
import com.glassmusic.app.data.settings.PlaybackPrefs
import com.glassmusic.app.data.settings.VisualPrefs
import com.glassmusic.app.model.AppLanguage
import com.glassmusic.app.model.HomeScreen
import com.glassmusic.app.ui.localization.AppStrings
import com.glassmusic.app.ui.theme.GlassCard
import com.glassmusic.app.ui.theme.GlassColors
import com.glassmusic.app.ui.theme.GlassPill
import com.glassmusic.app.ui.theme.SectionTitle
import com.glassmusic.app.ui.theme.SliderSetting

@Composable
fun SettingsScreen(
    settings: AppSettings,
    strings: AppStrings,
    onLanguage: (AppLanguage) -> Unit,
    onVisual: ((VisualPrefs) -> VisualPrefs) -> Unit,
    onLighting: ((LightingPrefs) -> LightingPrefs) -> Unit,
    onDisplay: ((DisplayPrefs) -> DisplayPrefs) -> Unit,
    onPlayback: ((PlaybackPrefs) -> PlaybackPrefs) -> Unit,
    onHome: ((HomePrefs) -> HomePrefs) -> Unit,
    onOpenThemeStudio: () -> Unit,
    onOpenEqualizer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
    ) {
        Spacer(Modifier.height(28.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Filled.Settings, contentDescription = null, tint = GlassColors.TextSecondary)
            Text(strings.settings, style = MaterialTheme.typography.headlineMedium, color = GlassColors.TextPrimary)
        }
        Spacer(Modifier.height(14.dp))

        SettingsCard(strings.appearanceSection, Icons.Filled.Palette) {
            Text(
                "${strings.themeStudio} · ${settings.visual.themeName}",
                style = MaterialTheme.typography.bodyMedium,
                color = GlassColors.TextSecondary,
            )
            Spacer(Modifier.height(8.dp))
            GlassPill(text = strings.themeStudio, selected = true, onClick = onOpenThemeStudio)
        }
        Spacer(Modifier.height(10.dp))

        SettingsCard(strings.soundSection, Icons.Filled.Equalizer) {
            Text(
                strings.equalizer + " · " + settings.language.name,
                style = MaterialTheme.typography.bodyMedium,
                color = GlassColors.TextSecondary,
            )
            Spacer(Modifier.height(8.dp))
            GlassPill(text = strings.equalizer, selected = true, onClick = onOpenEqualizer)
        }
        Spacer(Modifier.height(10.dp))

        SettingsCard(strings.lightingSection, Icons.Filled.LightMode) {
            ToggleRow(
                label = strings.lightingEnabled,
                checked = settings.lighting.enabled,
            ) { value -> onLighting { it.copy(enabled = value) } }
            SliderSetting(strings.lightingIntensity, settings.lighting.intensity) { v ->
                onLighting { it.copy(intensity = v) }
            }
            SliderSetting(strings.lightingSpeed, settings.lighting.speed) { v ->
                onLighting { it.copy(speed = v) }
            }
            SliderSetting(strings.lightingVisibility, settings.lighting.visibility) { v ->
                onLighting { it.copy(visibility = v) }
            }
        }
        Spacer(Modifier.height(10.dp))

        SettingsCard(strings.glassSection, Icons.Filled.AutoAwesome) {
            SliderSetting(strings.glassTransparency, settings.visual.glassTransparency) { v ->
                onVisual { it.copy(glassTransparency = v) }
            }
            SliderSetting(strings.frostIntensity, settings.visual.frostIntensity) { v ->
                onVisual { it.copy(frostIntensity = v) }
            }
            SliderSetting(strings.backgroundBlur, settings.visual.backgroundBlur) { v ->
                onVisual { it.copy(backgroundBlur = v) }
            }
            SliderSetting(strings.glassReflections, settings.visual.glassReflections) { v ->
                onVisual { it.copy(glassReflections = v) }
            }
            SliderSetting(strings.edgeHighlights, settings.visual.edgeHighlights) { v ->
                onVisual { it.copy(edgeHighlights = v) }
            }
        }
        Spacer(Modifier.height(10.dp))

        SettingsCard(strings.displaySection, Icons.Filled.PhoneAndroid) {
            ToggleRow(strings.autoRotate, settings.display.autoRotate) { value ->
                onDisplay { it.copy(autoRotate = value) }
            }
            ToggleRow(strings.visualizer, settings.display.showVisualizer) { value ->
                onDisplay { it.copy(showVisualizer = value) }
            }
            ToggleRow(
                label = strings.clock24h,
                checked = settings.display.clock24Hour,
            ) { value -> onDisplay { it.copy(clock24Hour = value) } }
            ToggleRow(
                label = strings.landscapeMode,
                checked = settings.display.landscapeAlwaysOn,
            ) { value -> onDisplay { it.copy(landscapeAlwaysOn = value) } }
        }
        Spacer(Modifier.height(10.dp))

        SettingsCard(strings.languageSection, Icons.Filled.Language) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassPill(
                    text = strings.english,
                    selected = settings.language == AppLanguage.ENGLISH,
                    onClick = { onLanguage(AppLanguage.ENGLISH) },
                )
                GlassPill(
                    text = strings.persian,
                    selected = settings.language == AppLanguage.PERSIAN,
                    onClick = { onLanguage(AppLanguage.PERSIAN) },
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        SettingsCard(strings.playbackSection, Icons.Filled.PlayCircle) {
            ToggleRow(strings.playbackRestore, settings.playback.restoreOnLaunch) { value ->
                onPlayback { it.copy(restoreOnLaunch = value) }
            }
        }
        Spacer(Modifier.height(10.dp))

        SettingsCard(strings.homeScreen, Icons.Filled.ViewCarousel) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassPill(
                    text = strings.nowPlaying,
                    selected = settings.home.startScreen == HomeScreen.NOW_PLAYING,
                    onClick = { onHome { it.copy(startScreen = HomeScreen.NOW_PLAYING) } },
                )
                GlassPill(
                    text = strings.library,
                    selected = settings.home.startScreen == HomeScreen.LIBRARY,
                    onClick = { onHome { it.copy(startScreen = HomeScreen.LIBRARY) } },
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassPill(
                    text = strings.homeDashboard,
                    selected = settings.home.startScreen == HomeScreen.DASHBOARD,
                    onClick = { onHome { it.copy(startScreen = HomeScreen.DASHBOARD) } },
                )
                GlassPill(
                    text = strings.homeCustom,
                    selected = settings.home.startScreen == HomeScreen.CUSTOM,
                    onClick = { onHome { it.copy(startScreen = HomeScreen.CUSTOM) } },
                )
            }
            Spacer(Modifier.height(10.dp))
            SectionTitle(strings.customizeHome)
            ToggleRow(strings.showRecent, settings.home.customShowRecent) { value ->
                onHome { it.copy(customShowRecent = value) }
            }
            ToggleRow(strings.showFavorites, settings.home.customShowFavorites) { value ->
                onHome { it.copy(customShowFavorites = value) }
            }
            ToggleRow(strings.showPlaylists, settings.home.customShowPlaylists) { value ->
                onHome { it.copy(customShowPlaylists = value) }
            }
            ToggleRow(strings.showVisualizer, settings.home.customShowVisualizer) { value ->
                onHome { it.copy(customShowVisualizer = value) }
            }
        }
        Spacer(Modifier.height(10.dp))

        SettingsCard(strings.privacySection, Icons.Filled.Lock) {
            Text(strings.privacyText, style = MaterialTheme.typography.bodyMedium, color = GlassColors.TextSecondary)
            Spacer(Modifier.height(12.dp))
            SignaturePlate(strings)
            Spacer(Modifier.height(10.dp))
            Text(
                text = "${strings.versionLabel} ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall,
                color = GlassColors.TextMuted,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.aboutCredit,
                style = MaterialTheme.typography.bodyMedium,
                color = GlassColors.TextPrimary,
            )
        }
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun SignaturePlate(strings: AppStrings) {
    val visual = com.glassmusic.app.ui.theme.LocalVisualPrefs.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(
                        Color(0xFF7DD3FC).copy(alpha = 0.28f),
                        Color(visual.accentColor).copy(alpha = 0.16f),
                        Color(0xFFC084FC).copy(alpha = 0.28f),
                    ),
                ),
                androidx.compose.foundation.shape.RoundedCornerShape(22.dp),
            )
            .border(1.dp, Color.White.copy(alpha = 0.28f), androidx.compose.foundation.shape.RoundedCornerShape(22.dp))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(Color(0xFF8CCFFF), androidx.compose.foundation.shape.CircleShape)
                    .border(2.dp, Color.White.copy(alpha = 0.6f), androidx.compose.foundation.shape.CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("♪", color = Color(0xFF061018), style = MaterialTheme.typography.headlineMedium)
            }
            Column(Modifier.weight(1f)) {
                Text("GLASS MUSIC", style = MaterialTheme.typography.titleLarge, color = GlassColors.TextPrimary)
                Text(strings.signatureTagline, style = MaterialTheme.typography.bodySmall, color = GlassColors.TextSecondary)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(strings.aboutCredit, style = MaterialTheme.typography.titleSmall, color = GlassColors.TextPrimary)
            Box(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.14f), androidx.compose.foundation.shape.RoundedCornerShape(50))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), androidx.compose.foundation.shape.RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(strings.signatureLabel, style = MaterialTheme.typography.labelSmall, color = GlassColors.TextPrimary)
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, icon: ImageVector, content: @Composable () -> Unit) {
    GlassCard(Modifier.fillMaxWidth(), padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = GlassColors.TextSecondary)
            SectionTitle(title)
        }
        Spacer(Modifier.height(4.dp))
        content()
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = GlassColors.TextSecondary, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
