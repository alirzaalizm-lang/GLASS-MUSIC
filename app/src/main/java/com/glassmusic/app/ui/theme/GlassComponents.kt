package com.glassmusic.app.ui.theme

import android.graphics.BitmapFactory
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.glassmusic.app.model.Song

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    padding: Dp = 18.dp,
    cornerRadius: Dp? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val visual = LocalVisualPrefs.current
    val radius = cornerRadius ?: (14.dp + 18.dp * visual.cornerRoundness)
    val alpha = visual.glassTransparency.coerceIn(0.25f, 0.9f)
    val shape = RoundedCornerShape(radius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        GlassColors.GlassTint.copy(alpha = alpha * 0.24f),
                        GlassColors.GlassTint.copy(alpha = alpha * 0.07f),
                    ),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = visual.edgeHighlights * 0.55f),
                        Color.White.copy(alpha = visual.edgeHighlights * 0.08f),
                    ),
                ),
                shape = shape,
            ),
    ) {
        // Frost texture layer: subtle speckled highlights controlled by frostIntensity.
        if (visual.frostIntensity > 0.01f) {
            Canvas(Modifier.matchParentSize()) {
                val density = visual.frostIntensity.coerceIn(0f, 1f)
                val step = 14f
                var y = 6f
                var row = 0
                while (y < size.height) {
                    var x = if (row % 2 == 0) 5f else 12f
                    while (x < size.width) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.05f * density),
                            radius = 1.1f,
                            center = Offset(x, y),
                        )
                        x += step
                    }
                    y += step
                    row++
                }
            }
        }
        if (visual.glassReflections > 0.02f) {
            Canvas(Modifier.matchParentSize()) {
                drawLine(
                    color = GlassColors.GlassReflection.copy(alpha = visual.glassReflections * 0.4f),
                    start = Offset(size.width * 0.06f, 1.5f),
                    end = Offset(size.width * 0.6f, 1.5f),
                    strokeWidth = 2.5f,
                )
            }
        }
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    icon: ImageVector? = null,
    label: String? = null,
    contentDescription: String? = null,
    highlighted: Boolean = false,
    tint: Color? = null,
    enabled: Boolean = true,
) {
    val visual = LocalVisualPrefs.current
    val accent = tint ?: Color(visual.accentColor)
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 120),
        label = "glassButtonPress",
    )
    val bg = if (highlighted) {
        Brush.linearGradient(listOf(accent.copy(alpha = 0.85f), accent.copy(alpha = 0.5f)))
    } else {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.05f)))
    }
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(CircleShape)
            .background(bg, CircleShape)
            .border(
                1.dp,
                if (highlighted) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = visual.edgeHighlights * 0.42f),
                CircleShape,
            )
            .then(
                if (enabled) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick,
                    )
                } else Modifier,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (highlighted) Color(0xFF061018) else Color.White.copy(alpha = if (enabled) 0.92f else 0.35f),
                modifier = Modifier.size(size * 0.46f),
            )
        } else if (label != null) {
            Text(
                text = label,
                color = if (highlighted) Color(0xFF061018) else Color.White.copy(alpha = if (enabled) 0.92f else 0.35f),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun GlassPill(
    text: String,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val visual = LocalVisualPrefs.current
    val accent = Color(visual.accentColor)
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                if (selected) accent.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.08f),
                shape,
            )
            .border(1.dp, Color.White.copy(alpha = if (selected) 0.7f else 0.18f), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (selected) Color(0xFF061018) else GlassColors.TextSecondary,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun GlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val visual = LocalVisualPrefs.current
    val lighting = LocalLightingPrefs.current
    val playback = LocalPlaybackSnapshot.current
    val accent = Color(visual.accentColor)
    val targetPrimary = if (lighting.colorMode == com.glassmusic.app.model.LightingColorMode.MANUAL) {
        Color(lighting.primaryColor)
    } else {
        playback.dominantColor?.let { Color(it) } ?: Color(lighting.primaryColor)
    }
    val targetSecondary = if (lighting.colorMode == com.glassmusic.app.model.LightingColorMode.MANUAL) {
        Color(lighting.secondaryColor)
    } else {
        playback.secondaryColor?.let { Color(it) } ?: Color(lighting.secondaryColor)
    }
    val colorTransitionMs = (1400 - 900 * visual.animationSpeed.coerceIn(0f, 1f)).toInt().coerceIn(300, 1600)
    val primary by androidx.compose.animation.animateColorAsState(
        targetValue = targetPrimary,
        animationSpec = androidx.compose.animation.core.tween(colorTransitionMs),
        label = "ambientPrimary",
    )
    val secondary by androidx.compose.animation.animateColorAsState(
        targetValue = targetSecondary,
        animationSpec = androidx.compose.animation.core.tween(colorTransitionMs),
        label = "ambientSecondary",
    )
    val animated = remember { androidx.compose.animation.core.Animatable(0f) }
    val motionStrength = visual.animationStrength()
    if (motionStrength > 0.01f && lighting.enabled) {
        LaunchedEffect(lighting.enabled, lighting.speed, visual.animationSpeed, visual.animationIntensity) {
            val duration = (18000 - 12000 * lighting.speed.coerceIn(0f, 1f)).toInt().coerceIn(4000, 26000)
            while (true) {
                animated.animateTo(1f, androidx.compose.animation.core.tween(duration, easing = androidx.compose.animation.core.LinearEasing))
                animated.snapTo(0f)
            }
        }
    }
    val t = animated.value
    val phase1 = kotlin.math.sin(t * Math.PI * 2).toFloat()
    val phase2 = kotlin.math.cos(t * Math.PI * 2).toFloat()
    val lightingAlpha = if (lighting.enabled) {
        (lighting.intensity * lighting.visibility * 0.42f).coerceIn(0f, 0.6f)
    } else 0f
    val movement = (visual.lightingMovement * 0.55f + visual.animationIntensity * 0.45f).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(GlassColors.BackgroundTop, GlassColors.BackgroundMid, GlassColors.BackgroundBottom),
                ),
            ),
    ) {
        if (lightingAlpha > 0.01f) {
            Canvas(Modifier.matchParentSize()) {
                val base = size.minDimension * 0.62f
                val offset1 = base * 0.55f * movement
                val center1 = Offset(size.width * 0.22f + phase1 * offset1, size.height * 0.2f + phase2 * offset1)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(primary.copy(alpha = lightingAlpha), Color.Transparent),
                        center = center1,
                        radius = base,
                    ),
                    radius = base,
                    center = center1,
                )
                val center2 = Offset(size.width * 0.78f - phase2 * offset1, size.height * 0.7f + phase1 * offset1)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(secondary.copy(alpha = lightingAlpha * 0.9f), Color.Transparent),
                        center = center2,
                        radius = base * 0.9f,
                    ),
                    radius = base * 0.9f,
                    center = center2,
                )
                if (lighting.effects) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(accent.copy(alpha = lightingAlpha * 0.35f), Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.55f),
                            radius = base * 0.7f,
                        ),
                        radius = base * 0.7f,
                        center = Offset(size.width * 0.5f, size.height * 0.55f),
                    )
                }
            }
        }
        content()
    }
}

