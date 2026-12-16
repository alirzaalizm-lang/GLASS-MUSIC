package com.glassmusic.app.ui.components

import android.content.Context
import android.media.AudioManager
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.glassmusic.app.data.settings.VisualPrefs
import com.glassmusic.app.model.ControlStyle
import com.glassmusic.app.playback.PlaybackSnapshot
import com.glassmusic.app.ui.localization.AppStrings
import com.glassmusic.app.ui.theme.GlassButton
import com.glassmusic.app.ui.theme.GlassCard
import com.glassmusic.app.ui.theme.GlassColors
import com.glassmusic.app.ui.theme.TimeText
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun PlaybackControlsPanel(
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
    onQueue: () -> Unit,
    modifier: Modifier = Modifier,
    showSecondaryRow: Boolean = true,
) {
    val accent = Color(visual.accentColor)
    val repeatIcon = if (playback.repeatMode == 2) Icons.Filled.RepeatOne else Icons.Filled.Repeat
    val playIcon = if (playback.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (showSecondaryRow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassButton(
                    onClick = onShuffle,
                    icon = Icons.Filled.Shuffle,
                    contentDescription = strings.shuffle,
                    highlighted = playback.shuffle,
                    size = 44.dp,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    GlassButton(
                        onClick = onToggleFavorite,
                        icon = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = strings.favorites,
                        highlighted = isFavorite,
                        tint = Color(0xFFFF6B8A),
                        size = 44.dp,
                    )
                    GlassButton(
                        onClick = onQueue,
                        icon = Icons.Filled.QueueMusic,
                        contentDescription = strings.queue,
                        size = 44.dp,
                    )
                }
                GlassButton(
                    onClick = onRepeat,
                    icon = repeatIcon,
                    contentDescription = strings.repeatLabel(playback.repeatMode),
                    highlighted = playback.repeatMode != 0,
                    size = 44.dp,
                )
            }
        }

        when (visual.controlStyle) {
            ControlStyle.CINEMATIC_CENTER_PLAY -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassButton(onClick = onPrevious, icon = Icons.Filled.SkipPrevious, contentDescription = strings.previous, size = 54.dp)
                IlluminatedPlayButton(playback, playIcon, strings, accent, 92.dp, onPlayPause, glow = false)
                GlassButton(onClick = onNext, icon = Icons.Filled.SkipNext, contentDescription = strings.next, size = 54.dp)
            }

            ControlStyle.FUTURISTIC_ILLUMINATED -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassButton(onClick = onPrevious, icon = Icons.Filled.SkipPrevious, contentDescription = strings.previous, size = 56.dp, highlighted = true, tint = accent.copy(alpha = 0.5f))
                IlluminatedPlayButton(playback, playIcon, strings, accent, 76.dp, onPlayPause, glow = true)
                GlassButton(onClick = onNext, icon = Icons.Filled.SkipNext, contentDescription = strings.next, size = 56.dp, highlighted = true, tint = accent.copy(alpha = 0.5f))
            }

            ControlStyle.MINIMAL_ROUNDED -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassButton(onClick = onPrevious, icon = Icons.Filled.SkipPrevious, contentDescription = strings.previous, size = 52.dp)
                GlassButton(onClick = onPlayPause, icon = playIcon, contentDescription = if (playback.isPlaying) strings.pause else strings.play, highlighted = true, size = 68.dp)
                GlassButton(onClick = onNext, icon = Icons.Filled.SkipNext, contentDescription = strings.next, size = 52.dp)
            }

            ControlStyle.COMBINED -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassButton(onClick = onPrevious, icon = Icons.Filled.SkipPrevious, contentDescription = strings.previous, size = 54.dp)
                IlluminatedPlayButton(playback, playIcon, strings, accent, 78.dp, onPlayPause, glow = true)
                GlassButton(onClick = onNext, icon = Icons.Filled.SkipNext, contentDescription = strings.next, size = 54.dp)
            }
        }
    }
}

@Composable
private fun IlluminatedPlayButton(
    playback: PlaybackSnapshot,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    strings: AppStrings,
    accent: Color,
    size: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    glow: Boolean,
) {
    Box(contentAlignment = Alignment.Center) {
        if (glow) {
            Canvas(Modifier.size(size + 28.dp)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(accent.copy(alpha = 0.45f), Color.Transparent),
                        radius = this.size.minDimension * 0.5f,
                    ),
                    radius = this.size.minDimension * 0.5f,
                )
            }
        }
        GlassButton(
            onClick = onClick,
            icon = icon,
            contentDescription = if (playback.isPlaying) strings.pause else strings.play,
            highlighted = true,
            tint = accent,
            size = size,
        )
    }
}

