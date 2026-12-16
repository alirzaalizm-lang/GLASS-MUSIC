package com.glassmusic.app.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EqualizerPresetsTest {
    @Test fun flatPresetReturnsZeroForEveryBand() {
        val levels = BuiltInEqualizerPresets.levelsFor(BuiltInEqualizerPresets.FLAT, 5, -1500, 1500)
        assertEquals(listOf(0, 0, 0, 0, 0), levels)
    }

    @Test fun bassPresetBoostsLowBandsMoreThanHighBands() {
        val levels = BuiltInEqualizerPresets.levelsFor(BuiltInEqualizerPresets.BASS, 5, -1500, 1500)
        assertEquals(5, levels.size)
        assertTrue(levels.first() > levels.last())
    }

    @Test fun vocalPresetHasFiveBandsWithinRange() {
        val levels = BuiltInEqualizerPresets.levelsFor(BuiltInEqualizerPresets.VOCAL, 5, -1200, 1200)
        assertEquals(5, levels.size)
        assertTrue(levels.all { it in -1200..1200 })
    }

    @Test fun zeroBandsReturnsEmptyList() {
        assertEquals(emptyList<Int>(), BuiltInEqualizerPresets.levelsFor(BuiltInEqualizerPresets.BASS, 0, -1500, 1500))
    }
}
