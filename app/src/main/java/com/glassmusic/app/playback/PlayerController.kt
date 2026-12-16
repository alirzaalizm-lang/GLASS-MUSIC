package com.glassmusic.app.playback

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.glassmusic.app.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class PlayerController(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var controller: MediaController? = null
    private var connecting = false
    private var pendingPlay: PendingPlay? = null
    private var progressJob: kotlinx.coroutines.Job? = null

    private data class PendingPlay(
        val songs: List<Song>,
        val startIndex: Int,
        val startPositionMs: Long,
        val autoPlay: Boolean = true,
    )

    val snapshot: kotlinx.coroutines.flow.StateFlow<PlaybackSnapshot> get() = PlaybackStateHolder.state

    fun connect() {
        if (controller != null || connecting) return
        connecting = true
        val token = SessionToken(context, ComponentName(context, GlassMusicService::class.java))
        val future = MediaController.Builder(context, token)
            .setListener(object : MediaController.Listener {
                override fun onDisconnected(controller: MediaController) {
                    this@PlayerController.controller = null
                    PlaybackStateHolder.update { it.copy(isConnected = false) }
                }
            })
            .buildAsync()
        scope.launch {
            try {
                val c = suspendCancellableCoroutine<MediaController> { continuation ->
                    future.addListener(
                        {
                            runCatching { future.get() }
                                .onSuccess { if (continuation.isActive) continuation.resume(it) }
                                .onFailure { if (continuation.isActive) continuation.resumeWithException(it) }
                        },
                        { runnable -> runnable.run() },
                    )
                }
                controller = c
                attachController(c)
                PlaybackStateHolder.update { it.copy(isConnected = true) }
                pendingPlay?.let { pending ->
                    pendingPlay = null
                    if (pending.autoPlay) {
                        c.playSongs(pending.songs, pending.startIndex, pending.startPositionMs)
                    } else {
                        c.loadSongWithoutAutoPlay(pending.songs.first(), pending.startPositionMs)
                    }
                }
            } catch (_: Exception) {
                PlaybackStateHolder.update { it.copy(isConnected = false) }
            } finally {
                connecting = false
            }
        }
    }

    private fun attachController(c: MediaController) {
        c.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                PlaybackStateHolder.update { it.copy(isPlaying = isPlaying) }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                val duration = c.duration
                PlaybackStateHolder.update {
                    it.copy(
                        isBuffering = playbackState == Player.STATE_BUFFERING,
                        durationMs = if (duration != C.TIME_UNSET && duration > 0) duration else it.durationMs,
                    )
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                syncFromController(c)
            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                PlaybackStateHolder.update { it.copy(shuffle = shuffleModeEnabled) }
            }

            override fun onRepeatModeChanged(repeatMode: Int) {
                PlaybackStateHolder.update { it.copy(repeatMode = repeatMode) }
            }

            override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                syncFromController(c)
            }

            override fun onEvents(player: Player, events: Player.Events) {
                if (events.containsAny(
                        Player.EVENT_MEDIA_ITEM_TRANSITION,
                        Player.EVENT_TIMELINE_CHANGED,
                        Player.EVENT_PLAYBACK_STATE_CHANGED,
                        Player.EVENT_IS_PLAYING_CHANGED,
                    )
                ) {
                    syncFromController(c)
                }
            }

            override fun onPositionDiscontinuity(oldPosition: Player.PositionInfo, newPosition: Player.PositionInfo, reason: Int) {
                PlaybackStateHolder.update { it.copy(positionMs = newPosition.positionMs.coerceAtLeast(0)) }
            }

            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                if (audioSessionId > 0) {
                    PlaybackStateHolder.update { it.copy(audioSessionId = audioSessionId) }
                }
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                PlaybackStateHolder.setError(error.localizedMessage ?: "This track could not be played.")
            }
        })
        syncFromController(c)
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val current = controller ?: break
                val duration = current.duration
                PlaybackStateHolder.update {
                    it.copy(
                        positionMs = current.currentPosition.coerceAtLeast(0),
                        durationMs = if (duration != C.TIME_UNSET && duration > 0) duration else it.durationMs,
                    )
                }
                delay(500)
            }
        }
    }

    private fun syncFromController(c: MediaController) {
        val songId = c.currentMediaItem?.mediaId?.toLongOrNull()
        val song = songId?.let { SongStore.get(it) }
        val queue = buildList {
            for (i in 0 until c.mediaItemCount) {
                c.getMediaItemAt(i).mediaId.toLongOrNull()?.let { SongStore.get(it) }?.let { add(it) }
            }
        }
        val duration = c.duration
        PlaybackStateHolder.update {
            it.copy(
                isConnected = true,
                currentSong = song,
                currentQueue = queue,
                currentIndex = c.currentMediaItemIndex,
                positionMs = c.currentPosition.coerceAtLeast(0),
                durationMs = if (duration != C.TIME_UNSET && duration > 0) duration else (song?.durationMs ?: 0L),
                shuffle = c.shuffleModeEnabled,
                repeatMode = c.repeatMode,
                isPlaying = c.isPlaying,
                audioSessionId = c.audioSessionId.takeIf { id -> id > 0 } ?: it.audioSessionId,
                errorMessage = null,
            )
        }
    }

    fun playSongs(songs: List<Song>, startIndex: Int = 0, startPositionMs: Long = 0L) {
        if (songs.isEmpty()) return
        songs.forEach { SongStore.put(it) }
        val c = controller
        if (c == null) {
            pendingPlay = PendingPlay(songs, startIndex.coerceIn(0, songs.lastIndex), startPositionMs)
            connect()
            return
        }
        c.playSongs(songs, startIndex.coerceIn(0, songs.lastIndex), startPositionMs)
    }

    fun togglePlayPause() {
        val c = controller ?: return
        if (c.isPlaying) c.pause() else c.play()
    }

    fun play() {
        controller?.play()
    }

    fun pause() {
        controller?.pause()
    }

    fun next() {
        controller?.seekToNextMediaItem()
    }

    fun previous() {
        val c = controller ?: return
        if (c.currentPosition > 3000) c.seekTo(0) else c.seekToPreviousMediaItem()
    }

    fun seekTo(positionMs: Long) {
        val c = controller ?: return
        val duration = c.duration.takeIf { it != C.TIME_UNSET && it > 0 }
            ?: PlaybackStateHolder.snapshot().durationMs
        c.seekTo(positionMs.coerceIn(0L, duration.coerceAtLeast(0L)))
        PlaybackStateHolder.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
    }

    fun seekToIndex(index: Int, positionMs: Long = 0L) {
        val c = controller ?: return
        if (index in 0 until c.mediaItemCount) {
            c.seekTo(index, positionMs)
            c.play()
        }
    }

    fun toggleShuffle() {
        val c = controller ?: return
        c.shuffleModeEnabled = !c.shuffleModeEnabled
    }

    fun cycleRepeat() {
        val c = controller ?: return
        val next = when (c.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        c.repeatMode = next
    }

    fun addToQueue(song: Song) {
        SongStore.put(song)
        val c = controller ?: return
        c.addMediaItem(song.toMediaItem())
    }

    fun removeFromQueue(index: Int) {
        val c = controller ?: return
        if (index in 0 until c.mediaItemCount) {
            c.removeMediaItem(index)
        }
    }

    fun moveQueueItem(from: Int, to: Int) {
        val c = controller ?: return
        if (from in 0 until c.mediaItemCount && to in 0 until c.mediaItemCount) {
            c.moveMediaItem(from, to)
        }
    }

    fun clearQueue() {
        controller?.clearMediaItems()
    }

    fun restorePlayback(song: Song, positionMs: Long) {
        SongStore.put(song)
        val c = controller
        if (c == null) {
            pendingPlay = PendingPlay(listOf(song), 0, positionMs, autoPlay = false)
            connect()
            return
        }
        c.loadSongWithoutAutoPlay(song, positionMs)
    }

    fun togglePlayPauseAtIndex(index: Int) {
        val c = controller ?: return
        if (c.currentMediaItemIndex == index) {
            if (c.isPlaying) c.pause() else c.play()
        } else {
            c.seekTo(index, 0L)
            c.play()
        }
    }

    fun release() {
        progressJob?.cancel()
        progressJob = null
        controller?.release()
        controller = null
        connecting = false
        pendingPlay = null
    }

    private fun MediaController.loadSongWithoutAutoPlay(song: Song, positionMs: Long) {
        setMediaItem(song.toMediaItem(), positionMs.coerceAtLeast(0L))
        prepare()
        PlaybackStateHolder.update {
            it.copy(
                currentSong = song,
                currentQueue = listOf(song),
                currentIndex = 0,
                positionMs = positionMs.coerceAtLeast(0),
                durationMs = song.durationMs,
                isPlaying = false,
                errorMessage = null,
            )
        }
    }

    private fun MediaController.playSongs(songs: List<Song>, startIndex: Int, startPositionMs: Long) {
        val items = songs.map { it.toMediaItem() }
        setMediaItems(items, startIndex, startPositionMs)
        prepare()
        play()
        syncFromController(this)
    }
}

fun Song.toMediaItem(): MediaItem = MediaItem.Builder()
    .setMediaId(id.toString())
    .setUri(uri)
    .setMediaMetadata(
        MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist.ifEmpty { "Unknown artist" })
            .setAlbumTitle(album.ifEmpty { "Unknown album" })
            .apply { artworkUri?.let { setArtworkUri(android.net.Uri.parse(it)) } }
            .build(),
    )
    .build()
