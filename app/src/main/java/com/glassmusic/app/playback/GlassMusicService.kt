package com.glassmusic.app.playback

import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.glassmusic.app.GlassMusicApplication
import com.glassmusic.app.MainActivity
import com.glassmusic.app.R
import com.glassmusic.app.audio.EqualizerManager
import com.glassmusic.app.model.Song
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
class GlassMusicService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private lateinit var equalizerManager: EqualizerManager
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var sessionAttached = false

    override fun onCreate() {
        super.onCreate()
        equalizerManager = (application as GlassMusicApplication).equalizerManager

        val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
            .setChannelName(R.string.app_name)
            .build()
        notificationProvider.setSmallIcon(R.drawable.ic_notification)
        setMediaNotificationProvider(notificationProvider)

        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true,
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()

        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                PlaybackStateHolder.update { it.copy(isPlaying = isPlaying) }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                PlaybackStateHolder.update {
                    it.copy(isBuffering = playbackState == Player.STATE_BUFFERING)
                }
                if (playbackState == Player.STATE_READY || playbackState == Player.STATE_ENDED) {
                    syncSnapshotFromPlayer(player, player.audioSessionId)
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                syncSnapshotFromPlayer(player, player.audioSessionId)
                mediaItem?.mediaId?.toLongOrNull()?.let { id ->
                    SongStore.get(id)?.let { song ->
                        val repo = (application as GlassMusicApplication).userLibraryRepository
                        serviceScope.launch { repo.recordPlayed(song.id) }
                    }
                }
            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                PlaybackStateHolder.update { it.copy(shuffle = shuffleModeEnabled) }
            }

            override fun onRepeatModeChanged(repeatMode: Int) {
                PlaybackStateHolder.update { it.copy(repeatMode = repeatMode) }
            }

            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                if (audioSessionId != C.AUDIO_SESSION_ID_UNSET && audioSessionId > 0) {
                    equalizerManager.attachAudioSession(audioSessionId)
                    PlaybackStateHolder.update { it.copy(audioSessionId = audioSessionId) }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                val message = when {
                    error.errorCode == PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND -> getString(R.string.error_missing_files)
                    error.errorCode == PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED -> getString(R.string.error_unsupported_format)
                    error.errorCode == PlaybackException.ERROR_CODE_IO_UNSPECIFIED -> getString(R.string.error_missing_files)
                    else -> getString(R.string.error_playback)
                }
                PlaybackStateHolder.setError(message)
            }
        })

        val sessionActivity = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        mediaSession = MediaSession.Builder(this, player)
            .setId("glass_music_session")
            .setSessionActivity(sessionActivity)
            .setCallback(object : MediaSession.Callback {
                override fun onAddMediaItems(
                    mediaSession: MediaSession,
                    controller: MediaSession.ControllerInfo,
                    mediaItems: List<MediaItem>,
                ): ListenableFuture<List<MediaItem>> {
                    val resolved = mediaItems.map { item -> resolveMediaItem(item) }
                    return Futures.immediateFuture(resolved)
                }

                override fun onPostConnect(session: MediaSession, controller: MediaSession.ControllerInfo) {
                    syncSnapshotFromPlayer(session.player)
                }

                override fun onPlaybackResumption(
                    mediaSession: MediaSession,
                    controller: MediaSession.ControllerInfo,
                ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> {
                    val snapshot = PlaybackStateHolder.snapshot()
                    val queue = snapshot.currentQueue.ifEmpty {
                        listOfNotNull(snapshot.currentSong)
                    }
                    if (queue.isEmpty()) {
                        return Futures.immediateFuture(
                            MediaSession.MediaItemsWithStartPosition(emptyList(), 0, 0L),
                        )
                    }
                    val items = queue.map { it.toMediaItem() }
                    val startIndex = if (snapshot.currentQueue.isEmpty()) 0
                    else snapshot.currentIndex.coerceIn(0, snapshot.currentQueue.lastIndex)
                    val position = snapshot.positionMs.coerceAtLeast(0L)
                    return Futures.immediateFuture(
                        MediaSession.MediaItemsWithStartPosition(items, startIndex, position),
                    )
                }
            })
            .build()

        attachSessionOnce()
        startProgressPersistence(player)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player != null && !player.playWhenReady) {
            stopSelf()
        } else if (player == null) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        equalizerManager.releaseEffects()
        mediaSession?.release()
        mediaSession = null
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startProgressPersistence(player: Player) {
        serviceScope.launch {
            while (true) {
                kotlinx.coroutines.delay(15_000L)
                val id = player.currentMediaItem?.mediaId?.toLongOrNull() ?: continue
                val pos = player.currentPosition.coerceAtLeast(0)
                val app = application as GlassMusicApplication
                app.settingsRepository.saveLastPlayed(id, pos)
            }
        }
    }

    private fun attachSessionOnce() {
        if (sessionAttached) return
        sessionAttached = true
        val session = mediaSession ?: return
        val app = application as GlassMusicApplication
        serviceScope.launch {
            app.settingsRepository.settings.collect { settings ->
                val player = session.player
                runCatching {
                    if (player.shuffleModeEnabled != settings.playback.shuffle) {
                        player.shuffleModeEnabled = settings.playback.shuffle
                    }
                    if (player.repeatMode != settings.playback.repeatMode) {
                        player.repeatMode = settings.playback.repeatMode
                    }
                }
            }
        }
    }

    private fun syncSnapshotFromPlayer(
        player: Player,
        audioSessionId: Int = PlaybackStateHolder.snapshot().audioSessionId,
    ) {
        val currentItem = player.currentMediaItem
        val songId = currentItem?.mediaId?.toLongOrNull()
        val song = songId?.let { SongStore.get(it) }
        val queue = buildList {
            for (i in 0 until player.mediaItemCount) {
                val item = player.getMediaItemAt(i)
                item.mediaId.toLongOrNull()?.let { SongStore.get(it) }?.let { add(it) }
            }
        }
        val duration = if (player.duration != C.TIME_UNSET) player.duration.coerceAtLeast(0) else 0L
        PlaybackStateHolder.update {
            it.copy(
                isConnected = true,
                currentSong = song,
                currentQueue = queue,
                currentIndex = player.currentMediaItemIndex,
                positionMs = player.currentPosition.coerceAtLeast(0),
                durationMs = duration,
                shuffle = player.shuffleModeEnabled,
                repeatMode = player.repeatMode,
                audioSessionId = audioSessionId.takeIf { id -> id > 0 } ?: 0,
                isBuffering = player.playbackState == Player.STATE_BUFFERING,
                errorMessage = null,
            )
        }
        if (audioSessionId > 0) {
            equalizerManager.attachAudioSession(audioSessionId)
        }
        song?.let { current ->
            val app = application as GlassMusicApplication
            serviceScope.launch {
                app.settingsRepository.saveLastPlayed(current.id, player.currentPosition.coerceAtLeast(0))
            }
        }
    }

    private fun resolveMediaItem(item: MediaItem): MediaItem {
        val songId = item.mediaId.toLongOrNull()
        val song = songId?.let { SongStore.get(it) }
        if (song == null) {
            val uri = item.localConfiguration?.uri
            if (uri != null) {
                return item.buildUpon()
                    .setUri(uri)
                    .setMediaMetadata(buildMetadata(null, uri))
                    .build()
            }
            return item
        }
        return item.buildUpon()
            .setUri(song.uri)
            .setMediaMetadata(buildMetadata(song, song.uri))
            .build()
    }

    private fun buildMetadata(song: Song?, uri: Uri): MediaMetadata {
        val builder = MediaMetadata.Builder()
        if (song != null) {
            builder.setTitle(song.title)
            builder.setArtist(song.artist.ifEmpty { getString(R.string.unknown_artist) })
            builder.setAlbumTitle(song.album.ifEmpty { getString(R.string.unknown_album) })
            song.artworkUri?.let { builder.setArtworkUri(Uri.parse(it)) }
        } else {
            builder.setTitle(uri.lastPathSegment ?: getString(R.string.unknown_title))
        }
        return builder.build()
    }
}
