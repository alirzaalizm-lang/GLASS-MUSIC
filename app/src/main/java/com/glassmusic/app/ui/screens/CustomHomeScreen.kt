package com.glassmusic.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.glassmusic.app.data.settings.HomePrefs
import com.glassmusic.app.model.Playlist
import com.glassmusic.app.model.Song
import com.glassmusic.app.playback.PlaybackSnapshot
import com.glassmusic.app.ui.components.AudioVisualizer
import com.glassmusic.app.ui.components.MiniPlayerBar
import com.glassmusic.app.ui.components.SongRow
import com.glassmusic.app.ui.localization.AppStrings
import com.glassmusic.app.ui.theme.EmptyState
import com.glassmusic.app.ui.theme.GlassCard
import com.glassmusic.app.ui.theme.GlassColors
import com.glassmusic.app.ui.theme.GlassPill
import com.glassmusic.app.ui.theme.SectionTitle

@Composable
fun CustomHomeScreen(
    homePrefs: HomePrefs,
    playback: PlaybackSnapshot,
    strings: AppStrings,
    recentlyPlayed: List<Song>,
    favorites: List<Song>,
    playlists: List<Playlist>,
    favoriteIds: Set<Long>,
    onPlaySong: (Song) -> Unit,
    onPlayPlaylist: (Playlist) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onAddToPlaylist: (Long, Long) -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onOpenPlayer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 24.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Column(Modifier.padding(horizontal = 18.dp)) {
                Text(strings.customHome, style = MaterialTheme.typography.headlineMedium, color = GlassColors.TextPrimary)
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
        if (homePrefs.customShowVisualizer && playback.currentSong != null) {
            item {
                GlassCard(Modifier.padding(horizontal = 14.dp).fillMaxWidth(), padding = 14.dp) {
                    AudioVisualizer(
                        isPlaying = playback.isPlaying,
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                    )
                }
            }
        }
        if (homePrefs.customShowPlaylists && playlists.isNotEmpty()) {
            item { SectionTitle(strings.playlists, Modifier.padding(horizontal = 18.dp)) }
            items(playlists, key = { "custom-pl-${it.id}" }) { playlist ->
                GlassCard(
                    Modifier.padding(horizontal = 14.dp).fillMaxWidth(),
                    padding = 12.dp,
                ) {
                    Text(playlist.name, style = MaterialTheme.typography.titleSmall, color = GlassColors.TextPrimary)
                    Text(strings.songCount(playlist.songIds.size), style = MaterialTheme.typography.bodySmall, color = GlassColors.TextSecondary)
                    GlassPill(
                        text = strings.play,
                        selected = true,
                        onClick = { onPlayPlaylist(playlist) },
                    )
                }
            }
        }
        if (homePrefs.customShowRecent && recentlyPlayed.isNotEmpty()) {
            item { SectionTitle(strings.recentlyPlayed, Modifier.padding(horizontal = 18.dp)) }
            items(recentlyPlayed.take(6), key = { "custom-recent-${it.id}" }) { song ->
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
        if (homePrefs.customShowFavorites && favorites.isNotEmpty()) {
            item { SectionTitle(strings.favorites, Modifier.padding(horizontal = 18.dp)) }
            items(favorites.take(6), key = { "custom-fav-${it.id}" }) { song ->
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
        if ((!homePrefs.customShowRecent || recentlyPlayed.isEmpty()) &&
            (!homePrefs.customShowFavorites || favorites.isEmpty()) &&
            (!homePrefs.customShowPlaylists || playlists.isEmpty())
        ) {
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
