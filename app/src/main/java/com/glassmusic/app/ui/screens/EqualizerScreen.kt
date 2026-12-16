package com.glassmusic.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.glassmusic.app.audio.BuiltInEqualizerPresets
import com.glassmusic.app.audio.EqualizerProfile
import com.glassmusic.app.audio.EqualizerUiState
import com.glassmusic.app.ui.localization.AppStrings
import com.glassmusic.app.ui.theme.EmptyState
import com.glassmusic.app.ui.theme.GlassCard
import com.glassmusic.app.ui.theme.GlassColors
import com.glassmusic.app.ui.theme.GlassPill
import com.glassmusic.app.ui.theme.SectionTitle

@Composable
fun EqualizerScreen(
    state: EqualizerUiState,
    strings: AppStrings,
    onToggleEnabled: (Boolean) -> Unit,
    onBandChange: (Int, Int) -> Unit,
    onPreset: (String) -> Unit,
    onBassChange: (Int) -> Unit,
    onVirtualizerChange: (Int) -> Unit,
    onReset: () -> Unit,
    onSaveProfile: (String) -> Unit,
    onApplyProfile: (EqualizerProfile) -> Unit,
    onDeleteProfile: (String) -> Unit,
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
            Icon(Icons.Filled.Equalizer, contentDescription = null, tint = GlassColors.TextSecondary)
            Text(strings.equalizer, style = MaterialTheme.typography.headlineMedium, color = GlassColors.TextPrimary)
        }
        Spacer(Modifier.height(14.dp))

        if (!state.supported) {
            GlassCard(Modifier.fillMaxWidth()) {
                EmptyState(
                    title = strings.equalizerUnsupported,
                    hint = strings.equalizer,
                    icon = Icons.Filled.Equalizer,
                )
            }
            Spacer(Modifier.height(24.dp))
            return@Column
        }

        GlassCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(strings.equalizer, style = MaterialTheme.typography.titleMedium, color = GlassColors.TextPrimary)
                    Text(state.presetName, style = MaterialTheme.typography.bodySmall, color = GlassColors.TextSecondary)
                }
                Switch(checked = state.enabled, onCheckedChange = onToggleEnabled)
            }
            Spacer(Modifier.height(6.dp))
            Text(strings.preset, style = MaterialTheme.typography.labelMedium, color = GlassColors.TextSecondary)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassPill(
                    text = strings.presetFlat,
                    selected = state.presetName == BuiltInEqualizerPresets.FLAT,
                    onClick = { onPreset(BuiltInEqualizerPresets.FLAT) },
                )
                GlassPill(
                    text = strings.presetBass,
                    selected = state.presetName == BuiltInEqualizerPresets.BASS,
                    onClick = { onPreset(BuiltInEqualizerPresets.BASS) },
                )
                GlassPill(
                    text = strings.presetVocal,
                    selected = state.presetName == BuiltInEqualizerPresets.VOCAL,
                    onClick = { onPreset(BuiltInEqualizerPresets.VOCAL) },
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        GlassCard(Modifier.fillMaxWidth()) {
            SectionTitle(strings.preset)
            state.bands.forEach { band ->
                Column(Modifier.padding(vertical = 2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            if (band.centerFreqHz >= 1000) "${band.centerFreqHz / 1000} kHz" else "${band.centerFreqHz} Hz",
                            style = MaterialTheme.typography.labelMedium,
                            color = GlassColors.TextSecondary,
                        )
                        Text(
                            "${band.currentMillibels} mB",
                            style = MaterialTheme.typography.labelSmall,
                            color = GlassColors.TextMuted,
                        )
                    }
                    Slider(
                        value = band.currentMillibels.toFloat(),
                        valueRange = band.minMillibels.toFloat()..band.maxMillibels.toFloat(),
                        onValueChange = { onBandChange(band.index, it.toInt()) },
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        if (state.bassSupported) {
            GlassCard(Modifier.fillMaxWidth()) {
                Text(strings.bassBoost, style = MaterialTheme.typography.titleSmall, color = GlassColors.TextPrimary)
                Slider(
                    value = state.bassStrength.toFloat(),
                    valueRange = 0f..state.maxBassStrength.coerceAtLeast(1).toFloat(),
                    onValueChange = { onBassChange(it.toInt()) },
                )
            }
            Spacer(Modifier.height(12.dp))
        }
        if (state.virtualizerSupported) {
            GlassCard(Modifier.fillMaxWidth()) {
                Text(strings.virtualizer, style = MaterialTheme.typography.titleSmall, color = GlassColors.TextPrimary)
                Slider(
                    value = state.virtualizerStrength.toFloat(),
                    valueRange = 0f..state.maxVirtualizerStrength.coerceAtLeast(1).toFloat(),
                    onValueChange = { onVirtualizerChange(it.toInt()) },
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassPill(text = strings.resetDefaults, onClick = onReset)
            GlassPill(text = strings.saveProfile, selected = true, onClick = { showSaveDialog = true })
        }
        Spacer(Modifier.height(14.dp))

        SectionTitle(strings.savedProfiles)
        if (state.savedProfiles.isEmpty()) {
            Text(strings.emptySearch, color = GlassColors.TextMuted, style = MaterialTheme.typography.bodySmall)
        } else {
            state.savedProfiles.forEach { profile ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    padding = 12.dp,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(profile.name, style = MaterialTheme.typography.titleSmall, color = GlassColors.TextPrimary)
                            Text(
                                "${strings.bassBoost} ${profile.bassStrength} · ${strings.virtualizer} ${profile.virtualizerStrength}",
                                style = MaterialTheme.typography.bodySmall,
                                color = GlassColors.TextSecondary,
                            )
                        }
                        TextButton(onClick = { onApplyProfile(profile) }) { Text(strings.apply) }
                        IconButton(onClick = { onDeleteProfile(profile.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = strings.delete, tint = GlassColors.Danger)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(30.dp))
    }

    if (showSaveDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text(strings.saveProfile) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.profileName) },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank()) {
                            showSaveDialog = false
                            onSaveProfile(name.trim())
                        }
                    },
                    enabled = name.isNotBlank(),
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text(strings.cancel) }
            },
        )
    }
}
