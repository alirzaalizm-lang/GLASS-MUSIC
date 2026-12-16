package com.glassmusic.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.LocaleList
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.glassmusic.app.data.media.LibraryLoadState
import com.glassmusic.app.model.AppLanguage
import com.glassmusic.app.model.HomeScreen
import com.glassmusic.app.playback.SongStore
import com.glassmusic.app.playback.PlayerController
import com.glassmusic.app.ui.GlassMusicApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONObject

class MainActivity : ComponentActivity() {

    private var hasAudioPermission by mutableStateOf(false)
    private var libraryState by mutableStateOf<LibraryLoadState>(LibraryLoadState.Loading)

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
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
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hasAudioPermission = hasAudioPermission()
        if (hasAudioPermission) {
            refreshLibrary()
        } else {
            libraryState = LibraryLoadState.PermissionRequired
            permissionLauncher.launch(requiredAudioPermission())
        }
        setContent {
            GlassMusicApp(
                activity = this,
                hasAudioPermission = hasAudioPermission,
                libraryState = libraryState,
                onRequestPermission = { permissionLauncher.launch(requiredAudioPermission()) },
                onRefreshLibrary = { refreshLibrary() },
            )
        }
    }

    override fun onStart() {
        super.onStart()
        (application as GlassMusicApplication).playerController.connect()
    }

    fun applyLanguage(language: AppLanguage) {
        getSharedPreferences("glass_music_app", MODE_PRIVATE)
            .edit()
            .putString("language", language.tag)
            .apply()
        val locale = java.util.Locale.forLanguageTag(language.tag)
        java.util.Locale.setDefault(locale)
        val config = android.content.res.Configuration(resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
        // Runtime Compose strings update immediately; activity configuration follows.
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
            }
        }
    }
}
