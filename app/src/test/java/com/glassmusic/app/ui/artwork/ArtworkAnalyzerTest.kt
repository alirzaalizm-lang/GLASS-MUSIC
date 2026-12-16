package com.glassmusic.app.ui.artwork

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArtworkAnalyzerTest {
    @Test fun emptyPixelsReturnNull() {
        assertNull(ArtworkAnalyzer.extractFromPixels(IntArray(0)))
    }

    @Test fun solidRedImageReturnsRedPalette() {
        val pixels = IntArray(64) { 0xFFFF0000.toInt() }
        val palette = ArtworkAnalyzer.extractFromPixels(pixels)
        assertNotNull(palette)
        val primary = palette!!.primary
        val r = ((primary shr 16) and 0xFF).toInt()
        val g = ((primary shr 8) and 0xFF).toInt()
        val b = (primary and 0xFF).toInt()
        assertEquals(255, r)
        assertEquals(0, g)
        assertEquals(0, b)
    }

    @Test fun transparentPixelsReturnNull() {
        val pixels = IntArray(16) { 0x00FFFFFF }
        assertNull(ArtworkAnalyzer.extractFromPixels(pixels))
    }

    @Test fun distinctColorsProduceDifferentPrimaryAndSecondary() {
        val pixels = IntArray(100) { index ->
            if (index < 60) 0xFF1040FF.toInt() else 0xFFFFD010.toInt()
        }
        val palette = ArtworkAnalyzer.extractFromPixels(pixels)
        assertNotNull(palette)
        assertTrue(palette!!.primary != palette.secondary)
    }
}
