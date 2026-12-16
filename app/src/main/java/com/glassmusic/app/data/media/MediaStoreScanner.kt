package com.glassmusic.app.data.media

import android.content.ContentUris
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.glassmusic.app.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MediaStoreScanner(private val context: Context) {

    suspend fun scan(): LibraryLoadState = withContext(Dispatchers.IO) {
        try {
            val collection: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            } else {
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            }
            val projection = buildList {
                add(MediaStore.Audio.Media._ID)
                add(MediaStore.Audio.Media.TITLE)
                add(MediaStore.Audio.Media.ARTIST)
                add(MediaStore.Audio.Media.ALBUM)
                add(MediaStore.Audio.Media.ALBUM_ID)
                add(MediaStore.Audio.Media.DURATION)
                add(MediaStore.Audio.Media.TRACK)
                add(MediaStore.Audio.Media.YEAR)
                add(MediaStore.Audio.Media.DATE_ADDED)
                add(MediaStore.Audio.Media.MIME_TYPE)
                add(MediaStore.Audio.Media.DISPLAY_NAME)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    add(MediaStore.Audio.Media.IS_PENDING)
                }
            }.toTypedArray()

            val selection = buildString {
                append(MediaStore.Audio.Media.IS_MUSIC).append(" != 0")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    append(" AND ").append(MediaStore.Audio.Media.IS_PENDING).append(" = 0")
                }
            }

            val songs = mutableListOf<Song>()
            context.contentResolver.query(
                collection,
                projection,
                selection,
                null,
                "${MediaStore.Audio.Media.DATE_ADDED} DESC",
            )?.use { cursor ->
                val idxId = cursor.getColumnIndex(MediaStore.Audio.Media._ID)
                val idxTitle = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE)
                val idxArtist = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST)
                val idxAlbum = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM)
                val idxAlbumId = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ID)
                val idxDuration = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION)
                val idxTrack = cursor.getColumnIndex(MediaStore.Audio.Media.TRACK)
                val idxYear = cursor.getColumnIndex(MediaStore.Audio.Media.YEAR)
                val idxDateAdded = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED)
                val idxMime = cursor.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE)
                val idxDisplay = cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME)

                while (cursor.moveToNext()) {
                    val song = readSong(
                        cursor,
                        idxId, idxTitle, idxArtist, idxAlbum, idxAlbumId, idxDuration,
                        idxTrack, idxYear, idxDateAdded, idxMime, idxDisplay,
                    )
                    if (song != null) songs.add(song)
                }
            } ?: return@withContext LibraryLoadState.Loaded(emptyList())
            LibraryLoadState.Loaded(songs)
        } catch (_: SecurityException) {
            LibraryLoadState.PermissionRequired
        } catch (_: Exception) {
            LibraryLoadState.Error("Unable to read the local music library.")
        }
    }

    private fun readSong(
        cursor: Cursor,
        idxId: Int, idxTitle: Int, idxArtist: Int, idxAlbum: Int, idxAlbumId: Int,
        idxDuration: Int, idxTrack: Int, idxYear: Int, idxDateAdded: Int, idxMime: Int, idxDisplay: Int,
    ): Song? {
        return try {
            if (idxId < 0) return null
            val id = cursor.getLong(idxId)
            if (id <= 0) return null
            val duration = if (idxDuration >= 0) cursor.getLong(idxDuration) else 0L
            if (duration <= 0L) return null
            val mime = if (idxMime >= 0) cursor.getString(idxMime) else null
            if (MetadataSanitizer.isUnsupportedMime(mime)) return null
            val displayName = if (idxDisplay >= 0) cursor.getString(idxDisplay) else null
            val title = MetadataSanitizer.titleOrFallback(
                if (idxTitle >= 0) cursor.getString(idxTitle) else null,
                displayName,
            ).ifEmpty { "Untitled" }
            val artist = MetadataSanitizer.clean(if (idxArtist >= 0) cursor.getString(idxArtist) else null)
            val album = MetadataSanitizer.clean(if (idxAlbum >= 0) cursor.getString(idxAlbum) else null)
            val albumId = if (idxAlbumId >= 0) cursor.getLong(idxAlbumId) else 0L
            val track = if (idxTrack >= 0) cursor.getInt(idxTrack) else 0
            val year = if (idxYear >= 0) cursor.getInt(idxYear) else 0
            val dateAdded = if (idxDateAdded >= 0) cursor.getLong(idxDateAdded) else 0L
            val uri = ContentUris.withAppendedId(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
                } else {
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                },
                id,
            )
            val artworkUri = if (albumId > 0) {
                ContentUris.withAppendedId(ALBUM_ART_URI, albumId).toString()
            } else null
            Song(
                id = id,
                uri = uri,
                title = title,
                artist = artist,
                album = album,
                albumId = albumId,
                durationMs = duration,
                trackNumber = track,
                year = year,
                dateAddedSec = dateAdded,
                mimeType = mime,
                displayName = displayName,
                artworkUri = artworkUri,
            )
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private val ALBUM_ART_URI: Uri = Uri.parse("content://media/external/audio/albumart")
    }
}
