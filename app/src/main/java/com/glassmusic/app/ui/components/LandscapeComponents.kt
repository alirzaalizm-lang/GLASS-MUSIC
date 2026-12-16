package com.glassmusic.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.glassmusic.app.data.settings.VisualPrefs
import com.glassmusic.app.playback.PlaybackSnapshot
import com.glassmusic.app.ui.localization.AppStrings
import com.glassmusic.app.ui.theme.GlassButton
import com.glassmusic.app.ui.theme.GlassCard
import com.glassmusic.app.ui.theme.GlassColors
import com.glassmusic.app.ui.theme.SongArtwork
import com.glassmusic.app.ui.theme.TimeText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun LandscapeNowPlaying(
    playback: PlaybackSnapshot,
    strings: AppStrings,
    visual: VisualPrefs,
    clock24Hour: Boolean,
    showVisualizer: Boolean,
    isFavorite: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSeek: (Long) -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val song = playback.currentSong
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        SongArtwork(
            song = song,
            modifier = Modifier
                .fillMaxHeight()
                .weight(0.42f),
            cornerRadius = 28.dp,
        )
        Column(
            modifier = Modifier
                .weight(0.58f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song?.title ?: strings.nothingPlaying,
                        style = MaterialTheme.typography.headlineMedium,
                        color = GlassColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = song?.artist?.ifEmpty { strings.unknownArtist } ?: strings.nothingPlayingHint,
                        style = MaterialTheme.typography.titleMedium,
                        color = GlassColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                LandscapeClock(clock24Hour)
            }
            GlassCard(modifier = Modifier.fillMaxWidth(), padding = 14.dp) {
                if (showVisualizer) {
                    LiveWaveform(
                        isPlaying = playback.isPlaying,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                }
                PlaybackProgress(
                    positionMs = playback.positionMs,
                    durationMs = playback.durationMs,
                    onSeek = onSeek,
                    compact = true,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassButton(
                        onClick = onShuffle,
                        icon = Icons.Filled.Shuffle,
                        contentDescription = strings.shuffle,
                        highlighted = playback.shuffle,
                        size = 40.dp,
                    )
                    GlassButton(onClick = onPrevious, icon = Icons.Filled.SkipPrevious, contentDescription = strings.previous, size = 48.dp)
                    GlassButton(
                        onClick = onPlayPause,
                        icon = if (playback.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (playback.isPlaying) strings.pause else strings.play,
                        highlighted = true,
                        size = 64.dp,
                    )
                    GlassButton(onClick = onNext, icon = Icons.Filled.SkipNext, contentDescription = strings.next, size = 48.dp)
                    GlassButton(
                        onClick = onRepeat,
                        icon = if (playback.repeatMode == 2) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                        contentDescription = strings.repeat,
                        highlighted = playback.repeatMode != 0,
                        size = 40.dp,
                    )
                    GlassButton(
                        onClick = onToggleFavorite,
                        icon = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = strings.favorites,
                        highlighted = isFavorite,
                        tint = Color(0xFFFF6B8A),
                        size = 40.dp,
                    )
                    GlassButton(onClick = onOpenQueue, icon = Icons.Filled.QueueMusic, contentDescription = strings.queue, size = 40.dp)
                }
            }
        }
    }
}

@Composable
private fun LandscapeClock(clock24Hour: Boolean) {
    var time by remember { mutableStateOf(currentClockText(clock24Hour)) }
    LaunchedEffect(clock24Hour) {
        while (isActive) {
            time = currentClockText(clock24Hour)
            kotlinx.coroutines.delay(1000)
        }
    }
    Box(
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.08f), CircleShape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            text = time,
            style = MaterialTheme.typography.titleMedium,
            color = GlassColors.TextPrimary,
            fontWeight = FontWeight.Medium,
        )
    }
}

private fun currentClockText(clock24Hour: Boolean): String {
    val pattern = if (clock24Hour) "HH:mm" else "h:mm a"
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
}

@Composable
private fun LiveWaveform(isPlaying: Boolean, modifier: Modifier = Modifier) {
    // Visualizer for landscape mode. Uses a lightweight, amplitude-modulated animation driven by
    // playback state so it works without microphone or screen-capture permissions.
    val transition = rememberInfiniteTransition(label = "landscapeVisualizer")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "landscapePhase",
    )
    val accent = Color(com.glassmusic.app.ui.theme.LocalVisualPrefs.current.accentColor)
    Canvas(modifier = modifier) {
        val barCount = 32
        val gap = size.width * 0.01f
        val barWidth = (size.width - gap * (barCount - 1)) / barCount
        for (i in 0 until barCount) {
            val seed = abs(sin((i * 0.42f + phase * PI * 2).toDouble())).toFloat()
            val secondary = abs(sin((i * 0.17f + phase * PI * 4 + 0.7).toDouble())).toFloat()
            val amplitude = if (isPlaying) (0.16f + 0.84f * (seed * 0.6f + secondary * 0.4f)) else 0.1f
            val barHeight = size.height * amplitude
            val x = i * (barWidth + gap)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(accent.copy(alpha = 0.85f), accent.copy(alpha = 0.16f)),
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