private fun com.glassmusic.app.data.settings.VisualPrefs.animationStrength(): Float =
    (animationSpeed * 0.6f + animationIntensity * 0.4f)

@Composable
fun SongArtwork(
    song: Song?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp? = null,
) {
    val visual = LocalVisualPrefs.current
    val radius = cornerRadius ?: (18.dp + 22.dp * visual.cornerRoundness)
    val shape = RoundedCornerShape(radius)
    val artworkModel = song?.artworkUri
    val fallbackModel = song?.uri
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(visual.accentColor).copy(alpha = 0.55f),
                        Color(0xFF232D52),
                        Color(0xFF0B1020),
                    ),
                ),
            )
            .border(1.dp, Color.White.copy(alpha = 0.14f * visual.edgeHighlights), shape),
        contentAlignment = Alignment.Center,
    ) {
        if (artworkModel != null || fallbackModel != null) {
            coil.compose.SubcomposeAsyncImage(
                model = coil.request.ImageRequest.Builder(LocalContext.current)
                    .data(artworkModel ?: fallbackModel)
                    .crossfade(true)
                    .build(),
                contentDescription = song?.title ?: "Album artwork",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { DefaultArtworkGlyph() },
                error = { DefaultArtworkGlyph() },
            )
        } else {
            DefaultArtworkGlyph()
        }
    }
}

