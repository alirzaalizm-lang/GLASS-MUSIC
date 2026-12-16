package com.glassmusic.app.data.media

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.glassmusic.app.model.Playlist
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.userLibraryDataStore: DataStore<Preferences> by preferencesDataStore(name = "glass_music_user_library")

class UserLibraryRepository(private val context: Context) {

    private val store: DataStore<Preferences> get() = context.userLibraryDataStore

    val favoriteIds: Flow<Set<Long>> = store.data.map { prefs ->
        decodeLongList(prefs[Keys.FAVORITES]).toSet()
    }

    val recentlyPlayedIds: Flow<List<Long>> = store.data.map { prefs ->
        decodeLongList(prefs[Keys.RECENT])
    }

    val playlists: Flow<List<Playlist>> = store.data.map { prefs ->
        decodePlaylists(prefs[Keys.PLAYLISTS])
    }

    suspend fun toggleFavorite(songId: Long): Boolean {
        var nowFavorite = false
        store.edit { prefs ->
            val current = decodeLongList(prefs[Keys.FAVORITES]).toMutableList()
            if (current.remove(songId)) {
                nowFavorite = false
            } else {
                current.add(songId)
                nowFavorite = true
            }
            prefs[Keys.FAVORITES] = encodeLongList(current)
        }
        return nowFavorite
    }

    suspend fun recordPlayed(songId: Long) = store.edit { prefs ->
        val current = decodeLongList(prefs[Keys.RECENT]).toMutableList()
        current.remove(songId)
        current.add(0, songId)
        prefs[Keys.RECENT] = encodeLongList(current.take(MAX_RECENT))
    }

    suspend fun createPlaylist(name: String): Long {
        val cleanName = name.trim().take(80)
        require(cleanName.isNotEmpty()) { "Playlist name must not be empty" }
        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().mostSignificantBits and Long.MAX_VALUE
        store.edit { prefs ->
            val current = decodePlaylists(prefs[Keys.PLAYLISTS])
            val next = current + Playlist(id = id, name = cleanName, songIds = emptyList(), createdAt = now, updatedAt = now)
            prefs[Keys.PLAYLISTS] = encodePlaylists(next)
        }
        return id
    }

    suspend fun renamePlaylist(playlistId: Long, name: String) {
        val cleanName = name.trim().take(80)
        if (cleanName.isEmpty()) return
        store.edit { prefs ->
            val next = decodePlaylists(prefs[Keys.PLAYLISTS]).map { playlist ->
                if (playlist.id == playlistId) {
                    playlist.copy(name = cleanName, updatedAt = System.currentTimeMillis())
                } else playlist
            }
            prefs[Keys.PLAYLISTS] = encodePlaylists(next)
        }
    }

    suspend fun deletePlaylist(playlistId: Long) = store.edit { prefs ->
        val next = decodePlaylists(prefs[Keys.PLAYLISTS]).filterNot { it.id == playlistId }
        prefs[Keys.PLAYLISTS] = encodePlaylists(next)
    }

    suspend fun addSongsToPlaylist(playlistId: Long, songIds: Collection<Long>) = store.edit { prefs ->
        val next = decodePlaylists(prefs[Keys.PLAYLISTS]).map { playlist ->
            if (playlist.id == playlistId) {
                val merged = LinkedHashSet(playlist.songIds).apply { addAll(songIds) }.toList()
                playlist.copy(songIds = merged, updatedAt = System.currentTimeMillis())
            } else playlist
        }
        prefs[Keys.PLAYLISTS] = encodePlaylists(next)
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) = store.edit { prefs ->
        val next = decodePlaylists(prefs[Keys.PLAYLISTS]).map { playlist ->
            if (playlist.id == playlistId) {
                playlist.copy(
                    songIds = playlist.songIds.filterNot { it == songId },
                    updatedAt = System.currentTimeMillis(),
                )
            } else playlist
        }
        prefs[Keys.PLAYLISTS] = encodePlaylists(next)
    }

    private fun encodeLongList(values: List<Long>): String =
        values.joinToString(separator = ",") { it.toString() }

    private fun decodeLongList(raw: String?): List<Long> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(',').mapNotNull { it.trim().toLongOrNull() }.distinct()
    }

    private fun encodePlaylists(playlists: List<Playlist>): String {
        val array = JSONArray()
        playlists.forEach { playlist ->
            val obj = JSONObject()
            obj.put("id", playlist.id)
            obj.put("name", playlist.name)
            obj.put("createdAt", playlist.createdAt)
            obj.put("updatedAt", playlist.updatedAt)
            obj.put("songIds", JSONArray(playlist.songIds))
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodePlaylists(raw: String?): List<Playlist> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val ids = mutableListOf<Long>()
                    obj.optJSONArray("songIds")?.let { songArray ->
                        for (j in 0 until songArray.length()) {
                            val id = songArray.optLong(j, -1L)
                            if (id > 0) ids.add(id)
                        }
                    }
                    add(
                        Playlist(
                            id = obj.optLong("id"),
                            name = obj.optString("name", "Playlist"),
                            songIds = ids,
                            createdAt = obj.optLong("createdAt"),
                            updatedAt = obj.optLong("updatedAt"),
                        ),
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private object Keys {
        val FAVORITES = stringPreferencesKey("favorite_ids")
        val RECENT = stringPreferencesKey("recent_ids")
        val PLAYLISTS = stringPreferencesKey("playlists_json")
    }

    companion object {
        private const val MAX_RECENT = 100
    }
}
