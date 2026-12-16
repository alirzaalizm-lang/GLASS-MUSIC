package com.glassmusic.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.glassmusic.app.data.media.LibraryLoadState
import com.glassmusic.app.model.AppLanguage
import com.glassmusic.app.playback.SongStore
import com.glassmusic.app.ui.GlassMusicApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var hasAudioPermission by mutableStateOf(false)
    private var libraryState by mutableStateOf<LibraryLoadState>(LibraryLoadState.Loading)
    private var playbackRestored = false

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
        val granted = results[requiredAudioPermission()] ?: hasAudioPermission()
        hasAudioPermission = granted
        if (granted) refreshLibrary() else libraryState = LibraryLoadState.PermissionRequired
    }

    override fun attachBaseContext(newBase: Context) {
        val language = readSavedLanguage(newBase)
        val config = android.content.res.Configuration(newBase.resources.configuration)
        val locale = java.util.Locale.forLanguageTag(language.tag)
        java.util.Locale.setDefault(locale)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hasAudioPermission = hasAudioPermission()
        if (hasAudioPermission) {
            refreshLibrary()
        } else {
            libraryState = LibraryLoadState.PermissionRequired
            requestPermissions()
        }
        setContent {
            GlassMusicApp(
                activity = this,
                hasAudioPermission = hasAudioPermission,
                libraryState = libraryState,
                onRequestPermission = { requestPermissions() },
                onRefreshLibrary = { refreshLibrary() },
            )
        }
    }

    override fun onStart() {
        super.onStart()
        (application as GlassMusicApplication).playerController.connect()
    }

    fun applyLanguage(language: AppLanguage) {
        val prefs = getSharedPreferences("glass_music_app", MODE_PRIVATE)
        // Base context is already configured from these prefs in attachBaseContext; skipping
        // when the value matches prevents an endless recreate loop after the first switch.
        if (prefs.getString("language", null) == language.tag) return
        prefs.edit()
            .putString("language", language.tag)
            .apply()
        val locale = java.util.Locale.forLanguageTag(language.tag)
        java.util.Locale.setDefault(locale)
        val config = android.content.res.Configuration(resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
        // Recreate so notification channel names, framework strings and Configuration match.
        recreate()
    }

    private fun requestPermissions() {
        val permissions = buildList {
            add(requiredAudioPermission())
            if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }

    private fun readSavedLanguage(context: Context): AppLanguage {
        val tag = context.getSharedPreferences("glass_music_app", MODE_PRIVATE)
            .getString("language", AppLanguage.ENGLISH.tag)
        return AppLanguage.entries.firstOrNull { it.tag == tag } ?: AppLanguage.ENGLISH
    }

    private fun requiredAudioPermission(): String =
        if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE

    private fun hasAudioPermission(): Boolean = ContextCompat.checkSelfPermission(
        this,
        requiredAudioPermission(),
    ) == PackageManager.PERMISSION_GRANTED

    private fun refreshLibrary() {
        val app = application as GlassMusicApplication
        libraryState = LibraryLoadState.Loading
        lifecycleScope.launch {
            val result = app.mediaStoreScanner.scan()
            libraryState = result
            if (result is LibraryLoadState.Loaded) {
                SongStore.sync(result.songs)
                restorePlaybackIfNeeded()
            }
        }
    }

    private fun restorePlaybackIfNeeded() {
        if (playbackRestored) return
        val app = application as GlassMusicApplication
        lifecycleScope.launch {
            val settings = app.settingsRepository.settings.first()
            if (!settings.playback.restoreOnLaunch || settings.lastSongId <= 0) return@launch
            val song = SongStore.get(settings.lastSongId) ?: return@launch
            playbackRestored = true
            app.playerController.connect()
            app.playerController.restorePlayback(song, settings.lastPositionMs)
        }
    }
}
