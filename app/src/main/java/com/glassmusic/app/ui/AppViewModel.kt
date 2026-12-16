package com.glassmusic.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.glassmusic.app.GlassMusicApplication
import com.glassmusic.app.audio.EqualizerProfile
import com.glassmusic.app.audio.EqualizerUiState
import com.glassmusic.app.data.media.LibraryLoadState
import com.glassmusic.app.data.settings.AppSettings
import com.glassmusic.app.data.settings.SavedTheme
import com.glassmusic.app.data.settings.VisualPrefs
import com.glassmusic.app.model.AlbumGroup
import com.glassmusic.app.model.AppLanguage
import com.glassmusic.app.model.ArtistGroup
import com.glassmusic.app.model.Playlist
import com.glassmusic.app.model.Song
import com.glassmusic.app.model.SongSort
import com.glassmusic.app.playback.PlaybackStateHolder
import com.glassmusic.app.playback.SongStore
import com.glassmusic.app.ui.artwork.AlbumPalette
import com.glassmusic.app.ui.artwork.ArtworkAnalyzer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
    val loadState: LibraryLoadState = LibraryLoadState.Loading,
    val selectedTab: com.glassmusic.app.model.LibraryTab = com.glassmusic.app.model.LibraryTab.ALL_SONGS,
    val query: String = "",
    val sort: SongSort = SongSort.TITLE,
    val ascending: Boolean = true,
    val filteredSongs: List<Song> = emptyList(),
    val artistGroups: List<ArtistGroup> = emptyList(),
    val albumGroups: List<AlbumGroup> = emptyList(),
    val recentSongs: List<Song> = emptyList(),
    val favoriteSongs: List<Song> = emptyList(),
    val recentlyAdded: List<Song> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val openPlaylistId: Long? = null,
)

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as GlassMusicApplication
    private val scanner = app.mediaStoreScanner

    val settings: StateFlow<AppSettings> = app.settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val savedThemes: StateFlow<List<SavedTheme>> = app.settingsRepository.savedThemes
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** True once the persisted settings have been read, so startup routing can use real values. */
    val settingsLoaded: StateFlow<Boolean> = app.settingsRepository.settings
        .map { true }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val libraryLoad = MutableStateFlow<LibraryLoadState>(LibraryLoadState.Loading)
    private val selectedTab = MutableStateFlow(com.glassmusic.app.model.LibraryTab.ALL_SONGS)
    private val query = MutableStateFlow("")
    private val openPlaylistId = MutableStateFlow<Long?>(null)

    private val favoriteIds: StateFlow<Set<Long>> = app.userLibraryRepository.favoriteIds
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    private val recentIds: StateFlow<List<Long>> = app.userLibraryRepository.recentlyPlayedIds
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val playlists: StateFlow<List<Playlist>> = app.userLibraryRepository.playlists
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val baseLibraryState = combine(
        libraryLoad,
        settings,
        selectedTab,
        query,
        favoriteIds,
    ) { load, sett, tab, q, favIds ->
        combineWithRecent(load, sett, tab, q, emptyList(), favIds)
    }.combine(playlists) { state, pls -> state.copy(playlists = pls) }

    val libraryState: StateFlow<LibraryUiState> = baseLibraryState
        .combine(recentIds) { state, recIds ->
            state.copy(recentSongs = recIds.mapNotNull { SongStore.get(it) })
        }
        .combine(openPlaylistId) { state, openId ->
            state.copy(openPlaylistId = openId)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, LibraryUiState())

    val savedEqualizerProfiles: StateFlow<List<EqualizerProfile>> = app.equalizerManager.savedProfiles
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val equalizerState: StateFlow<EqualizerUiState> = combine(
        app.equalizerManager.state,
        savedEqualizerProfiles,
    ) { state, profiles -> state.copy(savedProfiles = profiles) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, EqualizerUiState())

    val playback = PlaybackStateHolder.state

    fun refreshLibrary() {
        viewModelScope.launch {
            libraryLoad.value = LibraryLoadState.Loading
            val result = scanner.scan()
            // Register songs before publishing the Loaded state so the combined UI state can
            // resolve favorites/queue entries on its very first emission.
            if (result is LibraryLoadState.Loaded) {
                SongStore.sync(result.songs)
            }
            libraryLoad.value = result
        }
    }

    fun setLibraryLoadState(state: LibraryLoadState) {
        if (state is LibraryLoadState.Loaded) {
            SongStore.sync(state.songs)
        }
        libraryLoad.value = state
    }

    fun selectTab(tab: com.glassmusic.app.model.LibraryTab) {
        selectedTab.value = tab
        openPlaylistId.value = null
    }

    fun setQuery(value: String) {
        query.value = value
    }

    fun openPlaylist(id: Long?) {
        openPlaylistId.value = id
    }

    fun setSort(sort: SongSort) {
        viewModelScope.launch {
            app.settingsRepository.updateLibrary { current ->
                if (current.sort == sort) current.copy(ascending = !current.ascending) else current.copy(sort = sort, ascending = true)
            }
        }
    }

    fun playSongs(songs: List<Song>, startIndex: Int = 0) {
        if (songs.isEmpty()) return
        app.playerController.connect()
        app.playerController.playSongs(songs, startIndex)
    }

    fun playSong(song: Song) {
        val library = (libraryLoad.value as? LibraryLoadState.Loaded)?.songs.orEmpty()
        val list = if (library.any { it.id == song.id }) library else listOf(song)
        val index = list.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        playSongs(list, index)
    }

    fun playAlbum(album: AlbumGroup) = playSongs(album.songs, 0)

    fun playArtist(artist: ArtistGroup) = playSongs(artist.songs, 0)

    fun playPlaylist(playlist: Playlist) {
        val songs = playlist.songIds.mapNotNull { SongStore.get(it) }
        playSongs(songs, 0)
    }

    fun playFavorites() {
        val songs = favoriteIds.value.mapNotNull { SongStore.get(it) }
        playSongs(songs, 0)
    }

    fun togglePlayPause() = app.playerController.togglePlayPause()
    fun next() = app.playerController.next()
    fun previous() = app.playerController.previous()
    fun seekTo(ms: Long) = app.playerController.seekTo(ms)
    fun toggleShuffle() {
        val next = !playback.value.shuffle
        app.playerController.toggleShuffle()
        viewModelScope.launch { app.settingsRepository.updatePlayback { it.copy(shuffle = next) } }
    }

    fun cycleRepeat() {
        val next = when (playback.value.repeatMode) {
            0 -> 1
            1 -> 2
            else -> 0
        }
        app.playerController.cycleRepeat()
        viewModelScope.launch { app.settingsRepository.updatePlayback { it.copy(repeatMode = next) } }
    }
    fun addToQueue(song: Song) = app.playerController.addToQueue(song)
    fun removeFromQueue(index: Int) = app.playerController.removeFromQueue(index)
    fun clearQueue() = app.playerController.clearQueue()
    fun moveQueueItem(from: Int, to: Int) = app.playerController.moveQueueItem(from, to)
    fun seekToIndex(index: Int) = app.playerController.seekToIndex(index)
    fun togglePlayPauseAtIndex(index: Int) = app.playerController.togglePlayPauseAtIndex(index)

    fun toggleFavorite(songId: Long) {
        viewModelScope.launch { app.userLibraryRepository.toggleFavorite(songId) }
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch { app.userLibraryRepository.createPlaylist(name) }
    }

    fun renamePlaylist(id: Long, name: String) {
        viewModelScope.launch { app.userLibraryRepository.renamePlaylist(id, name) }
    }

    fun deletePlaylist(id: Long) {
        viewModelScope.launch {
            app.userLibraryRepository.deletePlaylist(id)
            if (openPlaylistId.value == id) openPlaylistId.value = null
        }
    }

    fun addToPlaylist(playlistId: Long, songIds: Collection<Long>) {
        viewModelScope.launch { app.userLibraryRepository.addSongsToPlaylist(playlistId, songIds) }
    }

    fun removeFromPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch { app.userLibraryRepository.removeSongFromPlaylist(playlistId, songId) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { app.settingsRepository.updateLanguage(language) }
    }

    fun setVisual(transform: (VisualPrefs) -> VisualPrefs) {
        viewModelScope.launch { app.settingsRepository.updateVisual(transform) }
    }

    fun applyQuickTheme(themeId: String, themeName: String, visual: VisualPrefs) {
        viewModelScope.launch {
            app.settingsRepository.updateVisual { current ->
                visual.copy(themeId = themeId, themeName = themeName, controlStyle = current.controlStyle)
            }
        }
    }

    fun saveTheme(name: String) {
        val clean = name.trim().take(60).ifEmpty { settings.value.visual.themeName }
        val theme = SavedTheme(
            id = "theme_${System.currentTimeMillis()}",
            name = clean,
            visual = settings.value.visual.copy(themeId = "saved_${System.currentTimeMillis()}", themeName = clean),
            lighting = settings.value.lighting,
        )
        viewModelScope.launch { app.settingsRepository.saveTheme(theme) }
    }

    fun applySavedTheme(theme: SavedTheme) {
        viewModelScope.launch {
            app.settingsRepository.updateVisual { theme.visual }
            app.settingsRepository.updateLighting { theme.lighting }
        }
    }

    fun deleteSavedTheme(themeId: String) {
        viewModelScope.launch { app.settingsRepository.deleteTheme(themeId) }
    }

    fun setEqualizerEnabled(enabled: Boolean) = app.equalizerManager.setEnabled(enabled)
    fun setBand(index: Int, value: Int) = app.equalizerManager.setBandLevel(index, value)
    fun applyEqualizerPreset(name: String) = app.equalizerManager.applyPreset(name)
    fun setBass(strength: Int) = app.equalizerManager.setBassBoost(strength)
    fun setVirtualizer(strength: Int) = app.equalizerManager.setVirtualizerStrength(strength)
    fun resetEqualizer() = app.equalizerManager.resetDefaults()
    fun saveEqualizerProfile(name: String) {
        viewModelScope.launch { app.equalizerManager.saveProfile(name) }
    }
    fun applyEqualizerProfile(profile: EqualizerProfile) = app.equalizerManager.applyProfile(profile)
    fun deleteEqualizerProfile(profileId: String) {
        viewModelScope.launch { app.equalizerManager.deleteProfile(profileId) }
    }

    fun updateLighting(transform: (com.glassmusic.app.data.settings.LightingPrefs) -> com.glassmusic.app.data.settings.LightingPrefs) {
        viewModelScope.launch { app.settingsRepository.updateLighting(transform) }
    }

    fun updateDisplay(transform: (com.glassmusic.app.data.settings.DisplayPrefs) -> com.glassmusic.app.data.settings.DisplayPrefs) {
        viewModelScope.launch { app.settingsRepository.updateDisplay(transform) }
    }

    fun updatePlayback(transform: (com.glassmusic.app.data.settings.PlaybackPrefs) -> com.glassmusic.app.data.settings.PlaybackPrefs) {
        viewModelScope.launch { app.settingsRepository.updatePlayback(transform) }
    }

    fun updateHome(transform: (com.glassmusic.app.data.settings.HomePrefs) -> com.glassmusic.app.data.settings.HomePrefs) {
        viewModelScope.launch { app.settingsRepository.updateHome(transform) }
    }

    fun updateArtworkColors(bitmap: android.graphics.Bitmap?) {
        if (bitmap == null) {
            PlaybackStateHolder.update { it.copy(artworkBitmap = null, dominantColor = null, secondaryColor = null) }
            return
        }
        viewModelScope.launch(Dispatchers.Default) {
            val palette = ArtworkAnalyzer.extractPalette(bitmap)
            PlaybackStateHolder.update {
                it.copy(
                    artworkBitmap = bitmap,
                    dominantColor = palette.primary,
                    secondaryColor = palette.secondary,
                )
            }
        }
    }

    private fun combineWithRecent(
        load: LibraryLoadState,
        sett: AppSettings,
        tab: com.glassmusic.app.model.LibraryTab,
        q: String,
        pls: List<Playlist>,
        favIds: Set<Long>,
    ): LibraryUiState {
        if (load !is LibraryLoadState.Loaded) {
            return LibraryUiState(
                loadState = load,
                selectedTab = tab,
                query = q,
                sort = sett.library.sort,
                ascending = sett.library.ascending,
                playlists = pls,
            )
        }
        val normalizedQuery = q.trim().lowercase()
        fun Song.matches(): Boolean =
            normalizedQuery.isEmpty() ||
                title.lowercase().contains(normalizedQuery) ||
                artist.lowercase().contains(normalizedQuery) ||
                album.lowercase().contains(normalizedQuery)

        val comparator: Comparator<Song> = when (sett.library.sort) {
            SongSort.TITLE -> compareBy { it.title.lowercase() }
            SongSort.ARTIST -> compareBy<Song> { it.artist.lowercase() }.thenBy { it.album.lowercase() }.thenBy { it.trackNumber }
            SongSort.ALBUM -> compareBy<Song> { it.album.lowercase() }.thenBy { it.trackNumber }
            SongSort.DURATION -> compareBy { it.durationMs }
            SongSort.RECENTLY_ADDED -> compareBy { it.dateAddedSec }
        }
        val songs = load.songs.filter { it.matches() }
        val sortedSongs = if (sett.library.ascending) songs.sortedWith(comparator) else songs.sortedWith(comparator.reversed())
        val artistGroups = songs.groupBy { it.artist.ifEmpty { "Unknown artist" } }
            .map { (name, list) -> ArtistGroup(name, list.sortedBy { it.title.lowercase() }) }
            .sortedBy { it.name.lowercase() }
        val albumGroups = songs.groupBy { it.albumId to it.album }.map { (key, list) ->
            AlbumGroup(key.first, key.second.ifEmpty { "Unknown album" }, list.firstOrNull()?.artist.orEmpty(), list.sortedBy { it.trackNumber })
        }.sortedBy { it.name.lowercase() }
        val favoriteSongs = favIds.mapNotNull { SongStore.get(it) }.filter { it.matches() }
        val recentlyAdded = load.songs.sortedByDescending { it.dateAddedSec }.take(50)
        return LibraryUiState(
            loadState = load,
            selectedTab = tab,
            query = q,
            sort = sett.library.sort,
            ascending = sett.library.ascending,
            filteredSongs = sortedSongs,
            artistGroups = artistGroups,
            albumGroups = albumGroups,
            favoriteSongs = favoriteSongs,
            recentlyAdded = recentlyAdded,
            playlists = pls,
            openPlaylistId = openPlaylistId.value,
        )
    }
}
