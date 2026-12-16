package com.glassmusic.app.playback

import androidx.media3.common.Player
import com.glassmusic.app.model.Song
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlaybackSnapshotTest {
    @Test fun emptySnapshotHasNoNavigationTargets() {
        val snapshot = PlaybackSnapshot()
        assertFalse(snapshot.hasNext)
        assertFalse(snapshot.hasPrevious)
    }

    @Test fun middleOfQueueHasBothTargets() {
        val songs = listOf(song(1), song(2), song(3))
        val snapshot = PlaybackSnapshot(currentQueue = songs, currentIndex = 1)
        assertTrue(snapshot.hasNext)
        assertTrue(snapshot.hasPrevious)
    }

    @Test fun repeatLabelsFollowMedia3Constants() {
        val snapshot = PlaybackSnapshot(repeatMode = Player.REPEAT_MODE_OFF)
        org.junit.Assert.assertEquals(Player.REPEAT_MODE_OFF, snapshot.repeatLabel)
    }

    private fun song(id: Long) = Song(
        id = id,
        uri = android.net.Uri.EMPTY,
        title = "Song $id",
        artist = "Artist",
        album = "Album",
        albumId = 0,
        durationMs = 60_000,
    )
}
