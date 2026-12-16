package com.glassmusic.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.glassmusic.app.data.settings.LightingPrefs
import com.glassmusic.app.data.settings.SavedTheme
import com.glassmusic.app.data.settings.VisualPrefs
import com.glassmusic.app.model.ControlStyle
import com.glassmusic.app.model.LightingColorMode
import com.glassmusic.app.ui.localization.AppStrings
import com.glassmusic.app.ui.theme.GlassCard
import com.glassmusic.app.ui.theme.GlassColors
import com.glassmusic.app.ui.theme.GlassPill
import com.glassmusic.app.ui.theme.SectionTitle

data class QuickTheme(
    val id: String,
    val name: String,
    val visual: VisualPrefs,
)

val QUICK_THEMES = listOf(
    QuickTheme(
        id = "dark_glass",
        name = "Dark Glass",
        visual = VisualPrefs(
            accentColor = 0xFF76C7FF,
            glassTransparency = 0.5f,
            frostIntensity = 0.72f,
            backgroundBlur = 0.68f,
            glassReflections = 0.65f,
            edgeHighlights = 0.7f,
            glowIntensity = 0.55f,
            cornerRoundness = 0.62f,
            animationSpeed = 0.6f,
            animationIntensity = 0.65f,
            lightingMovement = 0.55f,
            typographyScale = 1f,
            themeId = "dark_glass",
            themeName = "Dark Glass",
        ),
    ),
    QuickTheme(
        id = "crystal_glass",
        name = "Crystal Glass",
        visual = VisualPrefs(
            accentColor = 0xFF9FE8FF,
            glassTransparency = 0.34f,
            frostIntensity = 0.5f,
            backgroundBlur = 0.8f,
            glassReflections = 0.88f,
            edgeHighlights = 0.9f,
            glowIntensity = 0.7f,
            cornerRoundness = 0.75f,
            animationSpeed = 0.7f,
            animationIntensity = 0.75f,
            lightingMovement = 0.65f,
            typographyScale = 1f,
            themeId = "crystal_glass",
            themeName = "Crystal Glass",
        ),
    ),
    QuickTheme(
        id = "liquid_glass",
        name = "Liquid Glass",
        visual = VisualPrefs(
            accentColor = 0xFF9A8CFF,
            glassTransparency = 0.46f,
            frostIntensity = 0.62f,
            backgroundBlur = 0.72f,
            glassReflections = 0.78f,
            edgeHighlights = 0.8f,
            glowIntensity = 0.85f,
            cornerRoundness = 0.92f,
            animationSpeed = 0.85f,
            animationIntensity = 0.85f,
            lightingMovement = 0.85f,
            typographyScale = 1f,
            themeId = "liquid_glass",
            themeName = "Liquid Glass",
        ),
    ),
)

private val PRIMARY_PALETTE = listOf(
    0xFF76C7FF, 0xFF7DE2D1, 0xFFA78BFA, 0xFFF472B6, 0xFFFBBF24, 0xFFFB7185, 0xFF4ADE80, 0xFFE2E8F0,
)