@Composable
fun PlaybackProgress(
    positionMs: Long,
    durationMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val visualPreview = com.glassmusic.app.ui.theme.LocalVisualPrefs.current
    val accent = Color(visualPreview.accentColor)
    val safeDuration = durationMs.coerceAtLeast(1L)
    var dragValue by remember { mutableStateOf<Float?>(null) }
    val progress = dragValue ?: (positionMs.toFloat() / safeDuration).coerceIn(0f, 1f)

    Column(modifier = modifier.fillMaxWidth()) {
        Slider(
            value = progress,
            onValueChange = { dragValue = it },
            onValueChangeFinished = {
                dragValue?.let { onSeek((it * safeDuration).toLong()) }
                dragValue = null
            },
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.16f),
            ),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TimeText((progress * safeDuration).toLong())
            if (!compact) TimeText(durationMs)
        }
    }
}

@Composable
fun VolumeControl(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val audioManager = remember { context.getSystemService(AudioManager::class.java) }
    val maxVolume = remember { audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 1 }
    var current by remember {
        mutableStateOf(audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC)?.coerceIn(0, maxVolume) ?: 0)
    }
    val accent = Color(com.glassmusic.app.ui.theme.LocalVisualPrefs.current.accentColor)
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = GlassColors.TextSecondary, modifier = Modifier.size(20.dp))
        Slider(
            value = current.toFloat(),
            valueRange = 0f..maxVolume.toFloat(),
            onValueChange = { value ->
                val newValue = value.toInt().coerceIn(0, maxVolume)
                if (newValue != current) {
                    current = newValue
                    runCatching { audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, newValue, 0) }
                }
            },
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.16f),
            ),
        )
    }
}

@Composable
fun AudioVisualizer(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    accent: Color = Color(com.glassmusic.app.ui.theme.LocalVisualPrefs.current.accentColor),
) {
    val transition = rememberInfiniteTransition(label = "visualizer")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "visualizerPhase",
    )
    Canvas(modifier = modifier) {
        val barCount = 28
        val gap = size.width * 0.012f
        val barWidth = (size.width - gap * (barCount - 1)) / barCount
        for (i in 0 until barCount) {
            val seed = abs(sin((i * 0.55f + phase * PI * 2).toDouble())).toFloat()
            val secondary = abs(sin((i * 0.21f + phase * PI * 4 + 1.3).toDouble())).toFloat()
            val amplitude = if (isPlaying) (0.18f + 0.82f * (seed * 0.65f + secondary * 0.35f)) else 0.12f
            val barHeight = size.height * amplitude
            val x = i * (barWidth + gap)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(accent.copy(alpha = 0.85f), accent.copy(alpha = 0.15f)),
                    startY = size.height - barHeight,
                    endY = size.height,
                ),
                topLeft = Offset(x, size.height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}

@Composable
fun MiniPlayerBar(
    playback: PlaybackSnapshot,
    strings: AppStrings,
    onClick: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val song = playback.currentSong ?: return
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        padding = 12.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(playback.dominantColor ?: 0xFF7DD3FC),
                                Color(playback.secondaryColor ?: 0xFFC084FC),
                            ),
                        ),
                        RoundedCornerShape(12.dp),
                    ),
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = GlassColors.TextPrimary,
                    maxLines = 1,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = song.artist.ifEmpty { strings.unknownArtist },
                    style = MaterialTheme.typography.bodySmall,
                    color = GlassColors.TextSecondary,
                    maxLines = 1,
                )
            }
            GlassButton(
                onClick = onPlayPause,
                icon = if (playback.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (playback.isPlaying) strings.pause else strings.play,
                highlighted = true,
                size = 42.dp,
            )
            GlassButton(
                onClick = onNext,
                icon = Icons.Filled.SkipNext,
                contentDescription = strings.next,
                size = 38.dp,
            )
        }
        Spacer(Modifier.height(8.dp))
        val duration = playback.durationMs.coerceAtLeast(1L)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(50)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((playback.positionMs.toFloat() / duration).coerceIn(0f, 1f))
                    .height(3.dp)
                    .background(Color(com.glassmusic.app.ui.theme.LocalVisualPrefs.current.accentColor), RoundedCornerShape(50)),
            )
        }
    }
}
