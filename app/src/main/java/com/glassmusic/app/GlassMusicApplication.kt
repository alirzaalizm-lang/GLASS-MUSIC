package com.glassmusic.app

import android.app.Application
import com.glassmusic.app.audio.EqualizerManager
import com.glassmusic.app.data.media.MediaStoreScanner
import com.glassmusic.app.data.media.UserLibraryRepository
import com.glassmusic.app.data.settings.SettingsRepository
import com.glassmusic.app.playback.PlayerController

class GlassMusicApplication : Application() {

    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
    val userLibraryRepository: UserLibraryRepository by lazy { UserLibraryRepository(this) }
    val equalizerManager: EqualizerManager by lazy { EqualizerManager(this) }
    val mediaStoreScanner: MediaStoreScanner by lazy { MediaStoreScanner(this) }
    val playerController: PlayerController by lazy { PlayerController(this) }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: GlassMusicApplication
            private set
    }
}
