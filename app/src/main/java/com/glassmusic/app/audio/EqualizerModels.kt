package com.glassmusic.app.audio

data class EqualizerProfile(
    val id: String,
    val name: String,
    val bandLevels: Map<Int, Int>,
    val bassStrength: Int = 0,
    val virtualizerStrength: Int = 0,
    val builtIn: Boolean = false,
)

data class EqualizerBand(val index: Int, val centerFreqHz: Int, val minMillibels: Int, val maxMillibels: Int, val currentMillibels: Int)

data class EqualizerUiState(
    val supported: Boolean = false,
    val enabled: Boolean = false,
    val bands: List<EqualizerBand> = emptyList(),
    val bassSupported: Boolean = false,
    val bassStrength: Int = 0,
    val maxBassStrength: Int = 0,
    val virtualizerSupported: Boolean = false,
    val virtualizerStrength: Int = 0,
    val maxVirtualizerStrength: Int = 0,
    val presetName: String = "Custom",
    val savedProfiles: List<EqualizerProfile> = emptyList(),
)

object BuiltInEqualizerPresets {
    const val FLAT = "Flat"
    const val BASS = "Bass"
    const val VOCAL = "Vocal"
    const val CUSTOM = "Custom"
    val names = listOf(FLAT, BASS, VOCAL)

    /** Returns milliBel offsets for a band based on its index (0 = lowest band). */
    fun levelsFor(preset: String, bandCount: Int, minMb: Int, maxMb: Int): List<Int> {
        if (bandCount <= 0) return emptyList()
        val raw = when (preset) {
            BASS -> List(bandCount) { i ->
                val t = i.toFloat() / (bandCount - 1).coerceAtLeast(1)
                (700f * (1f - t * 1.8f)).coerceIn(-400f, 900f)
            }
            VOCAL -> List(bandCount) { i ->
                val t = i.toFloat() / (bandCount - 1).coerceAtLeast(1)
                when {
                    t < 0.28f -> -250f
                    t < 0.72f -> 500f
                    else -> 150f
                }
            }
            else -> List(bandCount) { 0 }
        }
        return raw.map { it.toInt().coerceIn(minMb, maxMb) }
    }
}
