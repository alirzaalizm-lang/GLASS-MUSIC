package com.glassmusic.app.playback

import com.glassmusic.app.model.Song
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlaybackKeyTest {
    @Test fun keyIncludesTitleArtistAndAlbum() {
        val a = song(1L, "Title", "Artist", "Album")
        val b = song(2L, "Title", "Artist", "Other Album")
        assertNotEquals(PlaybackKey.songKey(a), PlaybackKey.songKey(b))
    }

    private fun song(id: Long, title: String, artist: String, album: String) = Song(
        id = id,
        uri = android.net.Uri.EMPTY,
        title = title,
        artist = artist,
        album = album,
        albumId = 0,
        durationMs = 1000,
    )
}
