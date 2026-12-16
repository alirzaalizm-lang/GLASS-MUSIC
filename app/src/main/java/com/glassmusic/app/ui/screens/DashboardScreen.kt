package com.glassmusic.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.glassmusic.app.model.Playlist
import com.glassmusic.app.model.Song
import com.glassmusic.app.playback.PlaybackSnapshot
import com.glassmusic.app.ui.components.AudioVisualizer
import com.glassmusic.app.ui.components.ArtworkTile
import com.glassmusic.app.ui.components.MiniPlayerBar
import com.glassmusic.app.ui.components.SongRow
import com.glassmusic.app.ui.localization.AppStrings
import com.glassmusic.app.ui.theme.EmptyState
import com.glassmusic.app.ui.theme.GlassCard
import com.glassmusic.app.ui.theme.GlassColors
import com.glassmusic.app.ui.theme.GlassPill
import com.glassmusic.app.ui.theme.SectionTitle

@Composable
fun DashboardScreen(
    playback: PlaybackSnapshot,
    strings: AppStrings,
    recentlyPlayed: List<Song>,
    favorites: List<Song>,
    albums: List<com.glassmusic.app.model.AlbumGroup>,
    playlists: List<Playlist>,
    favoriteIds: Set<Long>,
    showVisualizer: Boolean,
    onPlayPlaylist: (Playlist) -> Unit,
    onPlayAlbum: (com.glassmusic.app.model.AlbumGroup) -> Unit,
    onPlaySong: (Song) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onAddToPlaylist: (Long, Long) -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onOpenPlayer: () -> Unit,
    onOpenLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 120.dp, top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column(Modifier.padding(horizontal = 18.dp)) {
                Text(strings.dashboard, style = MaterialTheme.typography.headlineMedium, color = GlassColors.TextPrimary)
                Text(strings.tagline, style = MaterialTheme.typography.bodySmall, color = GlassColors.TextSecondary)
            }
        }
        item {
            if (playback.currentSong != null) {
                MiniPlayerBar(
                    playback = playback,
                    strings = strings,
                    onClick = onOpenPlayer,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    modifier = Modifier.padding(horizontal = 14.dp),
                )
            }
        }
        if (showVisualizer && playback.currentSong != null) {
            item {
                GlassCard(Modifier.padding(horizontal = 14.dp).fillMaxWidth(), padding = 14.dp) {
                    AudioVisualizer(
                        isPlaying = playback.isPlaying,
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GlassPill(text = strings.library, onClick = onOpenLibrary)
                GlassPill(text = strings.playlists, onClick = onOpenLibrary)
            }
        }
        if (albums.isNotEmpty()) {
            item { SectionTitle(strings.albums, Modifier.padding(horizontal = 18.dp)) }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 14.dp)) {
                    items(albums) { album ->
                        ArtworkTile(
                            title = album.name,
                            subtitle = album.artist,
                            artworkSong = album.representative,
                            onClick = { onPlayAlbum(album) },
                        )
                    }
                }
            }
        }
        if (playlists.isNotEmpty()) {
            item { SectionTitle(strings.playlists, Modifier.padding(horizontal = 18.dp)) }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(playlists, key = { it.id }) { playlist ->
                        GlassPill(
                            text = playlist.name,
                            onClick = { onPlayPlaylist(playlist) },
                        )
                    }
                }
            }
        }
        if (recentlyPlayed.isNotEmpty()) {
            item { SectionTitle(strings.recentlyPlayed, Modifier.padding(horizontal = 18.dp)) }
            items(recentlyPlayed.take(6), key = { "recent-${it.id}" }) { song ->
                SongRow(
                    song = song,
                    strings = strings,
                    isFavorite = favoriteIds.contains(song.id),
                    isCurrent = playback.currentSong?.id == song.id && playback.isPlaying,
                    playlists = playlists,
                    onClick = { onPlaySong(song) },
                    onToggleFavorite = { onToggleFavorite(song.id) },
                    onAddToQueue = { onAddToQueue(song) },
                    onAddToPlaylist = { playlistId -> onAddToPlaylist(playlistId, song.id) },
                )
            }
        }
        if (favorites.isNotEmpty()) {
            item { SectionTitle(strings.favorites, Modifier.padding(horizontal = 18.dp)) }
            items(favorites.take(6), key = { "fav-${it.id}" }) { song ->
                SongRow(
                    song = song,
                    strings = strings,
                    isFavorite = true,
                    isCurrent = playback.currentSong?.id == song.id && playback.isPlaying,
                    playlists = playlists,
                    onClick = { onPlaySong(song) },
                    onToggleFavorite = { onToggleFavorite(song.id) },
                    onAddToQueue = { onAddToQueue(song) },
                    onAddToPlaylist = { playlistId -> onAddToPlaylist(playlistId, song.id) },
                )
            }
        }
        if (albums.isEmpty() && recentlyPlayed.isEmpty() && favorites.isEmpty()) {
            item {
                GlassCard(Modifier.padding(18.dp).fillMaxWidth()) {
                    EmptyState(
                        title = strings.emptyLibrary,
                        hint = strings.emptyLibraryHint,
                        icon = Icons.Filled.LibraryMusic,
                    )
                }
            }
        }
    }
}
