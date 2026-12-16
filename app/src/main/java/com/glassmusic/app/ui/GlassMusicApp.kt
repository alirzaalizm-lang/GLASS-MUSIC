package com.glassmusic.app.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.glassmusic.app.GlassMusicApplication
import com.glassmusic.app.MainActivity
import com.glassmusic.app.data.media.LibraryLoadState
import com.glassmusic.app.model.LibraryTab
import com.glassmusic.app.ui.components.LandscapeNowPlaying
import com.glassmusic.app.ui.localization.AppStrings
import com.glassmusic.app.ui.screens.CustomHomeScreen
import com.glassmusic.app.ui.screens.DashboardScreen
import com.glassmusic.app.ui.screens.EqualizerScreen
import com.glassmusic.app.ui.screens.LibraryScreen
import com.glassmusic.app.ui.screens.NowPlayingScreen
import com.glassmusic.app.ui.screens.QueueSheet
import com.glassmusic.app.ui.screens.SettingsScreen
import com.glassmusic.app.ui.screens.ThemeStudioScreen
import com.glassmusic.app.ui.theme.GlassBackground
import com.glassmusic.app.ui.theme.GlassCard
import com.glassmusic.app.ui.theme.GlassColors
import com.glassmusic.app.ui.theme.GlassMusicTheme
import com.glassmusic.app.ui.theme.loadArtworkBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class AppScreen { NOW_PLAYING, LIBRARY, THEME_STUDIO, EQUALIZER, SETTINGS, DASHBOARD, CUSTOM_HOME }

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun GlassMusicApp(
    activity: MainActivity,
    hasAudioPermission: Boolean,
    libraryState: LibraryLoadState,
    onRequestPermission: () -> Unit,
    onRefreshLibrary: () -> Unit,
) {
    val vm: AppViewModel = viewModel()
    val app = LocalContext.current.applicationContext as GlassMusicApplication
    val settings by vm.settings.collectAsState()
    val savedThemes by vm.savedThemes.collectAsState()
    val settingsLoaded by vm.settingsLoaded.collectAsState()
    val library by vm.libraryState.collectAsState()
    val playback by vm.playback.collectAsState()
    val equalizer by vm.equalizerState.collectAsState()
    val favoriteIds by app.userLibraryRepository.favoriteIds.collectAsState(initial = emptySet())
    val strings = remember(settings.language) { AppStrings(settings.language) }

    LaunchedEffect(libraryState) {
        vm.setLibraryLoadState(libraryState)
    }

    var lastAppliedLanguage by remember { mutableStateOf(settings.language) }
    LaunchedEffect(settings.language) {
        if (settings.language != lastAppliedLanguage) {
            lastAppliedLanguage = settings.language
            activity.applyLanguage(settings.language)
        }
    }

    // Home-screen preference is applied once settings have loaded and the user has not yet
    // navigated within this activity instance.
    var screen by rememberSaveable { mutableStateOf<AppScreen?>(null) }
    var userNavigated by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(settingsLoaded, settings.home.startScreen) {
        if (settingsLoaded && !userNavigated && screen == null) {
            screen = when (settings.home.startScreen) {
                com.glassmusic.app.model.HomeScreen.LIBRARY -> AppScreen.LIBRARY
                com.glassmusic.app.model.HomeScreen.DASHBOARD -> AppScreen.DASHBOARD
                com.glassmusic.app.model.HomeScreen.CUSTOM -> AppScreen.CUSTOM_HOME
                com.glassmusic.app.model.HomeScreen.NOW_PLAYING -> AppScreen.NOW_PLAYING
            }
        }
    }
    val activeScreen = screen ?: AppScreen.NOW_PLAYING
    var showQueue by remember { mutableStateOf(false) }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val currentSong = playback.currentSong
    val isFavorite = currentSong?.let { favoriteIds.contains(it.id) } ?: false

    LaunchedEffect(currentSong?.id) {
        val song = currentSong
        if (song == null) {
            vm.updateArtworkColors(null)
        } else {
            val uri = song.artworkUri?.let { android.net.Uri.parse(it) } ?: song.uri
            val bitmap = withContext(Dispatchers.IO) { loadArtworkBitmap(app, uri) }
            vm.updateArtworkColors(bitmap)
        }
    }

    val layoutDirection = if (strings.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        GlassMusicTheme(visual = settings.visual, lighting = settings.lighting, playback = playback) {
            GlassBackground {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.Transparent) {
                    Box(Modifier.fillMaxSize().statusBarsPadding()) {
                        val showLandscape = (isLandscape && settings.display.autoRotate) || settings.display.landscapeAlwaysOn
                        if (showLandscape) {
                            LandscapeNowPlaying(
                                playback = playback,
                                strings = strings,
                                visual = settings.visual,
                                clock24Hour = settings.display.clock24Hour,
                                showVisualizer = settings.display.showVisualizer,
                                isFavorite = isFavorite,
                                onPlayPause = vm::togglePlayPause,
                                onNext = vm::next,
                                onPrevious = vm::previous,
                                onShuffle = vm::toggleShuffle,
                                onRepeat = vm::cycleRepeat,
                                onToggleFavorite = { currentSong?.let { vm.toggleFavorite(it.id) } },
                                onSeek = vm::seekTo,
                                onOpenQueue = { showQueue = true },
                            )
                        } else {
                            Box(Modifier.fillMaxSize()) {
                                when (activeScreen) {
                                    AppScreen.NOW_PLAYING -> NowPlayingScreen(
                                        playback = playback,
                                        strings = strings,
                                        visual = settings.visual,
                                        isFavorite = isFavorite,
                                        onPlayPause = vm::togglePlayPause,
                                        onNext = vm::next,
                                        onPrevious = vm::previous,
                                        onShuffle = vm::toggleShuffle,
                                        onRepeat = vm::cycleRepeat,
                                        onToggleFavorite = { currentSong?.let { vm.toggleFavorite(it.id) } },
                                        onSeek = vm::seekTo,
                                        onSelectQueueIndex = vm::seekToIndex,
                                        onRemoveQueueIndex = vm::removeFromQueue,
                                        onOpenLibrary = { screen = AppScreen.LIBRARY; userNavigated = true },
                                        modifier = Modifier.padding(bottom = 86.dp),
                                    )

                                    AppScreen.LIBRARY -> LibraryScreen(
                                        state = library,
                                        strings = strings,
                                        favoriteIds = favoriteIds,
                                        currentSongId = currentSong?.id,
                                        isPlaying = playback.isPlaying,
                                        hasPermission = hasAudioPermission,
                                        onRequestPermission = onRequestPermission,
                                        onRefresh = onRefreshLibrary,
                                        onSelectTab = vm::selectTab,
                                        onQueryChange = vm::setQuery,
                                        onSetSort = vm::setSort,
                                        onPlaySong = vm::playSong,
                                        onPlayAlbum = vm::playAlbum,
                                        onPlayArtist = vm::playArtist,
                                        onPlayPlaylist = vm::playPlaylist,
                                        onToggleFavorite = vm::toggleFavorite,
                                        onAddToQueue = vm::addToQueue,
                                        onAddToPlaylist = { playlistId, songId -> vm.addToPlaylist(playlistId, listOf(songId)) },
                                        onCreatePlaylist = vm::createPlaylist,
                                        onRenamePlaylist = vm::renamePlaylist,
                                        onDeletePlaylist = vm::deletePlaylist,
                                        onOpenPlaylist = vm::openPlaylist,
                                        onRemoveFromPlaylist = vm::removeFromPlaylist,
                                        modifier = Modifier.padding(bottom = 86.dp),
                                    )

                                    AppScreen.THEME_STUDIO -> ThemeStudioScreen(
                                        visual = settings.visual,
                                        lighting = settings.lighting,
                                        strings = strings,
                                        savedThemes = savedThemes,
                                        onUpdateVisual = vm::setVisual,
                                        onUpdateLighting = vm::updateLighting,
                                        onApplyQuickTheme = { theme ->
                                            vm.applyQuickTheme(theme.id, theme.name, theme.visual)
                                        },
                                        onSaveTheme = vm::saveTheme,
                                        onApplySavedTheme = vm::applySavedTheme,
                                        onDeleteSavedTheme = vm::deleteSavedTheme,
                                        modifier = Modifier.padding(bottom = 86.dp),
                                    )

                                    AppScreen.EQUALIZER -> EqualizerScreen(
                                        state = equalizer,
                                        strings = strings,
                                        onToggleEnabled = vm::setEqualizerEnabled,
                                        onBandChange = vm::setBand,
                                        onPreset = vm::applyEqualizerPreset,
                                        onBassChange = vm::setBass,
                                        onVirtualizerChange = vm::setVirtualizer,
                                        onReset = vm::resetEqualizer,
                                        onSaveProfile = vm::saveEqualizerProfile,
                                        onApplyProfile = vm::applyEqualizerProfile,
                                        onDeleteProfile = vm::deleteEqualizerProfile,
                                        modifier = Modifier.padding(bottom = 86.dp),
                                    )

                                    AppScreen.SETTINGS -> SettingsScreen(
                                        settings = settings,
                                        strings = strings,
                                        onLanguage = { language -> vm.setLanguage(language) },
                                        onVisual = vm::setVisual,
                                        onLighting = vm::updateLighting,
                                        onDisplay = vm::updateDisplay,
                                        onPlayback = vm::updatePlayback,
                                        onHome = vm::updateHome,
                                        onOpenThemeStudio = { screen = AppScreen.THEME_STUDIO; userNavigated = true },
                                        onOpenEqualizer = { screen = AppScreen.EQUALIZER; userNavigated = true },
                                        modifier = Modifier.padding(bottom = 86.dp),
                                    )

                                    AppScreen.DASHBOARD -> DashboardScreen(
                                        playback = playback,
                                        strings = strings,
                                        recentlyPlayed = library.recentSongs,
                                        favorites = library.favoriteSongs,
                                        albums = library.albumGroups,
                                        playlists = library.playlists,
                                        favoriteIds = favoriteIds,
                                        showVisualizer = settings.display.showVisualizer,
                                        onPlayPlaylist = vm::playPlaylist,
                                        onPlayAlbum = vm::playAlbum,
                                        onPlaySong = vm::playSong,
                                        onToggleFavorite = vm::toggleFavorite,
                                        onAddToQueue = vm::addToQueue,
                                        onAddToPlaylist = { playlistId, songId -> vm.addToPlaylist(playlistId, listOf(songId)) },
                                        onPlayPause = vm::togglePlayPause,
                                        onNext = vm::next,
                                        onOpenPlayer = { screen = AppScreen.NOW_PLAYING; userNavigated = true },
                                        onOpenLibrary = { screen = AppScreen.LIBRARY; userNavigated = true },
                                        modifier = Modifier.padding(bottom = 86.dp),
                                    )

                                    AppScreen.CUSTOM_HOME -> CustomHomeScreen(
                                        homePrefs = settings.home,
                                        playback = playback,
                                        strings = strings,
                                        recentlyPlayed = library.recentSongs,
                                        favorites = library.favoriteSongs,
                                        playlists = library.playlists,
                                        favoriteIds = favoriteIds,
                                        onPlaySong = vm::playSong,
                                        onPlayPlaylist = vm::playPlaylist,
                                        onToggleFavorite = vm::toggleFavorite,
                                        onAddToQueue = vm::addToQueue,
                                        onAddToPlaylist = { playlistId, songId -> vm.addToPlaylist(playlistId, listOf(songId)) },
                                        onPlayPause = vm::togglePlayPause,
                                        onNext = vm::next,
                                        onOpenPlayer = { screen = AppScreen.NOW_PLAYING; userNavigated = true },
                                        modifier = Modifier.padding(bottom = 86.dp),
                                    )
                                }
                                BottomGlassNav(
                                    current = activeScreen,
                                    strings = strings,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .navigationBarsPadding()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    onSelect = { selected ->
                                        if (selected == AppScreen.LIBRARY && screen == AppScreen.LIBRARY && library.selectedTab == LibraryTab.PLAYLISTS) {
                                            vm.openPlaylist(null)
                                        }
                                        screen = selected
                                        userNavigated = true
                                    },
                                )
                            }
                        }

                        if (showQueue) {
                            ModalBottomSheet(
                                onDismissRequest = { showQueue = false },
                                containerColor = Color(0xFF0E1528),
                            ) {
                                QueueSheet(
                                    playback = playback,
                                    strings = strings,
                                    onSelectIndex = { index ->
                                        showQueue = false
                                        vm.seekToIndex(index)
                                    },
                                    onRemoveIndex = vm::removeFromQueue,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomGlassNav(
    current: AppScreen,
    strings: AppStrings,
    onSelect: (AppScreen) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = listOf(
        Triple(AppScreen.NOW_PLAYING, Icons.Filled.MusicNote, strings.nowPlaying),
        Triple(AppScreen.LIBRARY, Icons.Filled.LibraryMusic, strings.library),
        Triple(AppScreen.THEME_STUDIO, Icons.Filled.AutoAwesome, strings.themeStudio),
        Triple(AppScreen.EQUALIZER, Icons.Filled.Equalizer, strings.equalizer),
        Triple(AppScreen.SETTINGS, Icons.Filled.Settings, strings.settings),
    )
    GlassCard(modifier = modifier, padding = 8.dp, cornerRadius = 26.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { (screen, icon, label) ->
                NavItem(
                    icon = icon,
                    label = label,
                    selected = current == screen,
                    onClick = { onSelect(screen) },
                )
            }
        }
    }
}

@Composable
private fun NavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val accent = Color(com.glassmusic.app.ui.theme.LocalVisualPrefs.current.accentColor)
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) accent else GlassColors.TextSecondary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) accent else GlassColors.TextSecondary,
            maxLines = 1,
        )
    }
}