@Composable
private fun DefaultArtworkGlyph() {
    val visual = LocalVisualPrefs.current
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(38.dp)) {
            val c = Color(visual.accentColor).copy(alpha = 0.95f)
            val stemWidth = size.width * 0.13f
            val stemLeft = size.width * 0.58f
            drawLine(
                color = c,
                start = Offset(stemLeft, size.height * 0.12f),
                end = Offset(stemLeft, size.height * 0.72f),
                strokeWidth = stemWidth,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            )
            drawLine(
                color = c,
                start = Offset(stemLeft, size.height * 0.14f),
                end = Offset(size.width * 0.88f, size.height * 0.3f),
                strokeWidth = stemWidth,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            )
            drawOval(
                color = c,
                topLeft = Offset(size.width * 0.18f, size.height * 0.56f),
                size = Size(size.width * 0.46f, size.height * 0.32f),
            )
        }
    }
}

@Composable
fun TimeText(ms: Long, modifier: Modifier = Modifier) {
    val totalSec = (ms.coerceAtLeast(0L)) / 1000
    val hours = totalSec / 3600
    val minutes = (totalSec % 3600) / 60
    val seconds = totalSec % 60
    val text = if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds) else "%d:%02d".format(minutes, seconds)
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = GlassColors.TextSecondary,
    )
}

@Composable
fun EmptyState(
    title: String,
    hint: String? = null,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GlassColors.TextMuted,
                modifier = Modifier.size(44.dp),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = GlassColors.TextPrimary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        if (hint != null) {
            Text(
                text = hint,
                style = MaterialTheme.typography.bodyMedium,
                color = GlassColors.TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
        if (action != null) {
            Spacer(Modifier.height(4.dp))
            action()
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(vertical = 6.dp),
        style = MaterialTheme.typography.titleMedium,
        color = GlassColors.TextPrimary,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
fun Badge(text: String, modifier: Modifier = Modifier, color: Color = Color(LocalVisualPrefs.current.accentColor)) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.18f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@Composable
fun RowScope.SelectableCard(
    selected: Boolean,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
) {
    val visual = LocalVisualPrefs.current
    val accent = Color(visual.accentColor)
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .weight(1f)
            .clip(shape)
            .background(if (selected) accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.07f), shape)
            .border(1.dp, if (selected) accent.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.14f), shape)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = if (selected) accent else GlassColors.TextSecondary, modifier = Modifier.size(22.dp))
        }
        Text(title, style = MaterialTheme.typography.labelLarge, color = GlassColors.TextPrimary)
        if (subtitle != null) {
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = GlassColors.TextSecondary)
        }
    }
}

fun loadArtworkBitmap(context: android.content.Context, uri: android.net.Uri?, maxSize: Int = 512): android.graphics.Bitmap? {
    if (uri == null) return null
    return runCatching {
        val resolver = context.contentResolver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && uri.toString().startsWith("content://media")) {
            resolver.loadThumbnail(uri, android.util.Size(maxSize, maxSize), null)
        } else {
            resolver.openInputStream(uri)?.use { stream ->
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeStream(stream, null, opts)
                stream.close()
                val sample = calculateInSampleSize(opts.outWidth, opts.outHeight, maxSize)
                val opts2 = BitmapFactory.Options().apply { inSampleSize = sample }
                resolver.openInputStream(uri)?.use { stream2 -> BitmapFactory.decodeStream(stream2, null, opts2) }
            }
        }
    }.getOrNull()
}

private fun calculateInSampleSize(width: Int, height: Int, maxSize: Int): Int {
    var sample = 1
    var w = width
    var h = height
    while (w / 2 >= maxSize && h / 2 >= maxSize) {
        w /= 2
        h /= 2
        sample *= 2
    }
    return sample
}
