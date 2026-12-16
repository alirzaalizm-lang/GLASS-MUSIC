package com.glassmusic.app.playback

import com.glassmusic.app.model.Song

object PlaybackKey {
    fun songKey(song: Song): String = "${song.title}\u0000${song.artist}\u0000${song.album}"
}