@Composable
fun ThemeStudioScreen(
    visual: VisualPrefs,
    lighting: LightingPrefs,
    strings: AppStrings,
    savedThemes: List<SavedTheme>,
    onUpdateVisual: ((VisualPrefs) -> VisualPrefs) -> Unit,
    onUpdateLighting: ((LightingPrefs) -> LightingPrefs) -> Unit,
    onApplyQuickTheme: (QuickTheme) -> Unit,
    onSaveTheme: (String) -> Unit,
    onApplySavedTheme: (SavedTheme) -> Unit,
    onDeleteSavedTheme: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showSaveDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
    ) {
        Spacer(Modifier.height(28.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(visual.accentColor))
            Text(strings.themeStudio, style = MaterialTheme.typography.headlineMedium, color = GlassColors.TextPrimary)
        }
        Spacer(Modifier.height(14.dp))

        SectionTitle(strings.livePreview)
        LivePreviewCard(visual, lighting, strings)
        Spacer(Modifier.height(16.dp))

        SectionTitle(strings.quickThemes)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(QUICK_THEMES) { theme ->
                QuickThemeCard(
                    theme = theme,
                    selected = visual.themeId == theme.id,
                    localizedName = when (theme.id) {
                        "dark_glass" -> strings.darkGlass
                        "crystal_glass" -> strings.crystalGlass
                        "liquid_glass" -> strings.liquidGlass
                        else -> theme.name
                    },
                    onClick = { onApplyQuickTheme(theme) },
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        SectionTitle(strings.advancedCustomization)
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            ColorRow(
                label = strings.accentColor,
                selected = visual.accentColor,
                onSelect = { color -> onUpdateVisual { it.copy(accentColor = color) } },
            )
            SliderSetting(strings.glassTransparency, visual.glassTransparency) { v ->
                onUpdateVisual { it.copy(glassTransparency = v) }
            }
            SliderSetting(strings.frostIntensity, visual.frostIntensity) { v ->
                onUpdateVisual { it.copy(frostIntensity = v) }
            }
            SliderSetting(strings.backgroundBlur, visual.backgroundBlur) { v ->
                onUpdateVisual { it.copy(backgroundBlur = v) }
            }
            SliderSetting(strings.glassReflections, visual.glassReflections) { v ->
                onUpdateVisual { it.copy(glassReflections = v) }
            }
            SliderSetting(strings.edgeHighlights, visual.edgeHighlights) { v ->
                onUpdateVisual { it.copy(edgeHighlights = v) }
            }
            SliderSetting(strings.glowIntensity, visual.glowIntensity) { v ->
                onUpdateVisual { it.copy(glowIntensity = v) }
            }
            SliderSetting(strings.cornerRoundness, visual.cornerRoundness) { v ->
                onUpdateVisual { it.copy(cornerRoundness = v) }
            }
            SliderSetting(strings.animationSpeed, visual.animationSpeed) { v ->
                onUpdateVisual { it.copy(animationSpeed = v) }
            }
            SliderSetting(strings.animationIntensity, visual.animationIntensity) { v ->
                onUpdateVisual { it.copy(animationIntensity = v) }
            }
            SliderSetting(strings.lightingMovement, visual.lightingMovement) { v ->
                onUpdateVisual { it.copy(lightingMovement = v) }
            }
            SliderSetting(
                label = strings.typographySize,
                value = visual.typographyScale,
                valueRange = 0.85f..1.2f,
            ) { v -> onUpdateVisual { it.copy(typographyScale = v) } }
        }
        Spacer(Modifier.height(14.dp))

        SectionTitle(strings.controlStyle)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ControlStyle.entries.toList()) { style ->
                GlassPill(
                    text = strings.controlStyleLabel(style),
                    selected = visual.controlStyle == style,
                    onClick = { onUpdateVisual { it.copy(controlStyle = style) } },
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        SectionTitle(strings.lightingTitle)
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            GlassPill(
                text = strings.lightingEnabled + ": " + if (lighting.enabled) "ON" else "OFF",
                selected = lighting.enabled,
                onClick = { onUpdateLighting { it.copy(enabled = !it.enabled) } },
            )
            Spacer(Modifier.height(8.dp))
            SliderSetting(strings.lightingIntensity, lighting.intensity) { v ->
                onUpdateLighting { it.copy(intensity = v) }
            }
            SliderSetting(strings.lightingSpeed, lighting.speed) { v ->
                onUpdateLighting { it.copy(speed = v) }
            }
            SliderSetting(strings.lightingVisibility, lighting.visibility) { v ->
                onUpdateLighting { it.copy(visibility = v) }
            }
            GlassPill(
                text = strings.lightingEffects + ": " + if (lighting.effects) "ON" else "OFF",
                selected = lighting.effects,
                onClick = { onUpdateLighting { it.copy(effects = !it.effects) } },
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassPill(
                    text = strings.lightingAuto,
                    selected = lighting.colorMode == LightingColorMode.AUTOMATIC,
                    onClick = { onUpdateLighting { it.copy(colorMode = LightingColorMode.AUTOMATIC) } },
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassPill(
                    text = strings.lightingManual,
                    selected = lighting.colorMode == LightingColorMode.MANUAL,
                    onClick = { onUpdateLighting { it.copy(colorMode = LightingColorMode.MANUAL) } },
                    modifier = Modifier.weight(1f),
                )
            }
            if (lighting.colorMode == LightingColorMode.MANUAL) {
                Spacer(Modifier.height(10.dp))
                ColorRow(strings.lightingColorPrimary, lighting.primaryColor) { color ->
                    onUpdateLighting { it.copy(primaryColor = color) }
                }
                ColorRow(strings.lightingColorSecondary, lighting.secondaryColor) { color ->
                    onUpdateLighting { it.copy(secondaryColor = color) }
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        SectionTitle(strings.savedThemes)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassPill(text = strings.saveTheme, selected = true, onClick = { showSaveDialog = true })
            GlassPill(text = strings.restoreDefaults, onClick = { onApplyQuickTheme(QUICK_THEMES.first()) })
        }
        Spacer(Modifier.height(8.dp))
        if (savedThemes.isEmpty()) {
            Text(strings.emptySearch, color = GlassColors.TextMuted, style = MaterialTheme.typography.bodySmall)
        } else {
            savedThemes.forEach { theme ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    padding = 12.dp,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .background(Color(theme.visual.accentColor), CircleShape),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(theme.name, style = MaterialTheme.typography.titleSmall, color = GlassColors.TextPrimary)
                        }
                        TextButton(onClick = { onApplySavedTheme(theme) }) { Text(strings.applyTheme) }
                        IconButton(onClick = { onDeleteSavedTheme(theme.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = strings.delete, tint = GlassColors.Danger)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(30.dp))
    }

    if (showSaveDialog) {
        var name by remember { mutableStateOf(visual.themeName) }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text(strings.saveTheme) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.themeName) },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSaveDialog = false
                        onSaveTheme(name.trim().ifEmpty { visual.themeName })
                    },
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text(strings.cancel) }
            },
        )
    }
}

