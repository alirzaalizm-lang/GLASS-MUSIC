package com.glassmusic.app.data.media

import android.os.Build

object MetadataSanitizer {
    private const val MAX_LEN = 256

    fun clean(value: String?): String {
        if (value == null) return ""
        val trimmed = value.trim()
        if (trimmed.isEmpty() || trimmed.equals("<unknown>", ignoreCase = true)) return ""
        val filtered = buildString(trimmed.length) {
            for (ch in trimmed) {
                val code = ch.code
                if (code == 0 || (code in 1..8) || (code in 11..12) || (code in 14..31) || code == 127) {
                    append(' ')
                } else if (!ch.isWhitespace() || ch == ' ') {
                    append(ch)
                } else {
                    append(' ')
                }
            }
        }
        val collapsed = filtered.replace(Regex("\\s+"), " ").trim()
        return if (collapsed.length > MAX_LEN) collapsed.take(MAX_LEN) else collapsed
    }

    fun titleOrFallback(title: String?, displayName: String?): String {
        val cleanTitle = clean(title)
        if (cleanTitle.isNotEmpty()) return cleanTitle
        val cleanName = clean(displayName)
        if (cleanName.isEmpty()) return ""
        return cleanName.substringBeforeLast('.').ifBlank { cleanName }
    }

    fun isUnsupportedMime(mime: String?): Boolean {
        if (mime.isNullOrBlank()) return false
        val lower = mime.lowercase()
        if (!lower.startsWith("audio/")) return true
        return lower in UNSUPPORTED_MIMES
    }

    fun isMediaStoreReady(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

    private val UNSUPPORTED_MIMES = setOf(
        "audio/midi",
        "audio/x-midi",
        "audio/x-ms-wma",
    )
}
