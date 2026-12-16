package com.glassmusic.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.glassmusic.app.data.media.LibraryLoadState
import com.glassmusic.app.model.LibraryTab
import com.glassmusic.app.model.Playlist
import com.glassmusic.app.model.Song
import com.glassmusic.app.model.SongSort
import com.glassmusic.app.ui.LibraryUiState
import com.glassmusic.app.ui.components.ArtworkTile
import com.glassmusic.app.ui.components.SongRow
import com.glassmusic.app.ui.localization.AppStrings
import com.glassmusic.app.ui.theme.EmptyState
import com.glassmusic.app.ui.theme.GlassCard
import com.glassmusic.app.ui.theme.GlassColors
import com.glassmusic.app.ui.theme.GlassPill
import com.glassmusic.app.ui.theme.SectionTitle
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.clip

@Composable
fun LibraryScreen(
    state: LibraryUiState,
    strings: AppStrings,
    favoriteIds: Set<Long>,
    currentSongId: Long?,
    isPlaying: Boolean,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onRefresh: () -> Unit,
    onSelectTab: (LibraryTab) -> Unit,
    onQueryChange: (String) -> Unit,
    onSetSort: (SongSort) -> Unit,
    onPlaySong: (Song) -> Unit,
    onPlayAlbum: (com.glassmusic.app.model.AlbumGroup) -> Unit,
    onPlayArtist: (com.glassmusic.app.model.ArtistGroup) -> Unit,
    onPlayPlaylist: (Playlist) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onAddToPlaylist: (Long, Long) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onRenamePlaylist: (Long, String) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onOpenPlaylist: (Long?) -> Unit,
    onRemoveFromPlaylist: (Long, Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCreatePlaylist by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<Playlist?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 18.dp)) {
            Spacer(Modifier.height(26.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = strings.yourLibrary,
                        style = MaterialTheme.typography.headlineMedium,
                        color = GlassColors.TextPrimary,
                    )
                    Text(
                        text = strings.songCount((state.loadState as? LibraryLoadState.Loaded)?.songs?.size ?: 0),
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassColors.TextSecondary,
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Filled.Refresh, contentDescription = strings.refreshLibrary, tint = GlassColors.TextSecondary)
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(strings.searchHint, color = GlassColors.TextMuted) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = GlassColors.TextSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val tabs = listOf(
                    LibraryTab.ALL_SONGS to strings.allSongs,
                    LibraryTab.ARTISTS to strings.artists,
                    LibraryTab.ALBUMS to strings.albums,
                    LibraryTab.RECENTLY_PLAYED to strings.recentlyPlayed,
                    LibraryTab.RECENTLY_ADDED to strings.recentlyAdded,
                    LibraryTab.FAVORITES to strings.favorites,
                    LibraryTab.PLAYLISTS to strings.playlists,
                )
                items(tabs) { (tab, label) ->
                    GlassPill(
                        text = label,
                        selected = state.selectedTab == tab,
                        onClick = { onSelectTab(tab) },
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val sorts = listOf(
                    SongSort.TITLE to strings.sortTitle,
                    SongSort.ARTIST to strings.sortArtist,
                    SongSort.ALBUM to strings.sortAlbum,
                    SongSort.DURATION to strings.sortDuration,
                    SongSort.RECENTLY_ADDED to strings.sortRecent,
                )
                items(sorts) { (sort, label) ->
                    GlassPill(
                        text = label + if (state.sort == sort && state.ascending) " ↑" else if (state.sort == sort) " ↓" else "",
                        selected = state.sort == sort,
                        onClick = { onSetSort(sort) },
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        when (val load = state.loadState) {
            LibraryLoadState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(strings.yourLibrary + "…", color = GlassColors.TextSecondary)
            }
            LibraryLoadState.PermissionRequired -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                GlassCard(Modifier.padding(24.dp)) {
                    EmptyState(
                        title = if (hasPermission) strings.errorPermissionDenied else strings.permissionTitle,
                        hint = strings.permissionMessage,
                        icon = Icons.Filled.Lock,
                        action = {
                            Button(onClick = onRequestPermission) { Text(strings.grantPermission) }
                        },
                    )
                }
            }
            is LibraryLoadState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                GlassCard(Modifier.padding(24.dp)) {
                    EmptyState(
                        title = strings.errorMissingFiles,
                        hint = load.message,
                        icon = Icons.Filled.LibraryMusic,
                        action = { Button(onClick = onRefresh) { Text(strings.refreshLibrary) } },
                    )
                }
            }
            is LibraryLoadState.Loaded -> {
                if (load.songs.isEmpty()) {
                    GlassCard(Modifier.padding(20.dp).fillMaxWidth()) {
                        EmptyState(
                            title = strings.emptyLibrary,
                            hint = strings.emptyLibraryHint,
                            icon = Icons.Filled.LibraryMusic,
                            action = { Button(onClick = onRefresh) { Text(strings.refreshLibrary) } },
                        )
                    }
                } else {
                    val openPlaylist = state.openPlaylistId?.let { id -> state.playlists.firstOrNull { it.id == id } }
                    if (openPlaylist != null) {
                        PlaylistDetail(
                            playlist = openPlaylist,
                            strings = strings,
                            favoriteIds = favoriteIds,
                            currentSongId = currentSongId,
                            isPlaying = isPlaying,
                            playlists = state.playlists,
                            onBack = { onOpenPlaylist(null) },
                            onPlay = { onPlayPlaylist(openPlaylist) },
                            onPlaySong = onPlaySong,
                            onToggleFavorite = onToggleFavorite,
                            onAddToQueue = onAddToQueue,
                            onAddToPlaylist = onAddToPlaylist,
                            onRemoveFromPlaylist = { songId -> onRemoveFromPlaylist(openPlaylist.id, songId) },
                            onRename = { renameTarget = openPlaylist },
                            onDelete = { onDeletePlaylist(openPlaylist.id) },
                        )
                    } else {
                        when (state.selectedTab) {
                            LibraryTab.ALL_SONGS -> SongList(
                                songs = state.filteredSongs,
                                strings = strings,
                                favoriteIds = favoriteIds,
                                currentSongId = currentSongId,
                                isPlaying = isPlaying,
                                playlists = state.playlists,
                                onPlaySong = onPlaySong,
                                onToggleFavorite = onToggleFavorite,
                                onAddToQueue = onAddToQueue,
                                onAddToPlaylist = onAddToPlaylist,
                            )
                            LibraryTab.ARTISTS -> LazyColumn(contentPadding = PaddingValues(bottom = 120.dp)) {
                                items(state.artistGroups) { artist ->
                                    ArtistRow(
                                        artist = artist,
                                        strings = strings,
                                        onClick = { onPlayArtist(artist) },
                                    )
                                }
                            }
                            LibraryTab.ALBUMS -> LazyVerticalGrid(
                                columns = GridCells.Adaptive(150.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, bottom = 120.dp),
                            ) {
                                items(state.albumGroups, key = { "${it.id}-${it.name}" }) { album ->
                                    ArtworkTile(
                                        title = album.name,
                                        subtitle = album.artist.ifEmpty { strings.unknownArtist },
                                        artworkSong = album.representative,
                                        badge = strings.songCount(album.songs.size),
                                        onClick = { onPlayAlbum(album) },
                                    )
                                }
                            }
                            LibraryTab.RECENTLY_PLAYED -> SongList(
                                songs = state.recentSongs.ifEmpty { state.recentlyAdded },
                                strings = strings,
                                favoriteIds = favoriteIds,
                                currentSongId = currentSongId,
                                isPlaying = isPlaying,
                                playlists = state.playlists,
                                onPlaySong = onPlaySong,
                                onToggleFavorite = onToggleFavorite,
                                onAddToQueue = onAddToQueue,
                                onAddToPlaylist = onAddToPlaylist,
                            )
                            LibraryTab.RECENTLY_ADDED -> SongList(
                                songs = state.recentlyAdded,
                                strings = strings,
                                favoriteIds = favoriteIds,
                                currentSongId = currentSongId,
                                isPlaying = isPlaying,
                                playlists = state.playlists,
                                onPlaySong = onPlaySong,
                                onToggleFavorite = onToggleFavorite,
                                onAddToQueue = onAddToQueue,
                                onAddToPlaylist = onAddToPlaylist,
                            )
                            LibraryTab.FAVORITES -> {
                                if (state.favoriteSongs.isEmpty()) {
                                    EmptyState(title = strings.emptySearch)
                                } else {
                                    SongList(
                                        songs = state.favoriteSongs,
                                        strings = strings,
                                        favoriteIds = favoriteIds,
                                        currentSongId = currentSongId,
                                        isPlaying = isPlaying,
                                        playlists = state.playlists,
                                        onPlaySong = onPlaySong,
                                        onToggleFavorite = onToggleFavorite,
                                        onAddToQueue = onAddToQueue,
                                        onAddToPlaylist = onAddToPlaylist,
                                    )
                                }
                            }
                            LibraryTab.PLAYLISTS -> PlaylistsList(
                                playlists = state.playlists,
                                strings = strings,
                                onCreate = { showCreatePlaylist = true },
                                onOpen = { onOpenPlaylist(it.id) },
                                onRename = { renameTarget = it },
                                onDelete = { onDeletePlaylist(it.id) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreatePlaylist) {
        NameDialog(
            title = strings.newPlaylist,
            label = strings.playlistName,
            confirm = strings.create,
            cancel = strings.cancel,
            onDismiss = { showCreatePlaylist = false },
            onConfirm = { name ->
                showCreatePlaylist = false
                onCreatePlaylist(name)
            },
        )
    }
    renameTarget?.let { target ->
        NameDialog(
            title = strings.rename,
            label = strings.playlistName,
            confirm = strings.rename,
            cancel = strings.cancel,
            initial = target.name,
            onDismiss = { renameTarget = null },
            onConfirm = { name ->
                renameTarget = null
                onRenamePlaylist(target.id, name)
            },
        )
    }
}

@Composable
private fun SongList(
    songs: List<Song>,
    strings: AppStrings,
    favoriteIds: Set<Long>,
    currentSongId: Long?,
    isPlaying: Boolean,
    playlists: List<Playlist>,
    onPlaySong: (Song) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onAddToPlaylist: (Long, Long) -> Unit,
) {
    if (songs.isEmpty()) {
        EmptyState(title = strings.emptySearch)
        return
    }
    LazyColumn(contentPadding = PaddingValues(bottom = 120.dp)) {
        itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
            SongRow(
                song = song,
                strings = strings,
                isFavorite = favoriteIds.contains(song.id),
                isCurrent = song.id == currentSongId && isPlaying,
                playlists = playlists,
                onClick = { onPlaySong(song) },
                onToggleFavorite = { onToggleFavorite(song.id) },
                onAddToQueue = { onAddToQueue(song) },
                onAddToPlaylist = { playlistId -> onAddToPlaylist(playlistId, song.id) },
            )
        }
    }
}

@Composable
private fun ArtistRow(
    artist: com.glassmusic.app.model.ArtistGroup,
    strings: AppStrings,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        com.glassmusic.app.ui.theme.SongArtwork(
            song = artist.songs.firstOrNull(),
            modifier = Modifier.width(52.dp).height(52.dp),
            cornerRadius = 26.dp,
        )
        Column(Modifier.weight(1f)) {
            Text(artist.name, style = MaterialTheme.typography.titleSmall, color = GlassColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(strings.songCount(artist.songs.size), style = MaterialTheme.typography.bodySmall, color = GlassColors.TextSecondary)
        }
    }
}

@Composable
private fun PlaylistsList(
    playlists: List<Playlist>,
    strings: AppStrings,
    onCreate: () -> Unit,
    onOpen: (Playlist) -> Unit,
    onRename: (Playlist) -> Unit,
    onDelete: (Playlist) -> Unit,
) {
    Column(Modifier.padding(horizontal = 18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionTitle(strings.playlistCount(playlists.size))
            TextButton(onClick = onCreate) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text(strings.newPlaylist)
            }
        }
        if (playlists.isEmpty()) {
            EmptyState(title = strings.emptyPlaylist, hint = strings.emptySearch)
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 120.dp)) {
                items(playlists, key = { it.id }) { playlist ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clickable { onOpen(playlist) },
                        padding = 12.dp,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(playlist.name, style = MaterialTheme.typography.titleSmall, color = GlassColors.TextPrimary)
                                Text(strings.songCount(playlist.songIds.size), style = MaterialTheme.typography.bodySmall, color = GlassColors.TextSecondary)
                            }
                            IconButton(onClick = { onRename(playlist) }) {
                                Icon(Icons.Filled.Edit, contentDescription = strings.rename, tint = GlassColors.TextSecondary)
                            }
                            IconButton(onClick = { onDelete(playlist) }) {
                                Icon(Icons.Filled.Delete, contentDescription = strings.delete, tint = GlassColors.Danger)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistDetail(
    playlist: Playlist,
    strings: AppStrings,
    favoriteIds: Set<Long>,
    currentSongId: Long?,
    isPlaying: Boolean,
    playlists: List<Playlist>,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onPlaySong: (Song) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onAddToPlaylist: (Long, Long) -> Unit,
    onRemoveFromPlaylist: (Long) -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    val songs = playlist.songIds.mapNotNull { com.glassmusic.app.playback.SongStore.get(it) }
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(strings.back, color = GlassColors.TextSecondary, modifier = Modifier.clickable(onClick = onBack).padding(6.dp))
            Row {
                IconButton(onClick = onRename) { Icon(Icons.Filled.Edit, contentDescription = strings.rename, tint = GlassColors.TextSecondary) }
                IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = strings.delete, tint = GlassColors.Danger) }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text(playlist.name, style = MaterialTheme.typography.titleLarge, color = GlassColors.TextPrimary)
                Text(strings.songCount(songs.size), style = MaterialTheme.typography.bodySmall, color = GlassColors.TextSecondary)
            }
            GlassPill(text = strings.play, selected = true, onClick = onPlay)
        }
        Spacer(Modifier.height(8.dp))
        if (songs.isEmpty()) {
            EmptyState(title = strings.emptyPlaylist)
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 120.dp)) {
                itemsIndexed(songs, key = { _, song -> song.id }) { _, song ->
                    SongRow(
                        song = song,
                        strings = strings,
                        isFavorite = favoriteIds.contains(song.id),
                        isCurrent = song.id == currentSongId && isPlaying,
                        playlists = playlists,
                        onClick = { onPlaySong(song) },
                        onToggleFavorite = { onToggleFavorite(song.id) },
                        onAddToQueue = { onAddToQueue(song) },
                        onAddToPlaylist = { playlistId -> onAddToPlaylist(playlistId, song.id) },
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Text(
                            text = strings.delete,
                            color = GlassColors.Danger,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier
                                .clickable { onRemoveFromPlaylist(song.id) }
                                .padding(6.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NameDialog(
    title: String,
    label: String,
    confirm: String,
    cancel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    initial: String = "",
) {
    var value by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text(label) },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (value.isNotBlank()) onConfirm(value.trim()) },
                enabled = value.isNotBlank(),
            ) { Text(confirm) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(cancel) }
        },
    )
}
