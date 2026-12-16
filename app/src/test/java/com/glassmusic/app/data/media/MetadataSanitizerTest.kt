package com.glassmusic.app.data.media

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MetadataSanitizerTest {
    @Test fun stripsUnknownAndControlCharacters() {
        assertEquals("", MetadataSanitizer.clean("  <unknown> "))
        assertEquals("Song Name", MetadataSanitizer.clean("Song\u0000   Name"))
    }

    @Test fun titleFallsBackToDisplayNameWithoutExtension() {
        assertEquals("My Track", MetadataSanitizer.titleOrFallback(null, "My Track.flac"))
        assertEquals("Provided", MetadataSanitizer.titleOrFallback("Provided", "file.mp3"))
    }

    @Test fun flagsUnsupportedAudioMimeTypes() {
        assertFalse(MetadataSanitizer.isUnsupportedMime("audio/mpeg"))
        assertFalse(MetadataSanitizer.isUnsupportedMime(null))
        assertTrue(MetadataSanitizer.isUnsupportedMime("video/mp4"))
        assertTrue(MetadataSanitizer.isUnsupportedMime("audio/x-ms-wma"))
    }
}
