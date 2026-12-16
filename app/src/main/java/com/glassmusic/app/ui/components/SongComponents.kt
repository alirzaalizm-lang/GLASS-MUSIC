package com.glassmusic.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.glassmusic.app.model.Playlist
import com.glassmusic.app.model.Song
import com.glassmusic.app.ui.localization.AppStrings
import com.glassmusic.app.ui.theme.GlassColors
import com.glassmusic.app.ui.theme.SongArtwork
import com.glassmusic.app.ui.theme.TimeText
import com.glassmusic.app.ui.theme.LocalVisualPrefs

@Composable
fun SongRow(
    song: Song,
    strings: AppStrings,
    isFavorite: Boolean,
    isCurrent: Boolean = false,
    isPlaying: Boolean = false,
    playlists: List<Playlist> = emptyList(),
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToQueue: () -> Unit,
    onAddToPlaylist: (Long) -> Unit,
    modifier: Modifier = Modifier,
    artworkSize: Dp = 48.dp,
) {
    var menuOpen by remember { mutableStateOf(false) }
    var playlistMenuOpen by remember { mutableStateOf(false) }
    val accent = Color(LocalVisualPrefs.current.accentColor)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SongArtwork(
            song = song,
            modifier = Modifier.size(artworkSize),
            cornerRadius = 12.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isCurrent) accent else GlassColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = buildString {
                    append(song.artist.ifEmpty { strings.unknownArtist })
                    if (song.album.isNotEmpty()) append(" · ").append(song.album)
                },
                style = MaterialTheme.typography.bodySmall,
                color = GlassColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        TimeText(song.durationMs)
        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = if (isFavorite) strings.removeFromFavorites else strings.addToFavorites,
                tint = if (isFavorite) Color(0xFFFF6B8A) else GlassColors.TextMuted,
            )
        }
        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Filled.MoreVert, contentDescription = strings.done, tint = GlassColors.TextSecondary)
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text(strings.addToQueue) },
                    onClick = {
                        menuOpen = false
                        onAddToQueue()
                    },
                )
                DropdownMenuItem(
                    text = { Text(strings.addToPlaylist) },
                    onClick = {
                        menuOpen = false
                        playlistMenuOpen = true
                    },
                    enabled = playlists.isNotEmpty(),
                )
            }
            DropdownMenu(expanded = playlistMenuOpen, onDismissRequest = { playlistMenuOpen = false }) {
                playlists.forEach { playlist ->
                    DropdownMenuItem(
                        text = { Text(playlist.name) },
                        onClick = {
                            playlistMenuOpen = false
                            onAddToPlaylist(playlist.id)
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun ArtworkTile(
    title: String,
    subtitle: String? = null,
    artworkSong: Song? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(contentAlignment = Alignment.BottomStart) {
            SongArtwork(
                song = artworkSong,
                modifier = Modifier
                    .fillMaxWidth()
                    .size(140.dp),
                cornerRadius = 20.dp,
            )
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .padding(8.dp)
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(badge, style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = GlassColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = GlassColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun PlaceholderArtwork(modifier: Modifier = Modifier, accentHex: Long = 0xFF7DD3FC) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(Color(accentHex), Color(0xFF202A4C), Color(0xFF0B1020)),
            ),
            RoundedCornerShape(20.dp),
        ),
    )
}
