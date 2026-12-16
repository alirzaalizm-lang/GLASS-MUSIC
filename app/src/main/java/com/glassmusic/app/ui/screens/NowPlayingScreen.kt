package com.glassmusic.app.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.glassmusic.app.data.settings.VisualPrefs
import com.glassmusic.app.playback.PlaybackSnapshot
import com.glassmusic.app.ui.components.AudioVisualizer
import com.glassmusic.app.ui.components.PlaybackControlsPanel
import com.glassmusic.app.ui.components.PlaybackProgress
import com.glassmusic.app.ui.components.SongRow
import com.glassmusic.app.ui.components.VolumeControl
import com.glassmusic.app.ui.localization.AppStrings
import com.glassmusic.app.ui.theme.EmptyState
import com.glassmusic.app.ui.theme.GlassCard
import com.glassmusic.app.ui.theme.GlassColors
import com.glassmusic.app.ui.theme.SongArtwork

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    playback: PlaybackSnapshot,
    strings: AppStrings,
    visual: VisualPrefs,
    isFavorite: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSeek: (Long) -> Unit,
    onSelectQueueIndex: (Int) -> Unit,
    onRemoveQueueIndex: (Int) -> Unit,
    onOpenLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showQueue by remember { mutableStateOf(false) }
    val song = playback.currentSong
    if (song == null) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            GlassCard(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                EmptyState(
                    title = strings.nothingPlaying,
                    hint = strings.nothingPlayingHint,
                    icon = Icons.Filled.MusicNote,
                )
            }
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(Modifier.height(30.dp))
        SongArtwork(
            song = song,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            cornerRadius = 30.dp,
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.headlineMedium,
                color = GlassColors.TextPrimary,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = song.artist.ifEmpty { strings.unknownArtist },
                style = MaterialTheme.typography.titleMedium,
                color = GlassColors.TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (song.album.isNotEmpty()) {
                Text(
                    text = song.album,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GlassColors.TextMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        GlassCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
            PlaybackProgress(
                positionMs = playback.positionMs,
                durationMs = playback.durationMs,
                onSeek = onSeek,
            )
            Spacer(Modifier.height(8.dp))
            PlaybackControlsPanel(
                playback = playback,
                strings = strings,
                visual = visual,
                isFavorite = isFavorite,
                onPlayPause = onPlayPause,
                onNext = onNext,
                onPrevious = onPrevious,
                onShuffle = onShuffle,
                onRepeat = onRepeat,
                onToggleFavorite = onToggleFavorite,
                onQueue = { showQueue = true },
            )
            Spacer(Modifier.height(8.dp))
            VolumeControl()
        }
        if (visual.controlStyle == com.glassmusic.app.model.ControlStyle.FUTURISTIC_ILLUMINATED ||
            visual.controlStyle == com.glassmusic.app.model.ControlStyle.COMBINED
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth(), padding = 14.dp) {
                AudioVisualizer(
                    isPlaying = playback.isPlaying,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                )
            }
        }
        if (playback.errorMessage != null) {
            GlassCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                Text(
                    text = playback.errorMessage,
                    color = GlassColors.Danger,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showQueue) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showQueue = false },
            sheetState = sheetState,
            containerColor = Color(0xFF0E1528),
        ) {
            QueueSheet(
                playback = playback,
                strings = strings,
                onSelectIndex = { index ->
                    showQueue = false
                    onSelectQueueIndex(index)
                },
                onRemoveIndex = onRemoveQueueIndex,
            )
        }
    }
}

@Composable
fun QueueSheet(
    playback: PlaybackSnapshot,
    strings: AppStrings,
    onSelectIndex: (Int) -> Unit,
    onRemoveIndex: (Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .height(420.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = strings.queue,
                style = MaterialTheme.typography.titleLarge,
                color = GlassColors.TextPrimary,
            )
            Icon(Icons.Filled.QueueMusic, contentDescription = null, tint = GlassColors.TextSecondary)
        }
        Spacer(Modifier.height(10.dp))
        if (playback.currentQueue.isEmpty()) {
            EmptyState(title = strings.queueEmpty)
        } else {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(playback.currentQueue.size) { index ->
                    val song = playback.currentQueue[index]
                    Column(Modifier.fillMaxWidth()) {
                        SongRow(
                            song = song,
                            strings = strings,
                            isFavorite = false,
                            isCurrent = index == playback.currentIndex,
                            onClick = { onSelectIndex(index) },
                            onToggleFavorite = {},
                            onAddToQueue = {},
                            onAddToPlaylist = {},
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            Text(
                                text = strings.delete,
                                color = com.glassmusic.app.ui.theme.GlassColors.Danger,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier
                                    .clickable { onRemoveIndex(index) }
                                    .padding(6.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