@Composable
private fun LivePreviewCard(visual: VisualPrefs, lighting: LightingPrefs, strings: AppStrings) {
    val accent = Color(visual.accentColor)
    GlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(
                                Color(lighting.primaryColor).copy(alpha = 0.85f),
                                accent,
                                Color(lighting.secondaryColor).copy(alpha = 0.85f),
                            ),
                        ),
                        RoundedCornerShape(16.dp),
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
            ) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            Column(Modifier.weight(1f)) {
                Text(strings.appName, style = MaterialTheme.typography.titleMedium, color = GlassColors.TextPrimary)
                Text(
                    strings.controlStyleLabel(visual.controlStyle),
                    style = MaterialTheme.typography.bodySmall,
                    color = GlassColors.TextSecondary,
                )
            }
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(accent, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("▶", color = Color(0xFF061018), fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            strings.livePreview,
            style = MaterialTheme.typography.labelSmall,
            color = GlassColors.TextMuted,
        )
    }
}

@Composable
private fun QuickThemeCard(theme: QuickTheme, selected: Boolean, localizedName: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .width(140.dp)
            .background(
                androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(
                        Color(theme.visual.accentColor).copy(alpha = 0.55f),
                        Color(0xFF1A2240),
                    ),
                ),
                shape,
            )
            .border(2.dp, if (selected) Color.White.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.16f), shape)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.04f)),
                    ),
                    RoundedCornerShape(12.dp),
                ),
        )
        Text(localizedName, style = MaterialTheme.typography.labelLarge, color = GlassColors.TextPrimary)
    }
}

@Composable
fun SliderSetting(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = GlassColors.TextSecondary)
            Text(
                text = "%.2f".format(value),
                style = MaterialTheme.typography.labelSmall,
                color = GlassColors.TextMuted,
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onChange,
            valueRange = valueRange,
        )
    }
}

@Composable
fun ColorRow(label: String, selected: Long, onSelect: (Long) -> Unit) {
    Column(Modifier.padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = GlassColors.TextSecondary)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PRIMARY_PALETTE.forEach { color ->
                val isSelected = color == selected
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(Color(color), CircleShape)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.25f),
                            shape = CircleShape,
                        )
                        .clickable { onSelect(color) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}
