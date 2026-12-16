package com.glassmusic.app.playback

import com.glassmusic.app.model.Song
import java.util.concurrent.ConcurrentHashMap

object SongStore {
    private val songs = ConcurrentHashMap<Long, Song>()

    fun sync(library: List<Song>) {
        songs.clear()
        library.forEach { songs[it.id] = it }
    }

    fun put(song: Song) {
        songs[song.id] = song
    }

    fun get(id: Long): Song? = songs[id]

    fun all(): List<Song> = songs.values.toList()
}
