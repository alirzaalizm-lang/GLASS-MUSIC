package com.glassmusic.app.data.media

import com.glassmusic.app.model.Song

sealed interface LibraryLoadState {
    data object Loading : LibraryLoadState
    data object PermissionRequired : LibraryLoadState
    data class Loaded(val songs: List<Song>) : LibraryLoadState
    data class Error(val message: String) : LibraryLoadState
}

enum class MetadataIssue { MISSING_FILE, CORRUPTED_METADATA, UNSUPPORTED_FORMAT }
