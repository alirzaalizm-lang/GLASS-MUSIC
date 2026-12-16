package com.glassmusic.app.playback

import com.glassmusic.app.model.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlaybackSnapshot(
    val isConnected: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentSong: Song? = null,
    val currentQueue: List<Song> = emptyList(),
    val currentIndex: Int = -1,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffle: Boolean = false,
    val repeatMode: Int = 0,
    val errorMessage: String? = null,
    val audioSessionId: Int = 0,
    val artworkBitmap: android.graphics.Bitmap? = null,
    val dominantColor: Long? = null,
    val secondaryColor: Long? = null,
) {
    val repeatLabel: Int get() = repeatMode
    val hasNext: Boolean get() = currentQueue.isNotEmpty() && currentIndex < currentQueue.lastIndex
    val hasPrevious: Boolean get() = currentQueue.isNotEmpty() && currentIndex > 0
}

object PlaybackStateHolder {
    private val _state = MutableStateFlow(PlaybackSnapshot())
    val state: StateFlow<PlaybackSnapshot> = _state.asStateFlow()

    fun update(transform: (PlaybackSnapshot) -> PlaybackSnapshot) {
        _state.value = transform(_state.value)
    }

    fun snapshot(): PlaybackSnapshot = _state.value

    fun setError(message: String?) {
        _state.value = _state.value.copy(errorMessage = message)
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }
}
