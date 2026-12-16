package com.glassmusic.app.audio

import android.content.Context
import android.media.audiofx.BassBoost
import android.os.Build
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.equalizerDataStore: DataStore<Preferences> by preferencesDataStore(name = "glass_music_equalizer")

class EqualizerManager(private val context: Context) {

    private val store: DataStore<Preferences> get() = context.equalizerDataStore

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var activeAudioSessionId: Int = 0

    private val _state = MutableStateFlow(EqualizerUiState())
    val state: StateFlow<EqualizerUiState> = _state.asStateFlow()

    // AudioEffect#setControlStatusListener and its listener interface only exist on API 28+.
    // All references to them live in the nested Api28Helper so API 26/27 devices never resolve them.
    private fun installControlStatusListener(effect: android.media.audiofx.AudioEffect) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        Api28Helper.install(effect) {
            _state.value = _state.value.copy(enabled = false)
        }
    }

    private object Api28Helper {
        fun install(effect: android.media.audiofx.AudioEffect, onDenied: () -> Unit) {
            effect.setControlStatusListener { _, controlGranted ->
                if (!controlGranted) onDenied()
            }
        }
    }

    fun attachAudioSession(audioSessionId: Int) {
        if (audioSessionId == activeAudioSessionId && equalizer != null) return
        releaseEffects()
        activeAudioSessionId = audioSessionId
        try {
            val eq = Equalizer(0, audioSessionId)
            equalizer = eq
            installControlStatusListener(eq)

            val range = eq.bandLevelRange
            val minMb = range[0].toInt()
            val maxMb = range[1].toInt()
            val bandCount = eq.numberOfBands.toInt()
            val bands = (0 until bandCount).map { i ->
                // Equalizer.getBand(int frequency) takes the band index as an int.
                val band = eq.getBand(i).toShort()
                EqualizerBand(
                    index = i,
                    centerFreqHz = eq.getCenterFreq(band).let { if (it > 0) it / 1000 else 0 },
                    minMillibels = minMb,
                    maxMillibels = maxMb,
                    currentMillibels = eq.getBandLevel(band).toInt(),
                )
            }
            val bass = runCatching { BassBoost(0, audioSessionId) }.getOrNull()
            bass?.let { installControlStatusListener(it) }
            bassBoost = bass
            val virt = runCatching { Virtualizer(0, audioSessionId) }.getOrNull()
            virt?.let { installControlStatusListener(it) }
            virtualizer = virt

            _state.value = _state.value.copy(
                supported = true,
                enabled = eq.enabled,
                bands = bands,
                bassSupported = bass != null,
                bassStrength = bass?.getRoundedStrength()?.toInt() ?: 0,
                maxBassStrength = bass?.getStrengthSupported()?.let { if (it) 1000 else 0 } ?: 0,
                virtualizerSupported = virt != null,
                virtualizerStrength = virt?.getRoundedStrength()?.toInt() ?: 0,
                maxVirtualizerStrength = virt?.getStrengthSupported()?.let { if (it) 1000 else 0 } ?: 0,
            )
        } catch (_: Throwable) {
            releaseEffects()
            _state.value = _state.value.copy(supported = false, bands = emptyList())
        }
    }

    fun releaseEffects() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { virtualizer?.release() }
        equalizer = null
        bassBoost = null
        virtualizer = null
        activeAudioSessionId = 0
    }

    fun release() {
        releaseEffects()
    }

    fun setEnabled(enabled: Boolean) {
        val eq = equalizer ?: return
        runCatching { eq.enabled = enabled }
        runCatching { bassBoost?.enabled = enabled }
        runCatching { virtualizer?.enabled = enabled }
        _state.value = _state.value.copy(enabled = enabled)
    }

    fun setBandLevel(index: Int, millibels: Int) {
        val eq = equalizer ?: return
        val state = _state.value
        if (index !in state.bands.indices) return
        val clamped = millibels.coerceIn(state.bands[index].minMillibels, state.bands[index].maxMillibels)
        runCatching { eq.setBandLevel(index.toShort(), clamped.toShort()) }
        val updatedBands = state.bands.map { band ->
            if (band.index == index) band.copy(currentMillibels = clamped) else band
        }
        _state.value = state.copy(bands = updatedBands, presetName = BuiltInEqualizerPresets.CUSTOM)
    }

    fun applyPreset(name: String) {
        val eq = equalizer ?: return
        val state = _state.value
        val levels = BuiltInEqualizerPresets.levelsFor(
            preset = name,
            bandCount = state.bands.size,
            minMb = state.bands.firstOrNull()?.minMillibels ?: -1500,
            maxMb = state.bands.firstOrNull()?.maxMillibels ?: 1500,
        )
        levels.forEachIndexed { index, level ->
            runCatching { eq.setBandLevel(index.toShort(), level.toShort()) }
        }
        val updatedBands = state.bands.map { band ->
            band.copy(currentMillibels = levels.getOrElse(band.index) { band.currentMillibels })
        }
        _state.value = state.copy(bands = updatedBands, presetName = name)
    }

    fun setBassBoost(strength: Int) {
        val max = _state.value.maxBassStrength
        val clamped = strength.coerceIn(0, max)
        runCatching { bassBoost?.setStrength(clamped.toShort()) }
        _state.value = _state.value.copy(bassStrength = clamped)
    }

    fun setVirtualizerStrength(strength: Int) {
        val max = _state.value.maxVirtualizerStrength
        val clamped = strength.coerceIn(0, max)
        runCatching { virtualizer?.setStrength(clamped.toShort()) }
        _state.value = _state.value.copy(virtualizerStrength = clamped)
    }

    fun resetDefaults() {
        applyPreset(BuiltInEqualizerPresets.FLAT)
        setBassBoost(0)
        setVirtualizerStrength(0)
    }

    val savedProfiles: Flow<List<EqualizerProfile>> = store.data.map { prefs ->
        decodeProfiles(prefs[Keys.PROFILES])
    }

    suspend fun saveProfile(name: String) {
        val clean = name.trim().take(60)
        if (clean.isEmpty()) return
        val state = _state.value
        val profile = EqualizerProfile(
            id = "profile_${System.currentTimeMillis()}",
            name = clean,
            bandLevels = state.bands.associate { it.index to it.currentMillibels },
            bassStrength = state.bassStrength,
            virtualizerStrength = state.virtualizerStrength,
        )
        store.edit { prefs ->
            val existing = decodeProfiles(prefs[Keys.PROFILES]).filterNot { it.name == clean }
            prefs[Keys.PROFILES] = encodeProfiles(existing + profile)
        }
        _state.value = state.copy(savedProfiles = _state.value.savedProfiles.filterNot { it.name == clean } + profile)
    }

    fun applyProfile(profile: EqualizerProfile) {
        val state = _state.value
        val eq = equalizer ?: return
        profile.bandLevels.forEach { (index, level) ->
            val band = state.bands.getOrNull(index) ?: return@forEach
            val clamped = level.coerceIn(band.minMillibels, band.maxMillibels)
            runCatching { eq.setBandLevel(index.toShort(), clamped.toShort()) }
        }
        runCatching { bassBoost?.setStrength(profile.bassStrength.coerceIn(0, state.maxBassStrength).toShort()) }
        runCatching { virtualizer?.setStrength(profile.virtualizerStrength.coerceIn(0, state.maxVirtualizerStrength).toShort()) }
        _state.value = state.copy(
            bands = state.bands.map { band ->
                band.copy(currentMillibels = profile.bandLevels[band.index]?.coerceIn(band.minMillibels, band.maxMillibels) ?: band.currentMillibels)
            },
            bassStrength = profile.bassStrength.coerceIn(0, state.maxBassStrength),
            virtualizerStrength = profile.virtualizerStrength.coerceIn(0, state.maxVirtualizerStrength),
            presetName = profile.name,
        )
    }

    suspend fun deleteProfile(profileId: String) {
        store.edit { prefs ->
            val next = decodeProfiles(prefs[Keys.PROFILES]).filterNot { it.id == profileId }
            prefs[Keys.PROFILES] = encodeProfiles(next)
        }
        _state.value = _state.value.copy(savedProfiles = _state.value.savedProfiles.filterNot { it.id == profileId })
    }

    private fun encodeProfiles(profiles: List<EqualizerProfile>): String {
        val array = JSONArray()
        profiles.forEach { profile ->
            val obj = JSONObject()
            obj.put("id", profile.id)
            obj.put("name", profile.name)
            obj.put("bass", profile.bassStrength)
            obj.put("virtualizer", profile.virtualizerStrength)
            val levels = JSONObject()
            profile.bandLevels.forEach { (k, v) -> levels.put(k.toString(), v) }
            obj.put("bands", levels)
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeProfiles(raw: String?): List<EqualizerProfile> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val levels = mutableMapOf<Int, Int>()
                    obj.optJSONObject("bands")?.let { bandsObj ->
                        val keys = bandsObj.keys()
                        while (keys.hasNext()) {
                            val key = keys.next()
                            key.toIntOrNull()?.let { index -> levels[index] = bandsObj.optInt(key, 0) }
                        }
                    }
                    add(
                        EqualizerProfile(
                            id = obj.optString("id", "profile_$i"),
                            name = obj.optString("name", "Profile"),
                            bandLevels = levels,
                            bassStrength = obj.optInt("bass", 0),
                            virtualizerStrength = obj.optInt("virtualizer", 0),
                        ),
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private object Keys {
        val PROFILES = stringPreferencesKey("equalizer_profiles_json")
    }
}
