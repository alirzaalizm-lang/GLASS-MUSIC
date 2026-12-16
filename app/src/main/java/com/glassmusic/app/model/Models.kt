package com.glassmusic.app.model

import android.net.Uri

data class Song(
    val id: Long,
    val uri: Uri,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val trackNumber: Int = 0,
    val year: Int = 0,
    val dateAddedSec: Long = 0,
    val mimeType: String? = null,
    val displayName: String? = null,
    val artworkUri: String? = null,
) {
    val stableKey: String get() = "song:$id"
}

data class Playlist(
    val id: Long,
    val name: String,
    val songIds: List<Long>,
    val createdAt: Long,
    val updatedAt: Long,
)

enum class LibraryTab { ALL_SONGS, ARTISTS, ALBUMS, RECENTLY_PLAYED, RECENTLY_ADDED, FAVORITES, PLAYLISTS }

enum class SongSort { TITLE, ARTIST, ALBUM, DURATION, RECENTLY_ADDED }

enum class HomeScreen { NOW_PLAYING, LIBRARY, DASHBOARD, CUSTOM }

enum class ControlStyle { MINIMAL_ROUNDED, CINEMATIC_CENTER_PLAY, FUTURISTIC_ILLUMINATED, COMBINED }

enum class LightingColorMode { AUTOMATIC, MANUAL }

enum class AppLanguage(val tag: String) { ENGLISH("en"), PERSIAN("fa") }

data class ArtistGroup(val name: String, val songs: List<Song>)
data class AlbumGroup(val id: Long, val name: String, val artist: String, val songs: List<Song>) {
    val representative: Song get() = songs.first()
}
